package com.hewei.hzyjy.xunzhi.job.service;

import com.hewei.hzyjy.xunzhi.common.convention.result.PageInfo;
import com.hewei.hzyjy.xunzhi.job.api.io.req.JobImportReqDTO;
import com.hewei.hzyjy.xunzhi.job.api.io.req.JobPageReqDTO;
import com.hewei.hzyjy.xunzhi.job.api.io.resp.JobRespDTO;
import com.hewei.hzyjy.xunzhi.job.service.model.JobCrawlStatus;

/**
 * 岗位服务
 */
public interface JobService {

    /**
     * 分页查询岗位
     */
    PageInfo<JobRespDTO> pageJobs(JobPageReqDTO requestParam);

    /**
     * 查询岗位详情
     */
    JobRespDTO getJob(Long id);

    /**
     * 触发岗位采集
     */
    JobCrawlStatus triggerCrawl();

    /**
     * 查询采集状态
     */
    JobCrawlStatus crawlStatus();

    /**
     * 手动导入岗位
     */
    int importJobs(JobImportReqDTO requestParam);

    /**
     * 生成岗位画像
     */
    JobRespDTO generateProfile(Long id);
}
