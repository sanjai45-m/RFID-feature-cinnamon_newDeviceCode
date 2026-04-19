package com.UHF.scanlable.api.dashboard;

import com.google.gson.annotations.SerializedName;
import java.util.Date;
import java.util.List;

public class RFIDScanResponse {
    @SerializedName("reportDate")
    private String reportDate;

    @SerializedName("foundCount")
    private int foundCount;

    @SerializedName("notFoundCount")
    private int notFoundCount;

    @SerializedName("invalidCount")
    private int invalidCount;

    @SerializedName("totalCount")
    private int totalCount;

    // Getters and Setters
    public String getReportDate() {
        return reportDate;
    }

    public void setReportDate(String reportDate) {
        this.reportDate = reportDate;
    }

    public int getFoundCount() {
        return foundCount;
    }

    public void setFoundCount(int foundCount) {
        this.foundCount = foundCount;
    }

    public int getNotFoundCount() {
        return notFoundCount;
    }

    public void setNotFoundCount(int notFoundCount) {
        this.notFoundCount = notFoundCount;
    }

    public int getInvalidCount() {
        return invalidCount;
    }

    public void setInvalidCount(int invalidCount) {
        this.invalidCount = invalidCount;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }
}