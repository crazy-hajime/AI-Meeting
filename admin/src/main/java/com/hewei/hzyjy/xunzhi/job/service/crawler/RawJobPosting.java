package com.hewei.hzyjy.xunzhi.job.service.crawler;

import java.util.Date;

/**
 * 采集到的原始岗位数据
 */
public record RawJobPosting(
        String externalId,
        String title,
        String company,
        String city,
        String batch,
        String industry,
        String nature,
        String description,
        String appLink,
        String sourceLink,
        String deadline,
        Date publishTime,
        String fingerprint,
        String status
) {
}
