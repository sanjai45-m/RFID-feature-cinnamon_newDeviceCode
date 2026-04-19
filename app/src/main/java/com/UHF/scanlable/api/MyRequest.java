package com.UHF.scanlable.api;


import com.google.gson.annotations.SerializedName;

import java.util.List;

public class MyRequest {
    @SerializedName("strings")
    private List<String> tagData;

    public MyRequest(List<String> tagData) {
        this.tagData = tagData;
    }

    // Getter and setter
    public List<String> getTagData() {
        return tagData;
    }

    public void setTagData(List<String> tagData) {
        this.tagData = tagData;
    }
}


