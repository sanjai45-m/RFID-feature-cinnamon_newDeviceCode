package com.UHF.scanlable.api.room;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class RoomResponseForFloorId {
    @SerializedName("responses")
    private List<Room> roomList;

    public List<Room> getRoomList() {
        return roomList;
    }

    public void setRoomList(List<Room> roomList) {
        this.roomList = roomList;
    }

    public static class Room{
        @SerializedName("roomId")
        private int roomId;
        @SerializedName("roomName")
        private String roomName;
        @SerializedName("floorId")
        private int floorId;

        public int getRoomId() {
            return roomId;
        }

        public void setRoomId(int roomId) {
            this.roomId = roomId;
        }

        public String getRoomName() {
            return roomName;
        }

        public void setRoomName(String roomName) {
            this.roomName = roomName;
        }

        public int getFloorId() {
            return floorId;
        }

        public void setFloorId(int floorId) {
            this.floorId = floorId;
        }
    }




}
