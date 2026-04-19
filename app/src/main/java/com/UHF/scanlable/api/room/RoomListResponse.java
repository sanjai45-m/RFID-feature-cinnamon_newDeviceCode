package com.UHF.scanlable.api.room;

import com.google.gson.annotations.SerializedName;

public class RoomListResponse {
    @SerializedName("roomID")
    private int roomID;

    @SerializedName("roomNumber")
    private String roomNumber;

    @SerializedName("assetCountInRoom")
    private int assetCountInRoom;

    @SerializedName("roomTypeID")
    private int roomTypeID;

    @SerializedName("floorID")
    private int floorID;

    @SerializedName("floorName")
    private String floorName;

    @SerializedName("areaID")
    private int areaID;

    @SerializedName("areaName")
    private String areaName;

    @SerializedName("branchId")
    private int branchId;

    @SerializedName("createdBy")
    private int createdBy;

    @SerializedName("createdDate")
    private String createdDate; // Change from Date to String

    @SerializedName("updatedDate")
    private String updatedDate; // Change from Date to String

    @SerializedName("updateBy")
    private Integer updateBy; // Using Integer to handle null

    @SerializedName("status")
    private boolean status;

    @SerializedName("userId")
    private int userId;

    // Getters and Setters
    public int getRoomID() {
        return roomID;
    }

    public void setRoomID(int roomID) {
        this.roomID = roomID;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public int getAssetCountInRoom() {
        return assetCountInRoom;
    }

    public void setAssetCountInRoom(int assetCountInRoom) {
        this.assetCountInRoom = assetCountInRoom;
    }

    public int getRoomTypeID() {
        return roomTypeID;
    }

    public void setRoomTypeID(int roomTypeID) {
        this.roomTypeID = roomTypeID;
    }

    public int getFloorID() {
        return floorID;
    }

    public void setFloorID(int floorID) {
        this.floorID = floorID;
    }

    public String getFloorName() {
        return floorName;
    }

    public void setFloorName(String floorName) {
        this.floorName = floorName;
    }

    public int getAreaID() {
        return areaID;
    }

    public void setAreaID(int areaID) {
        this.areaID = areaID;
    }

    public String getAreaName() {
        return areaName;
    }

    public void setAreaName(String areaName) {
        this.areaName = areaName;
    }

    public int getBranchId() {
        return branchId;
    }

    public void setBranchId(int branchId) {
        this.branchId = branchId;
    }

    public int getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(int createdBy) {
        this.createdBy = createdBy;
    }

    public String getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(String createdDate) {
        this.createdDate = createdDate;
    }


    public Integer getUpdateBy() {
        return updateBy;
    }

    public void setUpdateBy(Integer updateBy) {
        this.updateBy = updateBy;
    }

    public String getUpdatedDate() {
        return updatedDate;
    }

    public void setUpdatedDate(String updatedDate) {
        this.updatedDate = updatedDate;
    }

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    // Optional: toString() method for debugging
    @Override
    public String toString() {
        return "RoomListResponse{" +
                "roomID=" + roomID +
                ", roomNumber='" + roomNumber + '\'' +
                ", assetCountInRoom=" + assetCountInRoom +
                ", roomTypeID=" + roomTypeID +
                ", floorID=" + floorID +
                ", floorName='" + floorName + '\'' +
                ", areaID=" + areaID +
                ", areaName='" + areaName + '\'' +
                ", branchId=" + branchId +
                ", createdBy=" + createdBy +
                ", createdDate=" + createdDate +
                ", updateBy=" + updateBy +
                ", updatedDate=" + updatedDate +
                ", status=" + status +
                ", userId=" + userId +
                '}';
    }
}