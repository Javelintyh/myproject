package com.gdou.suyuan1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "RetaBatchDtos", description = "零售批号请求")
public class RetaBatchDtos {
    @Schema(name = "CreateRequest", description = "新建零售批号")
    public static class CreateRequest {
        @Schema(description = "上游批发批号ID", example = "1")
        private Integer wbId;
        @Schema(description = "产品类型", example = "猪肉")
        private String type;
        @Schema(description = "批次日期", example = "2025-10-08")
        private LocalDate batchDate;
        @Schema(description = "溯源标识码(可选，确认后系统生成)")
        private String sourceId;
        @Schema(description = "溯源二维码payload(可选)")
        private String sourceQr;
        public Integer getWbId() { return wbId; }
        public void setWbId(Integer wbId) { this.wbId = wbId; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public LocalDate getBatchDate() { return batchDate; }
        public void setBatchDate(LocalDate batchDate) { this.batchDate = batchDate; }
        public String getSourceId() { return sourceId; }
        public void setSourceId(String sourceId) { this.sourceId = sourceId; }
        public String getSourceQr() { return sourceQr; }
        public void setSourceQr(String sourceQr) { this.sourceQr = sourceQr; }
    }

    @Schema(name = "UpdateRequest", description = "更新零售批号")
    public static class UpdateRequest {
        @NotNull
        @Schema(description = "主键ID", example = "1")
        private Integer rbId;
        @Schema(description = "产品类型", example = "猪肉")
        private String type;
        @Schema(description = "批次日期", example = "2025-10-08")
        private LocalDate batchDate;
        @Schema(description = "溯源标识码")
        private String sourceId;
        @Schema(description = "溯源二维码payload")
        private String sourceQr;
        @Schema(description = "状态(1新建 2待确认 3已确认 4下架)", example = "3")
        private Integer state;

        public Integer getRbId() { return rbId; }
        public void setRbId(Integer rbId) { this.rbId = rbId; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public LocalDate getBatchDate() { return batchDate; }
        public void setBatchDate(LocalDate batchDate) { this.batchDate = batchDate; }
        public String getSourceId() { return sourceId; }
        public void setSourceId(String sourceId) { this.sourceId = sourceId; }
        public String getSourceQr() { return sourceQr; }
        public void setSourceQr(String sourceQr) { this.sourceQr = sourceQr; }
        public Integer getState() { return state; }
        public void setState(Integer state) { this.state = state; }
    }
}

