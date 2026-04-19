package com.UHF.scanlable.api.area;

import com.google.gson.annotations.SerializedName;

public class AreaID {
    @SerializedName("areaId")
    private int areaId;

    public int getAreaId() {
        return areaId;
    }

    public void setAreaId(int areaId) {
        this.areaId = areaId;
    }
}


