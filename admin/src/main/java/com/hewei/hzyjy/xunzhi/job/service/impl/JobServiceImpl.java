package com.hewei.hzyjy.xunzhi.job.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hewei.hzyjy.xunzhi.common.convention.exception.ClientException;
import com.hewei.hzyjy.xunzhi.common.convention.result.PageInfo;
import com.hewei.hzyjy.xunzhi.job.api.io.req.JobImportReqDTO;
import com.hewei.hzyjy.xunzhi.job.api.io.req.JobPageReqDTO;
import com.hewei.hzyjy.xunzhi.job.api.io.resp.JobRespDTO;
import com.hewei.hzyjy.xunzhi.job.dao.entity.JobPostingDO;
import com.hewei.hzyjy.xunzhi.job.dao.mapper.JobPostingMapper;
import com.hewei.hzyjy.xunzhi.job.service.JobCrawlService;
import com.hewei.hzyjy.xunzhi.job.service.JobProfileService;
import com.hewei.hzyjy.xunzhi.job.service.JobService;
import com.hewei.hzyjy.xunzhi.job.service.model.JobCrawlStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 岗位服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JobServiceImpl implements JobService {

    private static final String MANUAL_SOURCE = "manual";
    private static final int MAX_PAGE_SIZE = 100;
    private static final int IMPORT_BATCH_SIZE = 200;

    private final JobPostingMapper jobPostingMapper;
    private final JobCrawlService jobCrawlService;
    private final JobProfileService jobProfileService;

    @Override
    public PageInfo<JobRespDTO> pageJobs(JobPageReqDTO requestParam) {
        int pageNum = requestParam.getPageNum() == null || requestParam.getPageNum() < 1 ? 1 : requestParam.getPageNum();
        int pageSize = requestParam.getPageSize() == null || requestParam.getPageSize() < 1
                ? 10 : Math.min(requestParam.getPageSize(), MAX_PAGE_SIZE);

        LambdaQueryWrapper<JobPostingDO> wrapper = Wrappers.lambdaQuery(JobPostingDO.class)
                .eq(JobPostingDO::getDelFlag, 0);
        if (StrUtil.isNotBlank(requestParam.getKeyword())) {
            String keyword = requestParam.getKeyword().trim();
            wrapper.and(item -> item.like(JobPostingDO::getTitle, keyword)
                    .or().like(JobPostingDO::getCompany, keyword)
                    .or().like(JobPostingDO::getCity, keyword));
        }
        if (StrUtil.isNotBlank(requestParam.getCity())) {
            wrapper.like(JobPostingDO::getCity, requestParam.getCity().trim());
        }
        if (StrUtil.isNotBlank(requestParam.getIndustry())) {
            wrapper.eq(JobPostingDO::getIndustry, requestParam.getIndustry().trim());
        }
        if (StrUtil.isNotBlank(requestParam.getBatch())) {
            wrapper.eq(JobPostingDO::getBatch, requestParam.getBatch().trim());
        }
        if (StrUtil.isNotBlank(requestParam.getCompany())) {
            wrapper.like(JobPostingDO::getCompany, requestParam.getCompany().trim());
        }
        if (StrUtil.isNotBlank(requestParam.getStatus())) {
            wrapper.eq(JobPostingDO::getStatus, requestParam.getStatus().trim());
        }
        if (Boolean.TRUE.equals(requestParam.getTodayOnly())) {
            wrapper.ge(JobPostingDO::getPublishTime, startOfToday());
        }
        wrapper.orderByDesc(JobPostingDO::getPublishTime).orderByDesc(JobPostingDO::getId);

        Page<JobPostingDO> page = new Page<>(pageNum, pageSize);
        Page<JobPostingDO> result = jobPostingMapper.selectPage(page, wrapper);
        List<JobRespDTO> records = result.getRecords().stream().map(this::toResp).toList();
        return new PageInfo<>(result.getCurrent(), result.getSize(), result.getTotal(), records);
    }

    @Override
    public JobRespDTO getJob(Long id) {
        return toResp(loadJob(id));
    }

    @Override
    public JobCrawlStatus triggerCrawl() {
        return jobCrawlService.triggerAsync();
    }

    @Override
    public JobCrawlStatus crawlStatus() {
        return jobCrawlService.currentStatus();
    }

    @Override
    public int importJobs(JobImportReqDTO requestParam) {
        if (requestParam.getItems() == null || requestParam.getItems().isEmpty()) {
            throw new ClientException("导入数据不能为空");
        }
        List<JobPostingDO> jobs = new ArrayList<>(requestParam.getItems().size());
        Date now = new Date();
        for (JobImportReqDTO.Item item : requestParam.getItems()) {
            JobPostingDO job = new JobPostingDO();
            job.setSource(MANUAL_SOURCE);
            job.setExternalId(buildManualExternalId(item));
            job.setTitle(truncate(item.getTitle(), 500));
            job.setCompany(truncate(item.getCompany(), 250));
            job.setCity(truncate(item.getCity(), 500));
            job.setBatch(truncate(item.getBatch(), 60));
            job.setIndustry(truncate(item.getIndustry(), 60));
            job.setDescription(item.getDescription());
            job.setAppLink(truncate(item.getAppLink(), 1000));
            job.setSourceLink(truncate(item.getSourceLink(), 1000));
            job.setDeadline(truncate(item.getDeadline(), 60));
            job.setSalaryMin(item.getSalaryMin());
            job.setSalaryMax(item.getSalaryMax());
            job.setExperience(truncate(item.getExperience(), 60));
            job.setEducation(truncate(item.getEducation(), 60));
            job.setPublishTime(now);
            job.setCrawlTime(now);
            job.setFingerprint(job.getExternalId());
            job.setStatus("OPEN");
            job.setDelFlag(0);
            jobs.add(job);
        }
        for (int index = 0; index < jobs.size(); index += IMPORT_BATCH_SIZE) {
            List<JobPostingDO> batch = jobs.subList(index, Math.min(index + IMPORT_BATCH_SIZE, jobs.size()));
            jobPostingMapper.upsertBatch(batch);
        }
        return jobs.size();
    }

    @Override
    public JobRespDTO generateProfile(Long id) {
        JobPostingDO job = loadJob(id);
        JobProfileService.Profile profile = jobProfileService.generate(job);
        jobPostingMapper.update(null, Wrappers.lambdaUpdate(JobPostingDO.class)
                .eq(JobPostingDO::getId, id)
                .set(JobPostingDO::getParsedJson, profile.json())
                .set(JobPostingDO::getSkills, profile.skills())
                .set(JobPostingDO::getUpdateTime, new Date()));
        job.setParsedJson(profile.json());
        job.setSkills(profile.skills());
        return toResp(job);
    }

    private JobPostingDO loadJob(Long id) {
        JobPostingDO job = jobPostingMapper.selectOne(Wrappers.lambdaQuery(JobPostingDO.class)
                .eq(JobPostingDO::getId, id)
                .eq(JobPostingDO::getDelFlag, 0));
        if (job == null) {
            throw new ClientException("岗位不存在");
        }
        return job;
    }

    private JobRespDTO toResp(JobPostingDO job) {
        JobRespDTO resp = new JobRespDTO();
        BeanUtils.copyProperties(job, resp);
        return resp;
    }

    private String buildManualExternalId(JobImportReqDTO.Item item) {
        return DigestUtil.sha256Hex(String.join("|", MANUAL_SOURCE,
                StrUtil.nullToEmpty(item.getCompany()),
                StrUtil.nullToEmpty(item.getTitle()),
                StrUtil.nullToEmpty(item.getCity())));
    }

    private Date startOfToday() {
        return Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    private String truncate(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength);
    }
}
