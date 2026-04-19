package com.UHF.scanlable.Pages.room;

// RoomListByFloorFragment.java

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.UHF.scanlable.Allvalues;
import com.UHF.scanlable.Pages.scan.FragmentRR;
import com.UHF.scanlable.R;
import com.UHF.scanlable.api.ApiService;
import com.UHF.scanlable.api.auth.RetrofitClient;
import com.UHF.scanlable.api.room.RoomListResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RoomListByFloorFragment extends Fragment {

    private static final String ARG_FLOOR_ID = "floor_id";
    private static final String ARG_FLOOR_NAME = "floor_name";

    private int floorId;
    private String floorName;
    private RecyclerView recyclerView;
    private RoomListAdapter adapter;
    private List<RoomListResponse> roomList = new ArrayList<>();
    private List<RoomListResponse> originalRoomList = new ArrayList<>(); // For search
    private EditText searchEditText;

    public static RoomListByFloorFragment newInstance(int floorId, String floorName) {
        RoomListByFloorFragment fragment = new RoomListByFloorFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_FLOOR_ID, floorId);
        args.putString(ARG_FLOOR_NAME, floorName);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            floorId = getArguments().getInt(ARG_FLOOR_ID);
            floorName = getArguments().getString(ARG_FLOOR_NAME);
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_room_list_by_floor, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        searchEditText = view.findViewById(R.id.searchEditText);
        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new RoomListAdapter(roomList, (roomNumber, assetCount) -> {
            // Navigate to FragmentRR with room info
            FragmentRR fragment = FragmentRR.newInstanceForRoom(roomNumber, assetCount);
            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, fragment) // 👈 Make sure this ID matches your activity's container
                    .addToBackStack(null)
                    .commit();
        });        recyclerView.setAdapter(adapter);

        // Optional: Set floor name in toolbar or title
        // getActivity().setTitle("Rooms in " + floorName);

        fetchRoomsForFloor();

        // Setup search
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterRooms(s.toString().toLowerCase().trim());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void fetchRoomsForFloor() {
        ApiService apiService = RetrofitClient.getRetrofitInstance(Allvalues.Token).create(ApiService.class);
        Call<List<RoomListResponse>> call = apiService.getRoomListInFloor(floorId);

        call.enqueue(new Callback<List<RoomListResponse>>() {
            @Override
            public void onResponse(@NonNull Call<List<RoomListResponse>> call,
                                   @NonNull Response<List<RoomListResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    originalRoomList = new ArrayList<>(response.body());
                    roomList.clear();
                    roomList.addAll(originalRoomList);
                    adapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(getContext(), "Failed to load rooms", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<RoomListResponse>> call, @NonNull Throwable t) {
                Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filterRooms(String query) {
        roomList.clear();
        if (query.isEmpty()) {
            roomList.addAll(originalRoomList);
        } else {
            for (RoomListResponse room : originalRoomList) {
                if (room.getRoomNumber().toLowerCase().contains(query) ||
                        room.getAreaName().toLowerCase().contains(query)) {
                    roomList.add(room);
                }
            }
        }
        adapter.notifyDataSetChanged();
    }
}