package com.UHF.scanlable.api.bulk;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class BulkTransferRequest {

@SerializedName("AreaId")
private int AreaId;
@SerializedName("FloorId")
private int FloorId;
@SerializedName("RoomNumber")
private String RoomNumber;
@SerializedName("TagIds")
private List<String> TagIds;

    public BulkTransferRequest(int areaId, int floorId, String roomId, List<String> tagIds) {
        AreaId = areaId;
        FloorId = floorId;
        RoomNumber = roomId;
        TagIds = tagIds;
    }

    public int getAreaId() {
        return AreaId;
    }

    public void setAreaId(int areaId) {
        AreaId = areaId;
    }

    public int getFloorId() {
        return FloorId;
    }

    public void setFloorId(int floorId) {
        FloorId = floorId;
    }

    public String getRoomId() {
        return RoomNumber;
    }

    public void setRoomId(String roomId) {
        RoomNumber = roomId;
    }

    public List<String> getTagIds() {
        return TagIds;
    }

    public void setTagIds(List<String> tagIds) {
        TagIds = tagIds;
    }
}
