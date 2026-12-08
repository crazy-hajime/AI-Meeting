package com.hewei.hzyjy.xunzhi.job.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 岗位采集配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "xunzhi-agent.job")
public class JobCrawlProperties {

    /**
     * 是否启用岗位采集
     */
    private boolean enabled = true;

    /**
     * 是否启用每日定时采集
     */
    private boolean autoCrawlEnabled = true;

    /**
     * 定时采集 cron
     */
    private String cron = "0 30 6 * * ?";

    /**
     * 批量写库大小
     */
    private int batchSize = 500;

    /**
     * 是否启用 AI 岗位画像生成
     */
    private boolean aiProfileEnabled = true;
}
