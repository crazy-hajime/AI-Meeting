package com.hewei.hzyjy.xunzhi.job.service.crawler;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * SmaWiki 校园招聘数据适配器。
 * 页面内嵌 META 描述当日数据版本与分片文件，分片数据位于 /campus/data/{file}.json。
 */
@Slf4j
@Component
public class SmaWikiCampusAdapter {

    private static final String PAGE_URL = "https://campus.sma-wiki.cn/campus/campus_recruit.html?channel=bz";
    private static final String DATA_URL_TEMPLATE = "https://campus.sma-wiki.cn/campus/data/%s.json";
    private static final Pattern META_PATTERN = Pattern.compile("const\\s+META\\s*=\\s*(\\{.*?})\\s*;", Pattern.DOTALL);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-M-d");

    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public SmaWikiCampusAdapter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    /**
     * 数据源元信息
     */
    public record Meta(String ver, List<String> files, long total) {
    }

    /**
     * 获取数据源元信息
     */
    public Meta fetchMeta() throws IOException, InterruptedException {
        String html = get(PAGE_URL);
        Matcher matcher = META_PATTERN.matcher(html);
        if (!matcher.find()) {
            throw new IOException("未能在页面中解析到 META 数据");
        }
        JsonNode metaNode = objectMapper.readTree(matcher.group(1));
        List<String> files = new ArrayList<>();
        metaNode.path("files").forEach(node -> files.add(node.asText()));
        return new Meta(metaNode.path("ver").asText(), files, metaNode.path("total").asLong());
    }

    /**
     * 拉取单个分片并映射为原始岗位
     */
    public List<RawJobPosting> fetchBatch(String file) throws IOException, InterruptedException {
        String url = String.format(DATA_URL_TEMPLATE, file);
        JsonNode root = objectMapper.readTree(get(url));
        List<RawJobPosting> result = new ArrayList<>();
        if (!root.isArray()) {
            return result;
        }
        for (JsonNode node : root) {
            RawJobPosting raw = map(node);
            if (raw != null) {
                result.add(raw);
            }
        }
        return result;
    }

    private RawJobPosting map(JsonNode node) {
        String company = text(node, "company");
        String positions = text(node, "positions");
        if (StrUtil.isBlank(company) || StrUtil.isBlank(positions)) {
            return null;
        }
        String location = text(node, "location");
        String batch = text(node, "batch");
        String industry = text(node, "industry");
        String nature = text(node, "nature");
        String evaluation = text(node, "evaluation");
        String deadline = text(node, "deadline");

        String fingerprint = DigestUtil.sha256Hex(String.join("|", company, batch, positions, location));
        String description = buildDescription(company, positions, batch, location, industry, nature, deadline, evaluation);

        return new RawJobPosting(
                fingerprint,
                truncate(positions, 500),
                truncate(company, 250),
                truncate(location, 500),
                truncate(batch, 60),
                truncate(industry, 60),
                truncate(nature, 60),
                description,
                truncate(text(node, "appLink"), 1000),
                truncate(text(node, "sourceLink"), 1000),
                truncate(deadline, 60),
                parseDate(text(node, "fullDate")),
                fingerprint,
                resolveStatus(deadline)
        );
    }

    private String buildDescription(String company, String positions, String batch, String location,
                                    String industry, String nature, String deadline, String evaluation) {
        StringBuilder builder = new StringBuilder(256);
        appendLine(builder, "岗位", positions);
        appendLine(builder, "公司", company);
        appendLine(builder, "批次", batch);
        appendLine(builder, "地点", location);
        appendLine(builder, "行业", industry);
        appendLine(builder, "企业性质", nature);
        appendLine(builder, "投递截止", deadline);
        appendLine(builder, "企业简介", evaluation);
        return builder.toString().trim();
    }

    private void appendLine(StringBuilder builder, String label, String value) {
        if (StrUtil.isNotBlank(value)) {
            builder.append(label).append("：").append(value).append('\n');
        }
    }

    private String resolveStatus(String deadline) {
        LocalDate deadlineDate = parseLocalDate(deadline, DATE_FORMAT);
        if (deadlineDate != null && deadlineDate.isBefore(LocalDate.now())) {
            return "CLOSED";
        }
        return "OPEN";
    }

    private Date parseDate(String value) {
        LocalDate date = parseLocalDate(value, DateTimeFormatter.ISO_LOCAL_DATE);
        if (date == null) {
            date = parseLocalDate(value, DATE_FORMAT);
        }
        return date == null ? null : Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    private LocalDate parseLocalDate(String value, DateTimeFormatter formatter) {
        if (StrUtil.isBlank(value)) {
            return null;
        }
        try {
            return LocalDate.parse(value.trim(), formatter);
        } catch (Exception ignored) {
            return null;
        }
    }

    private String get(String url) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(60))
                .header("User-Agent", "Mozilla/5.0 (compatible; XunZhiJobCrawler/1.0)")
                .header("Accept", "application/json,text/html")
                .GET()
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() != 200) {
            throw new IOException("请求失败，状态码 " + response.statusCode() + "，地址 " + url);
        }
        return response.body();
    }

    private String text(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value == null || value.isNull() ? null : value.asText();
    }

    private String truncate(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength);
    }
}
