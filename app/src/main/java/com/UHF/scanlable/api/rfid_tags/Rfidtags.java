package com.UHF.scanlable.api.rfid_tags;

import java.util.List;

public class Rfidtags {
    private String AssetName;
    private List<String> TagIds;

    public Rfidtags(String assetName, List<String> tagIds) {
        this.AssetName = assetName;
        this.TagIds = tagIds;
    }

    public String getAssetName() {
        return AssetName;
    }

    public void setAssetName(String assetName) {
        AssetName = assetName;
    }

    public List<String> getTagIds() {
        return TagIds;
    }

    public void setTagIds(List<String> tagIds) {
        TagIds = tagIds;
    }
}
