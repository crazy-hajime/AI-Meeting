package com.hewei.hzyjy.xunzhi.job.api.io.req;

import lombok.Data;

/**
 * 岗位分页查询请求
 */
@Data
public class JobPageReqDTO {

    /**
     * 当前页码
     */
    private Integer pageNum = 1;

    /**
     * 每页数量
     */
    private Integer pageSize = 10;

    /**
     * 关键词（岗位名/公司/地点）
     */
    private String keyword;

    /**
     * 城市
     */
    private String city;

    /**
     * 行业
     */
    private String industry;

    /**
     * 招聘批次
     */
    private String batch;

    /**
     * 公司名称
     */
    private String company;

    /**
     * 仅看今日新增
     */
    private Boolean todayOnly;

    /**
     * 状态：OPEN/CLOSED
     */
    private String status;
}
