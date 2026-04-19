package com.UHF.scanlable.Pages.room;

// RoomAdapter.java

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.UHF.scanlable.R;
import com.UHF.scanlable.api.room.RoomListResponse;

import java.util.List;

public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.RoomViewHolder> {

    private List<RoomListResponse> roomList;

    public RoomAdapter(List<RoomListResponse> roomList) {
        this.roomList = roomList;
    }

    @NonNull
    @Override
    public RoomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.floorvalues, parent, false); // Reuse layout
        return new RoomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RoomViewHolder holder, int position) {
        RoomListResponse room = roomList.get(position);
        holder.textView.setText(room.getRoomNumber()); // or room.getRoomNumber() + " (" + room.getAreaName() + ")"
        holder.circleAvatar.setText(String.valueOf(room.getAssetCountInRoom()));
        holder.circleAvatar.setVisibility(View.VISIBLE); // Show asset count for rooms
    }

    @Override
    public int getItemCount() {
        return roomList != null ? roomList.size() : 0;
    }

    public void updateList(List<RoomListResponse> newList) {
        roomList = newList;
        notifyDataSetChanged();
    }

    static class RoomViewHolder extends RecyclerView.ViewHolder {
        TextView textView;
        TextView circleAvatar;

        public RoomViewHolder(@NonNull View itemView) {
            super(itemView);
            textView = itemView.findViewById(R.id.textView);
            circleAvatar = itemView.findViewById(R.id.circleAvatar);
        }
    }
}