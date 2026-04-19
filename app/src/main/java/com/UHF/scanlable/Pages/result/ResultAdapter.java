package com.UHF.scanlable.Pages.result;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.UHF.scanlable.Pages.Tag;
import com.UHF.scanlable.R;
import java.util.ArrayList;
import java.util.List;

public class ResultAdapter extends RecyclerView.Adapter<ResultAdapter.ViewHolder> {

    private List<Tag> originalList;
    private List<Tag> filteredList;
    private String currentFilter = "all";
    private String currentSearch = "";

    public ResultAdapter() {
        this.originalList = new ArrayList<>();
        this.filteredList = new ArrayList<>();
    }
    public interface OnTagClickListener {
        void onTagClick(Tag tag);
    }
    private OnTagClickListener clickListener;

    // Add a setter
    public void setOnTagClickListener(OnTagClickListener listener) {
        this.clickListener = listener;
    }
    @SuppressLint("NotifyDataSetChanged")
    public void setData(List<Tag> tags) {
        this.originalList = tags != null ? new ArrayList<>(tags) : new ArrayList<>();
        applyFilters();
    }

    @SuppressLint("NotifyDataSetChanged")
    public void filterByStatus(String status) {
        currentFilter = status;
        applyFilters();
    }

    @SuppressLint("NotifyDataSetChanged")
    public void search(String query) {
        currentSearch = query.toLowerCase();
        applyFilters();
    }

    private void applyFilters() {
        filteredList.clear();

        for (Tag tag : originalList) {
            // Apply status filter
            boolean statusMatch = currentFilter.equals("all") ||
                    tag.getStatus().equalsIgnoreCase(currentFilter);

            // Apply search filter
            boolean searchMatch = currentSearch.isEmpty() ||
                    (tag.getAssetName() != null &&
                            tag.getAssetName().toLowerCase().contains(currentSearch));

            if (statusMatch && searchMatch) {
                filteredList.add(tag);
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_result, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Tag tag = filteredList.get(position);
        holder.bind(tag);

        // Add click listener if needed
        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onTagClick(tag);
            }        });
    }

    @Override
    public int getItemCount() {
        return filteredList.size();
    }

    public int getFilteredCount() {
        return filteredList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView assetName, tagId, status, roomNo;

        ViewHolder(View itemView) {
            super(itemView);
            assetName = itemView.findViewById(R.id.assetName);
            tagId = itemView.findViewById(R.id.tagId);
            status = itemView.findViewById(R.id.status);
            roomNo = itemView.findViewById(R.id.roomNo);
        }

        void bind(Tag tag) {
            assetName.setText(tag.getAssetName() != null ? tag.getAssetName() : "Unknown Asset");
            tagId.setText(tag.getTagId() != null ? tag.getTagId() : "N/A");
            status.setText(tag.getStatus() != null ? tag.getStatus().toUpperCase() : "UNKNOWN");
            roomNo.setText(tag.getTheRoomNo() != null ? "Room: " + tag.getTheRoomNo() : "Room: N/A");

            // Set status background color
            int backgroundColor = R.color.light_gray;
            int textColor = R.color.black;

            switch (tag.getStatus().toLowerCase()) {
                case "found":
                    backgroundColor = R.color.light_green;
                    textColor = R.color.green;
                    break;
                case "not found":
                    backgroundColor = R.color.light_red;
                    textColor = R.color.status_error;
                    break;
                case "invalid":
                    backgroundColor = R.color.light_yellow;
                    textColor = R.color.yellow;
                    break;
            }

            status.setBackgroundColor(ContextCompat.getColor(itemView.getContext(), backgroundColor));
            status.setTextColor(ContextCompat.getColor(itemView.getContext(), textColor));
        }
    }
}