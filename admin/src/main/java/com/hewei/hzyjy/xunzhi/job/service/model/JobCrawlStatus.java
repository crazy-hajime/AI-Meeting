package com.hewei.hzyjy.xunzhi.job.service.model;

import lombok.Data;

import java.util.Date;

/**
 * 岗位采集任务状态
 */
@Data
public class JobCrawlStatus {

    public static final String IDLE = "IDLE";
    public static final String RUNNING = "RUNNING";
    public static final String SUCCESS = "SUCCESS";
    public static final String FAILED = "FAILED";

    /**
     * 任务状态
     */
    private String state = IDLE;

    /**
     * 数据版本（数据源日期）
     */
    private String version;

    /**
     * 开始时间
     */
    private Date startedAt;

    /**
     * 结束时间
     */
    private Date finishedAt;

    /**
     * 拉取到的岗位数
     */
    private int fetched;

    /**
     * 写入数据库的岗位数
     */
    private int persisted;

    /**
     * 失败文件数
     */
    private int failedFiles;

    /**
     * 结果说明
     */
    private String message;

    public static JobCrawlStatus idle() {
        JobCrawlStatus status = new JobCrawlStatus();
        status.setState(IDLE);
        status.setMessage("尚未执行采集");
        return status;
    }
}
