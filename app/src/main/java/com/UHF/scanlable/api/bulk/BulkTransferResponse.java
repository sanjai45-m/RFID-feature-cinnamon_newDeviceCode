package com.UHF.scanlable.api.bulk;

import com.google.gson.annotations.SerializedName;

public class BulkTransferResponse {
    @SerializedName("message")
    private String message;


    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
