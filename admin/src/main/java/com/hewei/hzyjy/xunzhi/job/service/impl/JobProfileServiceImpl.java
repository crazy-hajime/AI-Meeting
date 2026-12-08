package com.hewei.hzyjy.xunzhi.job.service.impl;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hewei.hzyjy.xunzhi.common.convention.exception.ClientException;
import com.hewei.hzyjy.xunzhi.job.config.JobCrawlProperties;
import com.hewei.hzyjy.xunzhi.job.dao.entity.JobPostingDO;
import com.hewei.hzyjy.xunzhi.job.service.JobProfileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 基于大模型的岗位画像生成实现。
 * 数据源只有岗位名称与行业信息，通过模型推断职责、要求与面试关注点。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JobProfileServiceImpl implements JobProfileService {

    private static final String SYSTEM_PROMPT = """
            你是资深校园招聘顾问，擅长根据岗位名称、公司与行业信息推断岗位画像。
            请只输出一个 JSON 对象，不要输出任何解释、Markdown 代码块或多余文字。
            JSON 字段固定为：
            {"summary":"一句话岗位定位","responsibilities":["职责1","职责2"],"requirements":["要求1","要求2"],"skills":["技能1","技能2"],"interviewFocus":["面试考察点1","面试考察点2"],"keywords":["关键词1","关键词2"]}
            所有内容使用中文，保持精炼、真实、可执行。
            """;

    private final ObjectProvider<ChatClient.Builder> chatClientBuilderProvider;
    private final ObjectMapper objectMapper;
    private final JobCrawlProperties properties;

    @Override
    public Profile generate(JobPostingDO job) {
        if (!properties.isAiProfileEnabled()) {
            throw new ClientException("岗位画像功能未启用，请开启 xunzhi-agent.job.ai-profile-enabled");
        }
        ChatClient.Builder builder = chatClientBuilderProvider.getIfAvailable();
        if (builder == null) {
            throw new ClientException("未找到可用的 AI 模型配置，无法生成岗位画像");
        }
        String content;
        try {
            content = builder.build()
                    .prompt()
                    .system(SYSTEM_PROMPT)
                    .user(buildUserPrompt(job))
                    .call()
                    .content();
        } catch (Exception e) {
            log.error("岗位画像生成失败，jobId={}", job.getId(), e);
            throw new ClientException("岗位画像生成失败：" + e.getMessage());
        }
        try {
            String json = extractJson(content);
            JsonNode node = objectMapper.readTree(json);
            if (!node.isObject()) {
                throw new ClientException("岗位画像生成失败：模型返回内容不是有效 JSON");
            }
            List<String> skills = new ArrayList<>();
            node.path("skills").forEach(item -> {
                if (item.isTextual() && StrUtil.isNotBlank(item.asText())) {
                    skills.add(item.asText().trim());
                }
            });
            String skillText = skills.isEmpty() ? null : truncate(String.join(",", skills), 1000);
            return new Profile(objectMapper.writeValueAsString(node), skillText);
        } catch (ClientException e) {
            throw e;
        } catch (Exception e) {
            log.error("岗位画像解析失败，jobId={}，模型返回：{}", job.getId(), content, e);
            throw new ClientException("岗位画像解析失败：" + e.getMessage());
        }
    }

    private String buildUserPrompt(JobPostingDO job) {
        StringBuilder builder = new StringBuilder();
        appendLine(builder, "公司", job.getCompany());
        appendLine(builder, "岗位", job.getTitle());
        appendLine(builder, "批次", job.getBatch());
        appendLine(builder, "地点", job.getCity());
        appendLine(builder, "行业", job.getIndustry());
        appendLine(builder, "企业性质", job.getNature());
        appendLine(builder, "投递截止", job.getDeadline());
        String description = job.getDescription();
        if (StrUtil.isNotBlank(description)) {
            builder.append("补充信息：\n").append(truncate(description, 2000));
        }
        return builder.toString();
    }

    private void appendLine(StringBuilder builder, String label, String value) {
        if (StrUtil.isNotBlank(value)) {
            builder.append(label).append("：").append(value).append('\n');
        }
    }

    private String extractJson(String content) {
        String text = StrUtil.nullToEmpty(content).trim();
        if (text.startsWith("```")) {
            int firstLineBreak = text.indexOf('\n');
            if (firstLineBreak > 0) {
                text = text.substring(firstLineBreak + 1);
            }
            if (text.endsWith("```")) {
                text = text.substring(0, text.length() - 3);
            }
        }
        int start = text.indexOf('{');
        int end = text.lastIndexOf('}');
        if (start >= 0 && end > start) {
            text = text.substring(start, end + 1);
        }
        return text.trim();
    }

    private String truncate(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength);
    }
}
