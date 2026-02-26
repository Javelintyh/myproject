package com.gdou.suyuan1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "SlauBatchDtos", description = "屠宰批号请求")
public class SlauBatchDtos {
    @Schema(name = "CreateRequest", description = "新建屠宰批号")
    public static class CreateRequest {
        @Schema(description = "上游养殖批号ID", example = "1")
        private Integer fbId;
        @Schema(description = "产品类型", example = "猪肉")
        private String type;
        @Schema(description = "肉类检验检疫合格证", example = "Q-2025-001")
        private String quaId;
        @Schema(description = "官方检验员名称", example = "李四")
        private String testName;
        @Schema(description = "批次日期", example = "2025-10-08")
        private LocalDate batchDate;
        public Integer getFbId() { return fbId; }
        public void setFbId(Integer fbId) { this.fbId = fbId; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public String getQuaId() { return quaId; }
        public void setQuaId(String quaId) { this.quaId = quaId; }
        public String getTestName() { return testName; }
        public void setTestName(String testName) { this.testName = testName; }
        public LocalDate getBatchDate() { return batchDate; }
        public void setBatchDate(LocalDate batchDate) { this.batchDate = batchDate; }
    }

    @Schema(name = "UpdateRequest", description = "更新屠宰批号")
    public static class UpdateRequest {
        @NotNull
        @Schema(description = "主键ID", example = "1")
        private Integer sbId;
        @Schema(description = "产品类型", example = "猪肉")
        private String type;
        @Schema(description = "肉类检验检疫合格证", example = "Q-2025-001")
        private String quaId;
        @Schema(description = "官方检验员名称", example = "李四")
        private String testName;
        @Schema(description = "批次日期", example = "2025-10-08")
        private LocalDate batchDate;
        @Schema(description = "状态(1新建 2待确认 3已确认 4下架)", example = "2")
        private Integer state;

        public Integer getSbId() { return sbId; }
        public void setSbId(Integer sbId) { this.sbId = sbId; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public String getQuaId() { return quaId; }
        public void setQuaId(String quaId) { this.quaId = quaId; }
        public String getTestName() { return testName; }
        public void setTestName(String testName) { this.testName = testName; }
        public LocalDate getBatchDate() { return batchDate; }
        public void setBatchDate(LocalDate batchDate) { this.batchDate = batchDate; }
        public Integer getState() { return state; }
        public void setState(Integer state) { this.state = state; }
    }
}

