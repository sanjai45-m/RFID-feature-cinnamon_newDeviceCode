package com.UHF.scanlable.api.room;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class RoomResponse2 {
    private List<Room> responses;

    public List<Room> getResponses() {
        return responses;
    }

    public void setResponses(List<Room> responses) {
        this.responses = responses;
    }

    public static class Room{
        @SerializedName("roomId")
        public int roomId;
        @SerializedName("roomNumber")
        public String roomNumber;
        @SerializedName("floorId")
        public  int floorId;

        public int getRoomId() {
            return roomId;
        }

        public void setRoomId(int roomId) {
            this.roomId = roomId;
        }

        public String getRoomNumber() {
            return roomNumber;
        }

        public void setRoomNumber(String roomNumber) {
            this.roomNumber = roomNumber;
        }

        public int getFloorId() {
            return floorId;
        }

        public void setFloorId(int floorId) {
            this.floorId = floorId;
        }
    }
}
