package com.hewei.hzyjy.xunzhi.job.api.io.resp;

import lombok.Data;

import java.util.Date;

/**
 * 岗位信息响应
 */
@Data
public class JobRespDTO {

    private Long id;

    private String source;

    private String title;

    private String company;

    private String city;

    private Integer salaryMin;

    private Integer salaryMax;

    private String experience;

    private String education;

    private String description;

    private String parsedJson;

    private String skills;

    private String batch;

    private String industry;

    private String nature;

    private String appLink;

    private String sourceLink;

    private String deadline;

    private Date publishTime;

    private Date crawlTime;

    private String status;
}
