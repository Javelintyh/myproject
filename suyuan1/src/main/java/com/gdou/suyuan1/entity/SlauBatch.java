package com.gdou.suyuan1.entity;

import java.io.Serializable;
import java.time.LocalDate;

public class SlauBatch implements Serializable {
    private Integer sbId;
    private String batchId;
    private Integer slauId;
    private Integer fbId;
    private String type;
    private String quaId;
    private String testName;
    private LocalDate batchDate;
    private Integer state;

    public Integer getsbId() {
        return sbId;
    }

    public void setsbId(Integer sbId) {
        this.sbId = sbId;
    }

    public String getBatchId() {
        return batchId;
    }

    public void setBatchId(String batchId) {
        this.batchId = batchId;
    }

    public Integer getSlauId() {
        return slauId;
    }

    public void setSlauId(Integer slauId) {
        this.slauId = slauId;
    }

    public Integer getFbId() {
        return fbId;
    }

    public void setFbId(Integer fbId) {
        this.fbId = fbId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getQuaId() {
        return quaId;
    }

    public void setQuaId(String quaId) {
        this.quaId = quaId;
    }

    public String getTestName() {
        return testName;
    }

    public void setTestName(String testName) {
        this.testName = testName;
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

