package com.hewei.hzyjy.xunzhi.job.api;

import com.hewei.hzyjy.xunzhi.common.convention.result.PageInfo;
import com.hewei.hzyjy.xunzhi.common.convention.result.Result;
import com.hewei.hzyjy.xunzhi.common.convention.result.Results;
import com.hewei.hzyjy.xunzhi.job.api.io.req.JobImportReqDTO;
import com.hewei.hzyjy.xunzhi.job.api.io.req.JobPageReqDTO;
import com.hewei.hzyjy.xunzhi.job.api.io.resp.JobRespDTO;
import com.hewei.hzyjy.xunzhi.job.service.JobService;
import com.hewei.hzyjy.xunzhi.job.service.model.JobCrawlStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 岗位相关接口
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/xunzhi/v1/jobs")
public class JobController {

    private final JobService jobService;

    /**
     * 分页查询岗位
     */
    @GetMapping
    public Result<PageInfo<JobRespDTO>> pageJobs(JobPageReqDTO requestParam) {
        return Results.success(jobService.pageJobs(requestParam));
    }

    /**
     * 查询采集状态
     */
    @GetMapping("/crawl/status")
    public Result<JobCrawlStatus> crawlStatus() {
        return Results.success(jobService.crawlStatus());
    }

    /**
     * 触发岗位采集
     */
    @PostMapping("/crawl")
    public Result<JobCrawlStatus> triggerCrawl() {
        return Results.success(jobService.triggerCrawl());
    }

    /**
     * 手动导入岗位
     */
    @PostMapping("/import")
    public Result<Integer> importJobs(@Valid @RequestBody JobImportReqDTO requestParam) {
        return Results.success(jobService.importJobs(requestParam));
    }

    /**
     * 岗位详情
     */
    @GetMapping("/{id}")
    public Result<JobRespDTO> getJob(@PathVariable("id") Long id) {
        return Results.success(jobService.getJob(id));
    }

    /**
     * 生成岗位画像
     */
    @PostMapping("/{id}/profile")
    public Result<JobRespDTO> generateProfile(@PathVariable("id") Long id) {
        return Results.success(jobService.generateProfile(id));
    }
}
