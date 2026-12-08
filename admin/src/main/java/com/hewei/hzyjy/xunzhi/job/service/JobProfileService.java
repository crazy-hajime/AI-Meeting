package com.hewei.hzyjy.xunzhi.job.service;

import com.hewei.hzyjy.xunzhi.job.dao.entity.JobPostingDO;

/**
 * 岗位画像生成服务
 */
public interface JobProfileService {

    /**
     * 生成岗位画像
     *
     * @param job 岗位信息
     * @return 画像结果
     */
    Profile generate(JobPostingDO job);

    /**
     * 画像结果
     *
     * @param json   画像 JSON
     * @param skills 技能标签，逗号分隔
     */
    record Profile(String json, String skills) {
    }
}
