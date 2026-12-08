package com.hewei.hzyjy.xunzhi.job.api.io.req;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

/**
 * 手动导入岗位请求
 */
@Data
public class JobImportReqDTO {

    @Valid
    private List<Item> items;

    @Data
    public static class Item {

        @NotBlank(message = "公司名称不能为空")
        private String company;

        @NotBlank(message = "岗位名称不能为空")
        private String title;

        private String city;

        private String batch;

        private String industry;

        private String description;

        private String appLink;

        private String sourceLink;

        private String deadline;

        private Integer salaryMin;

        private Integer salaryMax;

        private String experience;

        private String education;
    }
}
