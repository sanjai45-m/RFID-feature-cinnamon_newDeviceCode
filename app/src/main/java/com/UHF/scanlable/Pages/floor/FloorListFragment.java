// FloorListFragment.java
package com.UHF.scanlable.Pages.floor;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.UHF.scanlable.Allvalues;
import com.UHF.scanlable.Pages.room.RoomListByFloorFragment;
import com.UHF.scanlable.R;
import com.UHF.scanlable.api.ApiService;
import com.UHF.scanlable.api.floor.FloorResponse;
import com.UHF.scanlable.api.auth.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class FloorListFragment extends Fragment {

    private RecyclerView recyclerView;
    private FloorAdapter adapter;
    private List<FloorResponse.Area> floorList = new ArrayList<>();

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_area, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        // Pass the click listener to the adapter
        adapter = new FloorAdapter(floorList, this::onFloorClicked);
        recyclerView.setAdapter(adapter);

        fetchFloors();
    }

    private void onFloorClicked(FloorResponse.Area floor) {
        RoomListByFloorFragment fragment = RoomListByFloorFragment.newInstance(
                floor.getFloorId(),
                floor.getAreaName()
        );
        getParentFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit();
    }

    private void fetchFloors() {
        ApiService apiService = RetrofitClient.getRetrofitInstance(Allvalues.Token).create(ApiService.class);
        Call<FloorResponse> call = apiService.getFloors();

        call.enqueue(new Callback<FloorResponse>() {
            @Override
            public void onResponse(@NonNull Call<FloorResponse> call, @NonNull Response<FloorResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<FloorResponse.Area> floors = response.body().getResponses();
                    if (floors != null) {
                        adapter.updateList(floors);
                    }
                } else {
                    Toast.makeText(getContext(), "Failed to load floors", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<FloorResponse> call, @NonNull Throwable t) {
                Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Updated FloorAdapter with click support
    public static class FloorAdapter extends RecyclerView.Adapter<FloorAdapter.FloorViewHolder> {
        private List<FloorResponse.Area> floorList;
        private OnFloorClickListener clickListener;

        public FloorAdapter(List<FloorResponse.Area> floorList, OnFloorClickListener clickListener) {
            this.floorList = floorList;
            this.clickListener = clickListener;
        }

        @NonNull
        @Override
        public FloorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.floorvalues, parent, false);
            return new FloorViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull FloorViewHolder holder, int position) {
            FloorResponse.Area floor = floorList.get(position);
            holder.textView.setText(floor.getAreaName());
            holder.circleAvatar.setVisibility(View.GONE);

            // Set click listener on the entire item view
            holder.itemView.setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onFloorClick(floor);
                }
            });
        }

        @Override
        public int getItemCount() {
            return floorList != null ? floorList.size() : 0;
        }

        public void updateList(List<FloorResponse.Area> newList) {
            this.floorList = newList;
            notifyDataSetChanged();
        }

        public interface OnFloorClickListener {
            void onFloorClick(FloorResponse.Area floor);
        }

        static class FloorViewHolder extends RecyclerView.ViewHolder {
            TextView textView;
            TextView circleAvatar;

            public FloorViewHolder(@NonNull View itemView) {
                super(itemView);
                textView = itemView.findViewById(R.id.textView);
                circleAvatar = itemView.findViewById(R.id.circleAvatar);
            }
        }
    }
}