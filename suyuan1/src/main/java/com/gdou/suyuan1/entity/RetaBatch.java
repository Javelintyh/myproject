package com.gdou.suyuan1.entity;

import java.io.Serializable;
import java.time.LocalDate;

public class RetaBatch implements Serializable {
    private Integer rbId;
    private String batchId;
    private Integer retaId;
    private Integer wbId;
    private String type;
    private LocalDate batchDate;
    private String sourceId;
    private String sourceQr;
    private Integer state;

    public Integer getRbId() {
        return rbId;
    }

    public void setRbId(Integer rbId) {
        this.rbId = rbId;
    }

    public String getBatchId() {
        return batchId;
    }

    public void setBatchId(String batchId) {
        this.batchId = batchId;
    }

    public Integer getRetaId() {
        return retaId;
    }

    public void setRetaId(Integer retaId) {
        this.retaId = retaId;
    }

    public Integer getWbId() {
        return wbId;
    }

    public void setWbId(Integer wbId) {
        this.wbId = wbId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public LocalDate getBatchDate() {
        return batchDate;
    }

    public void setBatchDate(LocalDate batchDate) {
        this.batchDate = batchDate;
    }

    public String getSourceId() {
        return sourceId;
    }

    public void setSourceId(String sourceId) {
        this.sourceId = sourceId;
    }

    public String getSourceQr() {
        return sourceQr;
    }

    public void setSourceQr(String sourceQr) {
        this.sourceQr = sourceQr;
    }

    public Integer getState() {
        return state;
    }

    public void setState(Integer state) {
        this.state = state;
    }
}

