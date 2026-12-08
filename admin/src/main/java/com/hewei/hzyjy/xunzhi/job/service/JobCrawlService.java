package com.hewei.hzyjy.xunzhi.job.service;

import com.hewei.hzyjy.xunzhi.job.service.model.JobCrawlStatus;

/**
 * 岗位采集服务
 */
public interface JobCrawlService {

    /**
     * 异步触发一次全量采集
     */
    JobCrawlStatus triggerAsync();

    /**
     * 当前采集状态
     */
    JobCrawlStatus currentStatus();
}
