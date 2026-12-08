package com.hewei.hzyjy.xunzhi.job.dao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 岗位信息实体
 */
@Data
@TableName("job_posting")
public class JobPostingDO {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 数据来源：sma_wiki/manual/offershow
     */
    @TableField("source")
    private String source;

    /**
     * 来源内唯一ID（指纹）
     */
    @TableField("external_id")
    private String externalId;

    /**
     * 岗位名称
     */
    @TableField("title")
    private String title;

    /**
     * 公司名称
     */
    @TableField("company")
    private String company;

    /**
     * 工作地点
     */
    @TableField("city")
    private String city;

    /**
     * 最低月薪（K）
     */
    @TableField("salary_min")
    private Integer salaryMin;

    /**
     * 最高月薪（K）
     */
    @TableField("salary_max")
    private Integer salaryMax;

    /**
     * 经验要求
     */
    @TableField("experience")
    private String experience;

    /**
     * 学历要求
     */
    @TableField("education")
    private String education;

    /**
     * 岗位描述
     */
    @TableField("description")
    private String description;

    /**
     * 岗位画像JSON
     */
    @TableField("parsed_json")
    private String parsedJson;

    /**
     * 技能标签，逗号分隔
     */
    @TableField("skills")
    private String skills;

    /**
     * 招聘批次
     */
    @TableField("batch")
    private String batch;

    /**
     * 行业
     */
    @TableField("industry")
    private String industry;

    /**
     * 企业性质
     */
    @TableField("nature")
    private String nature;

    /**
     * 投递链接
     */
    @TableField("app_link")
    private String appLink;

    /**
     * 信息来源链接
     */
    @TableField("source_link")
    private String sourceLink;

    /**
     * 投递截止日期
     */
    @TableField("deadline")
    private String deadline;

    /**
     * 发布时间
     */
    @TableField("publish_time")
    private Date publishTime;

    /**
     * 采集时间
     */
    @TableField("crawl_time")
    private Date crawlTime;

    /**
     * 去重指纹
     */
    @TableField("fingerprint")
    private String fingerprint;

    /**
     * 状态：OPEN/CLOSED
     */
    @TableField("status")
    private String status;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private Date createTime;

    /**
     * 修改时间
     */
    @TableField("update_time")
    private Date updateTime;

    /**
     * 删除标识 0：未删除 1：已删除
     */
    @TableField("del_flag")
    private Integer delFlag;
}
