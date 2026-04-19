package com.UHF.scanlable.Pages.result;
import androidx.core.content.ContextCompat;
import android.content.Intent;
import android.os.Bundle;
import android.widget.SearchView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.UHF.scanlable.Pages.Tag;
import com.UHF.scanlable.R;
import java.util.List;
import android.util.Log;
import android.widget.ImageView;
import android.widget.Toast;

import com.UHF.scanlable.Allvalues;
import com.UHF.scanlable.LoggerDevice;
import com.UHF.scanlable.api.ApiService;
import com.UHF.scanlable.api.auth.RetrofitClient;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
public class ActivityResultRFID extends AppCompatActivity {

    private TextView totalText, foundText, notFoundText, invalidText;
    private CardView totalCard, foundCard, notFoundCard, invalidCard;
    private RecyclerView recyclerView;
    private ResultAdapter adapter;
    private SearchView searchView;
    private Integer uniqueReportId=0;// Flag to prevent multiple API calls
    private boolean isReportSent = false;
    private ImageView sendReportImageView;
    private ApiService apiService;
    private int totalCount = 0;
    private int foundCount = 0;
    private int notFoundCount = 0;
    private int invalidCount = 0;
    private List<Tag> allTags;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resultrfid);

        initializeViews();
        setupToolbar();
        setupRecyclerView();
        adapter.setOnTagClickListener(new ResultAdapter.OnTagClickListener() {
            @Override
            public void onTagClick(Tag tag) {
                String status = tag.getStatus();
                if ("not found".equalsIgnoreCase(status)) {
                    showNotFoundDialog(tag);
                } else if ("found".equalsIgnoreCase(status)) {
                    showFoundDialog(tag);
                } else if ("invalid".equalsIgnoreCase(status)) {
                    showInvalidDialog(tag);
                }
                // For "found", do nothing (no dialog)
            }
        });
        setupClickListeners();
        loadDataFromIntent();
        sendReportImageView.setOnClickListener(v -> {
            if (isReportSent) {
                Toast.makeText(this, "Report already sent", Toast.LENGTH_SHORT).show();
            } else if (uniqueReportId != null && uniqueReportId > 0) {
                sendReport(uniqueReportId);
            } else {
                Toast.makeText(this, "No valid report ID available", Toast.LENGTH_SHORT).show();
            }
        });
        setupSearchView();
    }

    private void initializeViews() {
        totalText = findViewById(R.id.count);
        foundText = findViewById(R.id.found);
        notFoundText = findViewById(R.id.notfound);
        invalidText = findViewById(R.id.invalid);

        totalCard = findViewById(R.id.total_card);
        foundCard = findViewById(R.id.found_card);
        notFoundCard = findViewById(R.id.notfound_card);
        invalidCard = findViewById(R.id.invalid_card);

        recyclerView = findViewById(R.id.resultview);
        searchView = findViewById(R.id.searchView);
        sendReportImageView = findViewById(R.id.sendReport);

    }
    private void showNotFoundDialog(Tag tag) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Asset Not Found")
                .setMessage(
                        "Name: " + (tag.getAssetName() != null ? tag.getAssetName() : "N/A") + "\n" +
                                "Tag ID: " + (tag.getTagId() != null ? tag.getTagId() : "N/A") + "\n" +
                                "Status: " + (tag.getStatus() != null ? tag.getStatus().toUpperCase() : "UNKNOWN")
                )
                .setPositiveButton("OK", null)
                .show();
    }
    private void showFoundDialog(Tag tag) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Asset Found")
                .setMessage(
                        "Name: " + (tag.getAssetName() != null ? tag.getAssetName() : "N/A") + "\n" +
                                "Tag ID: " + (tag.getTagId() != null ? tag.getTagId() : "N/A") + "\n" +
                                "Status: " + (tag.getStatus() != null ? tag.getStatus().toUpperCase() : "UNKNOWN")
                )
                .setPositiveButton("OK", null)
                .show();
    }


    private void showInvalidDialog(Tag tag) {
        String scannedArea = tag.getScannedArea() != null ? tag.getScannedArea() : "N/A";
        String expectedArea = tag.getExpectedArea() != null ? tag.getExpectedArea() : "N/A";

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Invalid Location")
                .setMessage(
                        "Name: " + (tag.getAssetName() != null ? tag.getAssetName() : "N/A") + "\n" +
                                "Scanned Area: " + scannedArea + "\n" +
                                "Expected Area: " + expectedArea
                )
                .setPositiveButton("OK", null)
                .show();
    }
    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar2);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        adapter = new ResultAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void setupClickListeners() {
        totalCard.setOnClickListener(v -> filterByStatus("all"));
        foundCard.setOnClickListener(v -> filterByStatus("found"));
        notFoundCard.setOnClickListener(v -> filterByStatus("not found"));
        invalidCard.setOnClickListener(v -> filterByStatus("invalid"));
    }

    private void loadDataFromIntent() {
        Intent intent = getIntent();

        if (getIntent() != null) {
            allTags = getIntent().getParcelableArrayListExtra("tags");
            totalCount = getIntent().getIntExtra("total", 0);
            foundCount = getIntent().getIntExtra("found", 0);
            notFoundCount = getIntent().getIntExtra("notFound", 0);
            invalidCount = getIntent().getIntExtra("invalid", 0);

            uniqueReportId = intent.getIntExtra("uniqueReportId", 0);


            updateStatistics();
            adapter.setData(allTags);
        }
    }
    private void updateStatistics() {
        totalText.setText(String.valueOf(totalCount));
        foundText.setText(String.valueOf(foundCount));
        notFoundText.setText(String.valueOf(notFoundCount));
        invalidText.setText(String.valueOf(invalidCount));
    }

    private void setupSearchView() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.search(newText);
                updateItemCount();
                return true;
            }
        });
    }

    private void filterByStatus(String status) {
        adapter.filterByStatus(status);
        updateItemCount();
        updateCardSelection(status);
    }
    private void sendReport(int id) {
        Log.d("API_CALL", "sendReport: Starting API call to send report for ID: " + id);
        LoggerDevice.writeLog(this, "Starting API call to send report for ID: " + id);

        // Show loading (optional)
        Toast.makeText(this, "Sending report...", Toast.LENGTH_SHORT).show();

        apiService = RetrofitClient.getRetrofitInstance(Allvalues.Token).create(ApiService.class);
        Call<ResponseBody> call = apiService.sendReport(id);

        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Log.d("API_CALL", "Report sent successfully. Code: " + response.code());
                    LoggerDevice.writeLog(getApplicationContext(), "Report sent successfully.");
                    Toast.makeText(getApplicationContext(), "Report Sent!", Toast.LENGTH_SHORT).show();
                    isReportSent = true;

                    // Optional: Change icon color or disable button
                    sendReportImageView.setColorFilter(ContextCompat.getColor(ActivityResultRFID.this, R.color.status_ok));                } else {
                    Log.e("API_CALL", "Failed to send report. Code: " + response.code());
                    try {
                        Log.e("API_CALL", "Error: " + response.errorBody().string());
                    } catch (Exception e) {
                        Log.e("API_CALL", "Error reading error body", e);
                    }
                    Toast.makeText(getApplicationContext(), "Failed to send report", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Log.e("API_CALL", "Network error", t);
                Toast.makeText(getApplicationContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void updateItemCount() {
        // You can show the filtered count in toolbar or somewhere else if needed
        int filteredCount = adapter.getFilteredCount();
        if (getSupportActionBar() != null) {
            getSupportActionBar().setSubtitle("Showing: " + filteredCount + " items");
        }
    }

    private void updateCardSelection(String selectedStatus) {
        // Reset all cards
        resetCardAppearance();

        // Highlight selected card
        switch (selectedStatus) {
            case "all":
                highlightCard(totalCard, R.color.light_blue);
                break;
            case "found":
                highlightCard(foundCard, R.color.light_green);
                break;
            case "not found":
                highlightCard(notFoundCard, R.color.light_red);
                break;
            case "invalid":
                highlightCard(invalidCard, R.color.light_yellow);
                break;
        }
    }

    private void resetCardAppearance() {
        totalCard.setCardBackgroundColor(ContextCompat.getColor(this, R.color.white));
        foundCard.setCardBackgroundColor(ContextCompat.getColor(this, R.color.white));
        notFoundCard.setCardBackgroundColor(ContextCompat.getColor(this, R.color.white));
        invalidCard.setCardBackgroundColor(ContextCompat.getColor(this, R.color.white));
    }

    private void highlightCard(CardView card, int colorRes) {
        card.setCardBackgroundColor(ContextCompat.getColor(this, colorRes));
    }
}