package com.UHF.scanlable.Pages.area;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.UHF.scanlable.Allvalues;
import com.UHF.scanlable.Pages.floor.FloorListFragment;
import com.UHF.scanlable.Pages.scan.FragmentRR;
import com.UHF.scanlable.R;
import com.UHF.scanlable.api.ApiService;
import com.UHF.scanlable.api.area.AreaResponse;
import com.UHF.scanlable.api.auth.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AreaFragment extends Fragment {
    private ApiService apiService;

    private RecyclerView recyclerView;
    private AreaAdapter adapter;
    private List<AreaResponse.Area> areaList = new ArrayList<>();

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the FRAGMENT layout (with RecyclerView), not the item layout!
        return inflater.inflate(R.layout.fragment_area, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new AreaAdapter(areaList, this::onAreaClicked); // Pass click handler
        recyclerView.setAdapter(adapter);

        fetchAreas();
    }

    private void onAreaClicked(AreaResponse.Area area) {
        String areaName = area.getAreaName();
        if (areaName != null) {
            if (areaName.toLowerCase().contains("floor")) {
                // Navigate to FloorListFragment
                FloorListFragment fragment = new FloorListFragment();
                getParentFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, fragment)
                        .addToBackStack(null)
                        .commit();
            } else {
                // Navigate to FragmentRR with asset count
                int assetCount = area.getAssetCount();
                FragmentRR fragment = FragmentRR.newInstance(assetCount, areaName);

                getParentFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, fragment)
                        .addToBackStack(null)
                        .commit();
            }
        }
    }


    private void fetchAreas() {

        apiService = RetrofitClient.getRetrofitInstance(Allvalues.Token).create(ApiService.class);
        Call<AreaResponse> call = apiService.getAreas();

        call.enqueue(new Callback<AreaResponse>() {
            @Override
            public void onResponse(@NonNull Call<AreaResponse> call, @NonNull Response<AreaResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<AreaResponse.Area> areas = response.body().getResponses();
                    if (areas != null) {
                        adapter.updateList(areas);
                    }
                } else {
                    Toast.makeText(getContext(), "Failed to load areas", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<AreaResponse> call, @NonNull Throwable t) {
                Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}