package com.UHF.scanlable.api.floor;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class FloorResponse {
    @SerializedName("responses")
    private List<Area> responses;

    public List<Area> getResponses() {
        return responses;
    }

    public void setResponses(List<Area> responses) {
        this.responses = responses;
    }

    public static class Area {

        @SerializedName("floorId")
        private int floorId;
        @SerializedName("floorName")
        private String areaName;

        public String getAreaName() {
            return areaName;
        }

        public void setAreaName(String areaName) {
            this.areaName = areaName;
        }

        public int getFloorId() {
            return floorId;
        }

        public void setFloorId(int floorId) {
            this.floorId = floorId;
        }
    }
}
