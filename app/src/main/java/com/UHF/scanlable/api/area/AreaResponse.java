package com.UHF.scanlable.api.area;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class AreaResponse {
    @SerializedName("responses")
    private List<Area> responses;

    public List<Area> getResponses() {
        return responses;
    }

    public void setResponses(List<Area> responses) {
        this.responses = responses;
    }

    public static class Area {
        @SerializedName("areaId")
        private int areaId;

        @SerializedName("areaName")
        private String areaName;

        @SerializedName("description")
        private String description;

        @SerializedName("assetcount")
        private int assetCount;

        public int getAreaId() {
            return areaId;
        }

        public void setAreaId(int areaId) {
            this.areaId = areaId;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getAreaName() {
            return areaName;
        }

        public void setAreaName(String areaName) {
            this.areaName = areaName;
        }

        public int getAssetCount() {
            return assetCount;
        }

        public void setAssetCount(int assetCount) {
            this.assetCount = assetCount;
        }
    }
}