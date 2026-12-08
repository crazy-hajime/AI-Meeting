package com.hewei.hzyjy.xunzhi.job.service.impl;

import com.hewei.hzyjy.xunzhi.common.convention.exception.ClientException;
import com.hewei.hzyjy.xunzhi.job.config.JobCrawlProperties;
import com.hewei.hzyjy.xunzhi.job.dao.entity.JobPostingDO;
import com.hewei.hzyjy.xunzhi.job.dao.mapper.JobPostingMapper;
import com.hewei.hzyjy.xunzhi.job.service.JobCrawlService;
import com.hewei.hzyjy.xunzhi.job.service.crawler.RawJobPosting;
import com.hewei.hzyjy.xunzhi.job.service.crawler.SmaWikiCampusAdapter;
import com.hewei.hzyjy.xunzhi.job.service.model.JobCrawlStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * SmaWiki 岗位采集实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JobCrawlServiceImpl implements JobCrawlService {

    private static final String SOURCE = "sma_wiki";

    private final SmaWikiCampusAdapter smaWikiCampusAdapter;
    private final JobPostingMapper jobPostingMapper;
    private final JobCrawlProperties properties;
    private final ThreadPoolTaskExecutor threadPoolTaskExecutor;

    private final AtomicBoolean running = new AtomicBoolean(false);
    private final AtomicReference<JobCrawlStatus> status = new AtomicReference<>(JobCrawlStatus.idle());

    @Override
    public JobCrawlStatus triggerAsync() {
        if (!properties.isEnabled()) {
            throw new ClientException("岗位采集功能未启用");
        }
        if (!running.compareAndSet(false, true)) {
            return status.get();
        }
        JobCrawlStatus current = new JobCrawlStatus();
        current.setState(JobCrawlStatus.RUNNING);
        current.setStartedAt(new Date());
        current.setMessage("采集进行中");
        status.set(current);
        threadPoolTaskExecutor.submit(() -> {
            try {
                doCrawl(current);
            } finally {
                running.set(false);
            }
        });
        return current;
    }

    @Override
    public JobCrawlStatus currentStatus() {
        return status.get();
    }

    /**
     * 每日定时采集
     */
    @Scheduled(cron = "${xunzhi-agent.job.cron:0 30 6 * * ?}")
    public void scheduledCrawl() {
        if (!properties.isEnabled() || !properties.isAutoCrawlEnabled()) {
            return;
        }
        try {
            triggerAsync();
        } catch (Exception e) {
            log.warn("定时岗位采集触发失败", e);
        }
    }

    private void doCrawl(JobCrawlStatus current) {
        int fetched = 0;
        int persisted = 0;
        int failedFiles = 0;
        try {
            SmaWikiCampusAdapter.Meta meta = smaWikiCampusAdapter.fetchMeta();
            current.setVersion(meta.ver());
            log.info("开始采集 SmaWiki 岗位，版本 {}，分片 {} 个，总量 {}", meta.ver(), meta.files().size(), meta.total());

            List<JobPostingDO> buffer = new ArrayList<>(properties.getBatchSize());
            for (String file : meta.files()) {
                try {
                    List<RawJobPosting> batch = smaWikiCampusAdapter.fetchBatch(file);
                    fetched += batch.size();
                    for (RawJobPosting raw : batch) {
                        buffer.add(toDO(raw));
                        if (buffer.size() >= properties.getBatchSize()) {
                            persisted += buffer.size();
                            jobPostingMapper.upsertBatch(buffer);
                            buffer.clear();
                        }
                    }
                } catch (Exception e) {
                    failedFiles++;
                    log.warn("采集分片 {} 失败：{}", file, e.getMessage());
                }
            }
            if (!buffer.isEmpty()) {
                persisted += buffer.size();
                jobPostingMapper.upsertBatch(buffer);
            }

            current.setFetched(fetched);
            current.setPersisted(persisted);
            current.setFailedFiles(failedFiles);
            current.setState(failedFiles > 0 && fetched == 0 ? JobCrawlStatus.FAILED : JobCrawlStatus.SUCCESS);
            current.setMessage(String.format("采集完成：拉取 %d 条，写入 %d 条，失败分片 %d 个", fetched, persisted, failedFiles));
            log.info(current.getMessage());
        } catch (Exception e) {
            current.setState(JobCrawlStatus.FAILED);
            current.setFetched(fetched);
            current.setPersisted(persisted);
            current.setFailedFiles(failedFiles);
            current.setMessage("采集失败：" + e.getMessage());
            log.error("岗位采集失败", e);
        } finally {
            current.setFinishedAt(new Date());
        }
    }

    private JobPostingDO toDO(RawJobPosting raw) {
        JobPostingDO job = new JobPostingDO();
        job.setSource(SOURCE);
        job.setExternalId(raw.externalId());
        job.setTitle(raw.title());
        job.setCompany(raw.company());
        job.setCity(raw.city());
        job.setBatch(raw.batch());
        job.setIndustry(raw.industry());
        job.setNature(raw.nature());
        job.setDescription(raw.description());
        job.setAppLink(raw.appLink());
        job.setSourceLink(raw.sourceLink());
        job.setDeadline(raw.deadline());
        job.setPublishTime(raw.publishTime());
        job.setCrawlTime(new Date());
        job.setFingerprint(raw.fingerprint());
        job.setStatus(raw.status());
        job.setDelFlag(0);
        return job;
    }
}
