package com.gdou.suyuan1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "WholBatchDtos", description = "批发批号请求")
public class WholBatchDtos {
    @Schema(name = "CreateRequest", description = "新建批发批号")
    public static class CreateRequest {
        @Schema(description = "上游屠宰批号ID", example = "1")
        private Integer sbId;
        @Schema(description = "产品类型", example = "猪肉")
        private String type;
        @Schema(description = "批次日期", example = "2025-10-08")
        private LocalDate batchDate;
        public Integer getSbId() { return sbId; }
        public void setSbId(Integer sbId) { this.sbId = sbId; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public LocalDate getBatchDate() { return batchDate; }
        public void setBatchDate(LocalDate batchDate) { this.batchDate = batchDate; }
    }

    @Schema(name = "UpdateRequest", description = "更新批发批号")
    public static class UpdateRequest {
        @NotNull
        @Schema(description = "主键ID", example = "1")
        private Integer wbId;
        @Schema(description = "产品类型", example = "猪肉")
        private String type;
        @Schema(description = "批次日期", example = "2025-10-08")
        private LocalDate batchDate;
        @Schema(description = "状态(1新建 2待确认 3已确认 4下架)", example = "2")
        private Integer state;

        public Integer getWbId() { return wbId; }
        public void setWbId(Integer wbId) { this.wbId = wbId; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public LocalDate getBatchDate() { return batchDate; }
        public void setBatchDate(LocalDate batchDate) { this.batchDate = batchDate; }
        public Integer getState() { return state; }
        public void setState(Integer state) { this.state = state; }
    }
}

