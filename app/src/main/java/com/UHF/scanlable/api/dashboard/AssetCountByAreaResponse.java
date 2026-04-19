package com.UHF.scanlable.api.dashboard;

import com.google.gson.annotations.SerializedName;

public class AssetCountByAreaResponse {
    @SerializedName("areaId")
    private int areaId;

    @SerializedName("encAreaId")
    private String encAreaId;

    @SerializedName("areaName")
    private String areaName;

    @SerializedName("assetCount")
    private int assetCount;

    @SerializedName("branchId")
    private int branchId;

    @SerializedName("userId")
    private int userId;

    @SerializedName("branchName")
    private String branchName;

    // Getters
    public String getAreaName() {
        return areaName;
    }

    public int getAssetCount() {
        return assetCount;
    }
}