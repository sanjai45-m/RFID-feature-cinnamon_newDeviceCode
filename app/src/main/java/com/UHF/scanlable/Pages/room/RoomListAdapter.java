package com.UHF.scanlable.Pages.room;

// RoomListAdapter.java

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.UHF.scanlable.R;
import com.UHF.scanlable.api.room.RoomListResponse;

import java.util.List;

public class RoomListAdapter extends RecyclerView.Adapter<RoomListAdapter.RoomViewHolder> {

    private List<RoomListResponse> roomList;
    private OnRoomClickListener listener;

    public RoomListAdapter(List<RoomListResponse> roomList, OnRoomClickListener listener) {
        this.roomList = roomList;
        this.listener = listener;
    }
    public interface OnRoomClickListener {
        void onRoomClick(String roomNumber, int assetCount);
    }

    @NonNull
    @Override
    public RoomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_room, parent, false);
        return new RoomViewHolder(view);
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onBindViewHolder(@NonNull RoomViewHolder holder, int position) {
        RoomListResponse room = roomList.get(position);
        holder.roomNumber.setText("Room Number: " + room.getRoomNumber());
        holder.assetCount.setText(String.valueOf(room.getAssetCountInRoom()));
        holder.areaName.setText(room.getAreaName());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onRoomClick(room.getRoomNumber(), room.getAssetCountInRoom());
            }
        });
    }

    @Override
    public int getItemCount() {
        return roomList != null ? roomList.size() : 0;
    }

    public void updateList(List<RoomListResponse> newList) {
        this.roomList = newList;
        notifyDataSetChanged();
    }

    static class RoomViewHolder extends RecyclerView.ViewHolder {
        TextView roomNumber, assetCount, areaName;

        public RoomViewHolder(@NonNull View itemView) {
            super(itemView);
            roomNumber = itemView.findViewById(R.id.roomNumber);
            assetCount = itemView.findViewById(R.id.assetCount);
            areaName = itemView.findViewById(R.id.areaName);
        }
    }
}