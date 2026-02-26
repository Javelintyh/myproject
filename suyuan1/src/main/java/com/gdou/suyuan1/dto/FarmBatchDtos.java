package com.gdou.suyuan1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "FarmBatchDtos", description = "养殖批号请求")
public class FarmBatchDtos {
    @Schema(name = "CreateRequest", description = "新建养殖批号")
    public static class CreateRequest {
        @Schema(description = "品种", example = "生猪")
        private String type;
        @Schema(description = "动物检疫合格证编号", example = "AQ-2025-0001")
        private String acqId;
        @Schema(description = "官方检疫员名称", example = "张三")
        private String testName;
        @Schema(description = "批次日期", example = "2025-10-08")
        private LocalDate batchDate;
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public String getAcqId() { return acqId; }
        public void setAcqId(String acqId) { this.acqId = acqId; }
        public String getTestName() { return testName; }
        public void setTestName(String testName) { this.testName = testName; }
        public LocalDate getBatchDate() { return batchDate; }
        public void setBatchDate(LocalDate batchDate) { this.batchDate = batchDate; }
    }

    @Schema(name = "UpdateRequest", description = "更新养殖批号")
    public static class UpdateRequest {
        @NotNull
        @Schema(description = "主键ID", example = "1")
        private Integer fbId;
        @Schema(description = "品种", example = "生猪")
        private String type;
        @Schema(description = "动物检疫合格证编号", example = "AQ-2025-0001")
        private String acqId;
        @Schema(description = "官方检疫员名称", example = "张三")
        private String testName;
        @Schema(description = "批次日期", example = "2025-10-08")
        private LocalDate batchDate;
        @Schema(description = "状态", example = "1")
        private Integer state;
        @Schema(description = "是否发布", example = "true")
        private Boolean publish;

        public Integer getFbId() { return fbId; }
        public void setFbId(Integer fbId) { this.fbId = fbId; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public String getAcqId() { return acqId; }
        public void setAcqId(String acqId) { this.acqId = acqId; }
        public String getTestName() { return testName; }
        public void setTestName(String testName) { this.testName = testName; }
        public LocalDate getBatchDate() { return batchDate; }
        public void setBatchDate(LocalDate batchDate) { this.batchDate = batchDate; }
        public Integer getState() { return state; }
        public void setState(Integer state) { this.state = state; }
        public Boolean getPublish() { return publish; }
        public void setPublish(Boolean publish) { this.publish = publish; }
    }
}

