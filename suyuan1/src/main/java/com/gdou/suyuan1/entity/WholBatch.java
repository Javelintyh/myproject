package com.gdou.suyuan1.entity;

import java.io.Serializable;
import java.time.LocalDate;

public class WholBatch implements Serializable {
    private Integer wbId;
    private String batchId;
    private Integer wholId;
    private Integer sbId;
    private String type;
    private LocalDate batchDate;
    private Integer state;

    public Integer getWbId() {
        return wbId;
    }

    public void setWbId(Integer wbId) {
        this.wbId = wbId;
    }

    public String getBatchId() {
        return batchId;
    }

    public void setBatchId(String batchId) {
        this.batchId = batchId;
    }

    public Integer getWholId() {
        return wholId;
    }

    public void setWholId(Integer wholId) {
        this.wholId = wholId;
    }

    public Integer getSbId() {
        return sbId;
    }

    public void setSbId(Integer sbId) {
        this.sbId = sbId;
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

    public Integer getState() {
        return state;
    }

    public void setState(Integer state) {
        this.state = state;
    }
}

