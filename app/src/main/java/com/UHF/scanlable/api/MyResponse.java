package com.UHF.scanlable.api;


import com.UHF.scanlable.Pages.Tag;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class MyResponse {
    @SerializedName("responses")
    private List<Tag> responses;

    public List<Tag> getResponses() {
        return responses;
    }

    public void setResponses(List<Tag> responses) {
        this.responses = responses;
    }
}
