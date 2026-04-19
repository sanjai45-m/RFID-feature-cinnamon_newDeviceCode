package com.UHF.scanlable.api.dashboard;

// AssetCountResponse.java

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class AssetCountResponse {
    @SerializedName("assestCount")
    private List<AssetCount> assetCount;

    public List<AssetCount> getAssetCount() {
        return assetCount;
    }

    public void setAssetCount(List<AssetCount> assetCount) {
        this.assetCount = assetCount;
    }

    public static class AssetCount {
        @SerializedName("assetStatusId")
        private int assetStatusId;

        @SerializedName("statusName")
        private String statusName;

        @SerializedName("count")
        private int count;

        public int getAssetStatusId() {
            return assetStatusId;
        }

        public void setAssetStatusId(int assetStatusId) {
            this.assetStatusId = assetStatusId;
        }

        public String getStatusName() {
            return statusName;
        }

        public void setStatusName(String statusName) {
            this.statusName = statusName;
        }

        public int getCount() {
            return count;
        }

        public void setCount(int count) {
            this.count = count;
        }
    }
}