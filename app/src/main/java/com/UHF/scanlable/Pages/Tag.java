package com.UHF.scanlable.Pages;

import android.os.Parcel;
import android.os.Parcelable;

public class Tag implements Parcelable {
    private Integer assetId;
    private String assetName;
    private String tagId;
    private String theRoomNo;
    private String status;
    private boolean isChecked; // New field to track the checked state
    private Integer uniqueReportKey;
    private String expectedRoom;
    private String expectedFloor;
    private String expectedArea;
    private String scannedArea;

    // Constructor
//    public Tag(Integer assetId, String assetName, String tagId, String theRoomNo, String status) {
//        this.assetId = assetId;
//        this.assetName = assetName;
//        this.tagId = tagId;
//        this.theRoomNo = theRoomNo;
//        this.status = status;
//        this.isChecked = false; // Initialize as unchecked
//    }
    public Tag(Integer assetId, String assetName, String tagId, String theRoomNo, String status, Integer uniqueReportKey) {
        this.assetId = assetId;
        this.assetName = assetName;
        this.tagId = tagId;
        this.theRoomNo = theRoomNo;
        this.status = status;
        this.isChecked = false;    // Initialize as unchecked
        this.uniqueReportKey = uniqueReportKey;
    }

    // Constructor for Parcel
    protected Tag(Parcel in) {
        if (in.readByte() == 0) {
            assetId = null;
        } else {
            assetId = in.readInt();
        }
        assetName = in.readString();
        tagId = in.readString();
        theRoomNo = in.readString();
        status = in.readString();
        isChecked = in.readByte() != 0;

        // Handle uniqueReportKey null check
        if (in.readByte() == 0) {
            uniqueReportKey = null;
        } else {
            uniqueReportKey = in.readInt();
        }

        expectedRoom = in.readString();
        expectedFloor = in.readString();
        expectedArea = in.readString();
        scannedArea = in.readString();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        // Handle assetId (already correct)
        if (assetId == null) {
            dest.writeByte((byte) 0);
        } else {
            dest.writeByte((byte) 1);
            dest.writeInt(assetId);
        }

        dest.writeString(assetName);
        dest.writeString(tagId);
        dest.writeString(theRoomNo);
        dest.writeString(status);
        dest.writeByte((byte) (isChecked ? 1 : 0));

        // Add null check for uniqueReportKey
        if (uniqueReportKey == null) {
            dest.writeByte((byte) 0);
        } else {
            dest.writeByte((byte) 1);
            dest.writeInt(uniqueReportKey);
        }

        dest.writeString(expectedRoom);
        dest.writeString(expectedFloor);
        dest.writeString(expectedArea);
        dest.writeString(scannedArea);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<Tag> CREATOR = new Creator<Tag>() {
        @Override
        public Tag createFromParcel(Parcel in) {
            return new Tag(in);
        }

        @Override
        public Tag[] newArray(int size) {
            return new Tag[size];
        }
    };

    // Getters and setters
    public Integer getAssetId() {
        return assetId;
    }

    public void setAssetId(Integer assetId) {
        this.assetId = assetId;
    }

    public String getAssetName() {
        return assetName;
    }

    public void setAssetName(String assetName) {
        this.assetName = assetName;
    }

    public String getTagId() {
        return tagId;
    }

    public void setTagId(String tagId) {
        this.tagId = tagId;
    }

    public String getTheRoomNo() {
        return theRoomNo;
    }

    public void setTheRoomNo(String theRoomNo) {
        this.theRoomNo = theRoomNo;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isChecked() {
        return isChecked;
    }

    public void setChecked(boolean checked) {
        isChecked = checked;
    }

    public Integer getUniqueReportKey() {
        return uniqueReportKey;
    }

    public void setUniqueReportKey(Integer uniqueReportKey) {
        this.uniqueReportKey = uniqueReportKey;
    }

    public String getExpectedRoom() {
        return expectedRoom;
    }

    public void setExpectedRoom(String expectedRoom) {
        this.expectedRoom = expectedRoom;
    }

    public String getExpectedFloor() {
        return expectedFloor;
    }

    public void setExpectedFloor(String expectedFloor) {
        this.expectedFloor = expectedFloor;
    }

    public String getExpectedArea() {
        return expectedArea;
    }

    public void setExpectedArea(String expectedArea) {
        this.expectedArea = expectedArea;
    }

    public String getScannedArea() {
        return scannedArea;
    }

    public void setScannedArea(String scannedArea) {
        this.scannedArea = scannedArea;
    }
}