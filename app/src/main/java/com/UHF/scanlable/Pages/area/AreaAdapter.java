package com.UHF.scanlable.Pages.area;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.UHF.scanlable.R;
import com.UHF.scanlable.api.area.AreaResponse;

import java.util.List;

public class AreaAdapter extends RecyclerView.Adapter<AreaAdapter.AreaViewHolder> {

    private List<AreaResponse.Area> areaList;
    private OnAreaClickListener listener;

    public interface OnAreaClickListener {
        void onAreaClick(AreaResponse.Area area);
    }

    public AreaAdapter(List<AreaResponse.Area> areaList, OnAreaClickListener listener) {
        this.areaList = areaList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AreaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.floorvalues, parent, false);
        return new AreaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AreaViewHolder holder, int position) {
        AreaResponse.Area area = areaList.get(position);
        holder.textView.setText(area.getAreaName());
        holder.circleAvatar.setText(String.valueOf(area.getAssetCount()));
        // ✅ Condition: Hide circle avatar if area name contains "floor"
        if (area.getAreaName() != null && area.getAreaName().toLowerCase().contains("floor")) {
            holder.circleAvatar.setVisibility(View.GONE);
        } else {
            holder.circleAvatar.setVisibility(View.VISIBLE);
            holder.circleAvatar.setText(String.valueOf(area.getAssetCount()));
        }
        // Make item clickable
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAreaClick(area);
            }
        });
    }

    @Override
    public int getItemCount() {
        return areaList != null ? areaList.size() : 0;
    }

    public void updateList(List<AreaResponse.Area> newList) {
        areaList = newList;
        notifyDataSetChanged();
    }

    static class AreaViewHolder extends RecyclerView.ViewHolder {
        TextView textView;
        TextView circleAvatar;

        public AreaViewHolder(@NonNull View itemView) {
            super(itemView);
            textView = itemView.findViewById(R.id.textView);
            circleAvatar = itemView.findViewById(R.id.circleAvatar);
        }
    }
}