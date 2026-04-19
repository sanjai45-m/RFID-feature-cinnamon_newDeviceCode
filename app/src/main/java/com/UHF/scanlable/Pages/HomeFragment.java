package com.UHF.scanlable.Pages;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.graphics.drawable.BitmapDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import android.graphics.Shader;
import android.graphics.LinearGradient;
import android.os.Build;
import android.graphics.Shader;
import android.graphics.LinearGradient;
import androidx.fragment.app.Fragment;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import com.UHF.scanlable.Allvalues;
import com.UHF.scanlable.api.auth.AssetMobileRetrofitClient;
import com.UHF.scanlable.api.dashboard.AssetCountByAreaResponse;
import com.UHF.scanlable.api.dashboard.AssetCountResponse;
import com.UHF.scanlable.api.dashboard.RFIDScanResponse;
import com.UHF.scanlable.utils.MultilineXAxisRenderer;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.UHF.scanlable.R;
import com.UHF.scanlable.api.ApiService;
import com.UHF.scanlable.api.auth.RetrofitClient;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {

    private BarChart barChart;
    private LineChart lineChart;
    private TextView assignedCountText, totalAssetCountText;
    private ApiService apiService;
    private ApiService assetMobileApiService;


    public HomeFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // Initialize views
        initializeViews(view);


        // Initialize API service
        if (Allvalues.Token != null && !Allvalues.Token.isEmpty()) {
            apiService = RetrofitClient.getRetrofitInstance(Allvalues.Token).create(ApiService.class);
            assetMobileApiService = AssetMobileRetrofitClient.getRetrofitInstance(Allvalues.Token).create(ApiService.class);
            fetchAssetStatusCount();
            fetchTotalAssets();
            fetchAssetCountByArea(); // Fetch data for line chart
            fetchRFIDScanData();
        } else {
            Toast.makeText(getContext(), "Authentication required", Toast.LENGTH_SHORT).show();
        }

//        setupBarChart();
        setupLineChart();

        return view;
    }
    private void fetchRFIDScanData() {
        if (assetMobileApiService == null) {
            Toast.makeText(getContext(), "Asset Mobile API service not initialized", Toast.LENGTH_SHORT).show();
            return;
        }

        Call<List<RFIDScanResponse>> call = assetMobileApiService.getLatestRFIDScan();
        call.enqueue(new Callback<List<RFIDScanResponse>>() {
            @Override
            public void onResponse(Call<List<RFIDScanResponse>> call, Response<List<RFIDScanResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<RFIDScanResponse> scanData = response.body();
                    // Update bar chart with real data
                    setupBarChartWithRealData(scanData);
                    Log.d("HomeFragment", "RFID Scan data loaded: " + scanData.size() + " records");
                } else {
                    String errorMessage = "Failed to fetch RFID scan data";
                    if (response.errorBody() != null) {
                        try {
                            errorMessage += ": " + response.errorBody().string();
                        } catch (IOException e) {
                            errorMessage += ": " + e.getMessage();
                        }
                    }
                    Log.e("HomeFragment", "RFID Scan API error: " + response.code() + " " + response.message());
                    Toast.makeText(getContext(), errorMessage, Toast.LENGTH_SHORT).show();
                    // Fallback to static data if API fails
//                    setupBarChartWithStaticData();
                }
            }

            @Override
            public void onFailure(Call<List<RFIDScanResponse>> call, Throwable t) {
                Log.e("HomeFragment", "RFID Scan Network error: " + t.getMessage(), t);
                Toast.makeText(getContext(), "Network error fetching scan data: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                // Fallback to static data
//                setupBarChartWithStaticData();
            }
        });
    }


//    private void setupBarChartWithStaticData() {
//        String[] days = {"01", "02", "03", "04", "05", "06", "07", "08", "09"};
//
//        // Data for Found, Not Found, Invalid. Total is the sum.
//        float[][] rawData = {
//                {70, 40, 40}, // Found, Not Found, Invalid
//                {80, 50, 60},
//                {60, 50, 50},
//                {60, 40, 30},
//                {70, 60, 40},
//                {50, 50, 40},
//                {60, 70, 30},
//                {40, 50, 50},
//                {50, 60, 30}
//        };
//
//        List<BarEntry> entries = new ArrayList<>();
//        for (int i = 0; i < rawData.length; i++) {
//            entries.add(new BarEntry(i, new float[]{
//                    rawData[i][1], // Found
//                    rawData[i][2], // Not Found
//                    rawData[i][0]  // Invalid  <- This was likely a typo in original static data, should be rawData[i][0] for 'Found'
//            }));
//        }
//
//        setupBarChartCommon(entries, days);
//    }

    private void setupBarChartCommon(List<BarEntry> entries, List<BarEntry> totalEntries, String[] labels) {
        BarDataSet dataSet = new BarDataSet(entries, "");
        dataSet.setStackLabels(new String[]{"Found", "Not Found", "Invalid"});
        dataSet.setColors(new int[]{
                Color.parseColor("#C8BDFE"),
                Color.parseColor("#FFBC99"),
                Color.parseColor("#FCD98E")
        });

        dataSet.setValueTextColor(Color.BLACK);
        dataSet.setValueTextSize(9f);
        dataSet.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return String.valueOf((int) value);
            }
        });

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.5f); // Reduced bar width to create more space
        barData.setDrawValues(true);

        barChart.setData(barData);

        XAxis xAxis = barChart.getXAxis();

        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setSpaceMin(0.5f); // Add space before the first bar
        xAxis.setSpaceMax(0.5f); // Add space after the last bar
        xAxis.setLabelRotationAngle(0f);
        barChart.getDescription().setText("");
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setLabelCount(labels.length, false); // Ensure all labels are attempted to be drawn

        // Calculate max value for Y axis
        float maxValue = 0;
        for (BarEntry entry : entries) {
            float[] values = entry.getYVals();
            if (values != null) {
                float sum = 0;
                for (float val : values) {
                    sum += val;
                }
                if (sum > maxValue) {
                    maxValue = sum;
                }
            }
        }

        YAxis leftAxis = barChart.getAxisLeft();
        leftAxis.setAxisMinimum(0f);
        leftAxis.setAxisMaximum(Math.max(maxValue * 1.1f, 50f));
        leftAxis.setDrawGridLines(true);
        leftAxis.setGridColor(Color.LTGRAY);
        leftAxis.setXOffset(15f); // Add left padding to Y-axis labels

        barChart.getAxisRight().setEnabled(false);

        // Configure legend to be centered
        com.github.mikephil.charting.components.Legend legend = barChart.getLegend();
        legend.setEnabled(true);
        legend.setHorizontalAlignment(com.github.mikephil.charting.components.Legend.LegendHorizontalAlignment.CENTER);
        legend.setVerticalAlignment(com.github.mikephil.charting.components.Legend.LegendVerticalAlignment.BOTTOM);
        legend.setOrientation(com.github.mikephil.charting.components.Legend.LegendOrientation.HORIZONTAL);
        legend.setDrawInside(false);
        legend.setXEntrySpace(20f); // Space between legend entries
        legend.setYEntrySpace(5f);
        legend.setYOffset(10f); // Distance from chart
        legend.setWordWrapEnabled(true);
        legend.setFormSize(12f); // Size of the color box
        legend.setTextSize(12f); // Size of the text

        barChart.animateY(1000);
    }

    private void setupBarChartWithRealData(List<RFIDScanResponse> scanData) {
        if (scanData == null || scanData.isEmpty()) {
            barChart.setNoDataText("No data available to display.");
            return;
        }

        // Use ALL data for the chart
        List<RFIDScanResponse> displayData = scanData;

        List<BarEntry> entries = new ArrayList<>();
        List<BarEntry> totalEntries = new ArrayList<>();
        List<String> labels = new ArrayList<>();

        for (int i = 0; i < displayData.size(); i++) {
            RFIDScanResponse scan = displayData.get(i);
            int found = scan.getFoundCount();
            int notFound = scan.getNotFoundCount();
            int invalid = scan.getInvalidCount();
            int total = found + notFound + invalid;

            entries.add(new BarEntry(i, new float[]{found, notFound, invalid}));
            totalEntries.add(new BarEntry(i, total));
            labels.add(formatDateForDisplay(scan.getReportDate()));
        }

        // Convert once and keep a reference
        String[] labelArray = labels.toArray(new String[0]);

        // Build dataset, set data...
        setupBarChartCommon(entries, totalEntries, labelArray);

        // Configure chart for scrolling
        setupBarChartScrolling(displayData.size());

        // If using custom renderer + explicit formatter:
        XAxis xAxis = barChart.getXAxis();
        // Ensure all labels are passed and rendered
        xAxis.setLabelCount(labelArray.length, false);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labelArray));

        barChart.setXAxisRenderer(new MultilineXAxisRenderer(
                barChart.getViewPortHandler(),
                xAxis,
                barChart.getTransformer(YAxis.AxisDependency.LEFT)
        ));
        // Adjust bottom offset to make space for multi-line labels
        barChart.setExtraOffsets(0f, 0f, 0f, 24f * getResources().getDisplayMetrics().density);
        barChart.invalidate();
    }

    private void setupBarChartScrolling(int dataSize) {
        // Enable scrolling and zooming
        barChart.setDragEnabled(true);
        barChart.setScaleEnabled(true);
        barChart.setPinchZoom(false); // Disable pinch zoom for better control
        barChart.setDoubleTapToZoomEnabled(true);

        // Set visible range - show 9 bars at a time
        barChart.setVisibleXRangeMaximum(6); // Show a maximum of 9 bars
        barChart.setVisibleXRangeMinimum(1); // Show at least 1 bar

        // Configure X-axis for better scrolling experience
        XAxis xAxis = barChart.getXAxis();
        xAxis.setGranularity(1f);
        xAxis.setCenterAxisLabels(false); // Align labels to the left of the bar
        xAxis.setLabelCount(dataSize, false); // Ensure all labels are considered for drawing initially
        // Configure Y-axis
        YAxis leftAxis = barChart.getAxisLeft();
        leftAxis.setGranularity(1f);

        // Disable right Y-axis
        barChart.getAxisRight().setEnabled(false);

        // Move to the start (first 9 records)
        barChart.moveViewToX(0);

        // Optional: Add some padding for better appearance
        barChart.setExtraBottomOffset(10f);
    }


    private String formatDateForDisplay(String reportDate) {
        try {
            if (reportDate != null && !reportDate.isEmpty()) {
                java.text.SimpleDateFormat input =
                        new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS", java.util.Locale.getDefault());
                java.util.Date date = input.parse(reportDate);

                java.text.SimpleDateFormat dateFormat =
                        new java.text.SimpleDateFormat("MMM dd", java.util.Locale.getDefault());
                java.text.SimpleDateFormat timeFormat =
                        new java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault());

                if (date != null) {
                    return dateFormat.format(date) + "\n" + timeFormat.format(date);
                }
            }
            return "N/A";
        } catch (Exception e) {
            Log.e("HomeFragment", "Error formatting date: " + reportDate, e);
            return "Date Err";
        }
    }






    private void initializeViews(View view) {
        barChart = view.findViewById(R.id.barChart);
        lineChart = view.findViewById(R.id.lineChart);


        assignedCountText = view.findViewById(R.id.assigned_count_text);
        totalAssetCountText = view.findViewById(R.id.total_asset_count_text);
    }
    private void fetchTotalAssets() {

        if (assetMobileApiService == null) {
            Toast.makeText(getContext(), "Asset Mobile API service not initialized", Toast.LENGTH_SHORT).show();
            return;
        }

        Call<Integer> call = assetMobileApiService.getTotalAssets();
        call.enqueue(new Callback<Integer>() {
            @Override
            public void onResponse(Call<Integer> call, Response<Integer> response) {
                if (response.isSuccessful() && response.body() != null) {
                    int totalAssets = response.body();
                    // Update the total asset count in UI
                    updateTotalAssetCount(totalAssets);
                    Log.d("HomeFragment", "Total assets from AssetMobile: " + totalAssets);
                } else {
                    String errorMessage = "Failed to fetch total assets";
                    if (response.errorBody() != null) {
                        try {
                            errorMessage += ": " + response.errorBody().string();
                        } catch (IOException e) {
                            errorMessage += ": " + e.getMessage();
                        }
                    }
                    Log.e("HomeFragment", "AssetMobile API error: " + response.code() + " " + response.message());
                    Toast.makeText(getContext(), errorMessage, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Integer> call, Throwable t) {
                Log.e("HomeFragment", "AssetMobile Network error: " + t.getMessage(), t);
                Toast.makeText(getContext(), "Network error fetching total assets: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateTotalAssetCount(int totalAssets) {
        if (getActivity() != null) {
            getActivity().runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if (totalAssetCountText != null) {
                        totalAssetCountText.setText(String.valueOf(totalAssets));
                    }
                    // Show toast for verification
//                    Toast.makeText(getContext(), "Total Assets: " + totalAssets, Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
    private void fetchAssetStatusCount() {
        if (apiService == null) {
            Toast.makeText(getContext(), "API service not initialized", Toast.LENGTH_SHORT).show();
            return;
        }

        Call<AssetCountResponse> call = apiService.getAssetStatusCount();
        call.enqueue(new Callback<AssetCountResponse>() {
            @Override
            public void onResponse(Call<AssetCountResponse> call, Response<AssetCountResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AssetCountResponse assetCountResponse = response.body();
                    updateAssetCounts(assetCountResponse);
                } else {
                    String errorMessage = "Failed to fetch asset count";
                    if (response.errorBody() != null) {
                        errorMessage += ": " + response.errorBody().toString();
                    }
                    Log.e("HomeFragment", "API error: " + response.code() + " " + response.message() + (response.errorBody() != null ? " - " + response.errorBody().toString() : ""));
                    Toast.makeText(getContext(), errorMessage, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AssetCountResponse> call, Throwable t) {
                Log.e("HomeFragment", "Network error: " + t.getMessage(), t);
                Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateAssetCounts(AssetCountResponse response) {
        if (response.getAssetCount() != null) {
            int totalAssets = 0;
            int assignedCount = 0;

            for (AssetCountResponse.AssetCount assetCount : response.getAssetCount()) {
                totalAssets += assetCount.getCount();

                // Check for "Assigned" status
                if ("Assigned".equals(assetCount.getStatusName())) {
                    assignedCount = assetCount.getCount();
                }
            }

            // Update the UI - you'll need to add IDs to your TextViews in XML
            updateCountTextViews(totalAssets, assignedCount);
        }
    }

    private void updateCountTextViews(int totalAssets, int assignedCount) {
        // Update your TextViews here


        if (assignedCountText != null) {
            assignedCountText.setText(String.valueOf(assignedCount));
        }

//        Toast.makeText(getContext(),
//                "Total Assets: " + totalAssets + ", Assigned: " + assignedCount,
//                Toast.LENGTH_LONG).show();
    }
    private void setupBarChart() {
        // Your existing bar chart setup code
        String[] days = {"01", "02", "03", "04", "05", "06", "07", "08", "09"};
        XAxis xAxis = barChart.getXAxis(); // Initialize xAxis here

        int[][] rawData = {
                {50, 70, 40, 40},
                {60, 80, 50, 60},
                {40, 60, 50, 50},
                {70, 60, 40, 30},
                {50, 70, 60, 40},
                {60, 50, 50, 40},
                {50, 60, 70, 30},
                {70, 40, 50, 50},
                {60, 50, 60, 30}
        };

        List<BarEntry> entries = new ArrayList<>();
        for (int i = 0; i < rawData.length; i++) {
            entries.add(new BarEntry(i, new float[]{
                    rawData[i][0], rawData[i][1], rawData[i][2], rawData[i][3]
            }));
        }

        BarDataSet dataSet = new BarDataSet(entries, "");
        dataSet.setDrawValues(false); // hide segment numbers

// add an "overlay" dataset with the totals as single values at same x
        List<BarEntry> totalEntries = new ArrayList<>();
        for (BarEntry e : entries) {
            float sum = 0f;
            for (float v : e.getYVals()) sum += v;
            totalEntries.add(new BarEntry(e.getX(), sum));
        }
        BarDataSet totalSet = new BarDataSet(totalEntries, "Total");
        totalSet.setColor(Color.TRANSPARENT);          // invisible bar
        totalSet.setHighLightColor(Color.TRANSPARENT);
        totalSet.setDrawIcons(false);
        totalSet.setDrawValues(true);                  // show total number
        totalSet.setValueTextColor(Color.DKGRAY);
        totalSet.setValueTextSize(11f);
        totalSet.setValueFormatter(new ValueFormatter() {
            @Override public String getFormattedValue(float v) {
                return String.valueOf((int) v);
            }
        });

// combine into BarData, but mark first set as stacked
        xAxis.setCenterAxisLabels(true); // Center labels between bars
        dataSet.setStackLabels(new String[]{"Found","Not Found","Invalid"});
        BarData barData = new BarData(dataSet, totalSet); // note two datasets
        barData.setBarWidth(0.7f);
        barChart.setData(barData);
        barChart.groupBars(0f, 0f, 0f); // no grouping gap
        barChart.getDescription().setEnabled(false);
        barChart.invalidate();
    }

    private void setupLineChartWithRealData(List<AssetCountByAreaResponse> areaList) {
        if (areaList == null || areaList.isEmpty()) {
            lineChart.setNoDataText("No area data available.");
            lineChart.invalidate();
            return;
        }

        List<Entry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();

        float maxValue = 0f;

        for (int i = 0; i < areaList.size(); i++) {
            AssetCountByAreaResponse area = areaList.get(i);
            float count = area.getAssetCount();
            entries.add(new Entry(i, count));
            labels.add(area.getAreaName());

            if (count > maxValue) {
                maxValue = count;
            }
        }

        float yAxisMax = roundUpToNice(maxValue, 5);
        int lineColor = Color.parseColor("#00C875"); // Teal-green

        LineDataSet dataSet = new LineDataSet(entries, "Asset Count");
        dataSet.setColor(lineColor);
        dataSet.setCircleColor(lineColor);
        dataSet.setLineWidth(2f);
        dataSet.setCircleRadius(5f);
        dataSet.setDrawCircles(true);
        dataSet.setDrawValues(true); // Keep values visible if desired
        dataSet.setValueTextSize(10f);
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);

        // ✅ Enable filled area
        dataSet.setDrawFilled(true);

        // ✅ Create gradient drawable for fill
        Drawable gradientDrawable = createGradientDrawable(lineColor, Color.TRANSPARENT);
        dataSet.setFillDrawable(gradientDrawable);

        LineData lineData = new LineData(dataSet);
        lineChart.setData(lineData);

        // X-Axis
        XAxis xAxis = lineChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setLabelCount(labels.size(), true);
        xAxis.setDrawGridLines(false);
        xAxis.setSpaceMin(0.5f); // Padding at the beginning of the X-axis
        xAxis.setSpaceMax(0.5f); // Padding at the end of the X-axis
        // Add padding to the top and bottom of the X-axis labels to avoid overlap
        xAxis.setYOffset(10f); // Adjust this value as needed for bottom padding
        xAxis.setTextSize(12f); // Increase X-axis label text size

        // Y-Axis
        YAxis leftAxis = lineChart.getAxisLeft();
        leftAxis.setAxisMinimum(0f);
        leftAxis.setAxisMaximum(yAxisMax);
        leftAxis.setGranularity(1f);
        leftAxis.setDrawGridLines(true);
        leftAxis.setGridColor(Color.LTGRAY);
        leftAxis.setTextSize(12f); // Increase Y-axis label text size
        leftAxis.setLabelCount(5, true);

        lineChart.getAxisRight().setEnabled(false);
        lineChart.getDescription().setEnabled(false);
        lineChart.getLegend().setEnabled(false);
        lineChart.setDrawGridBackground(false);
        lineChart.setDrawBorders(false);
        lineChart.setPinchZoom(false);
        lineChart.setDoubleTapToZoomEnabled(false);

        // Add extra offset to the bottom of the chart to provide space for X-axis labels
        lineChart.setExtraBottomOffset(20f); // Adjust this value as needed

        lineChart.animateY(1000);
        lineChart.invalidate();
    }


    private void setupLineChartWithStaticData() {
        String[] areas = {"Floor", "Gym", "Kitchen", "Bar", "Party Hall", "Store Room"};
        float[] assetCounts = {1600, 1700, 1500, 1650, 1700, 1600};

        List<Entry> assetEntries = new ArrayList<>();
        for (int i = 0; i < areas.length; i++) {
            assetEntries.add(new Entry(i, assetCounts[i]));
        }

        LineDataSet assetSet = new LineDataSet(assetEntries, "Asset Count");
        assetSet.setColor(Color.parseColor("#4A90E2"));
        assetSet.setCircleColor(Color.parseColor("#4A90E2"));
        assetSet.setLineWidth(2f);
        assetSet.setCircleRadius(4f);
        assetSet.setDrawCircles(true);
        assetSet.setDrawValues(false);
        assetSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);

        LineData lineData = new LineData(assetSet);
        lineChart.setData(lineData);
        lineChart.getDescription().setEnabled(false);
        lineChart.setPinchZoom(false);
        lineChart.setDoubleTapToZoomEnabled(false);
        lineChart.setDrawGridBackground(false);
        lineChart.setDrawBorders(false);

        XAxis xAxis = lineChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(areas));
        xAxis.setLabelCount(areas.length, true);
        xAxis.setDrawGridLines(false);
        // Add padding to the X-axis
        xAxis.setSpaceMin(0.5f); // Padding at the beginning
        xAxis.setSpaceMax(0.5f); // Padding at the end


        YAxis leftAxis = lineChart.getAxisLeft();
        leftAxis.setAxisMinimum(0f);
        leftAxis.setAxisMaximum(2000f);
        leftAxis.setDrawGridLines(true);
        leftAxis.setGridColor(Color.LTGRAY);

        lineChart.getAxisRight().setEnabled(false);
        lineChart.getLegend().setEnabled(true);
        lineChart.getLegend().setWordWrapEnabled(true);
        lineChart.animateY(1000);
        lineChart.invalidate();
    }
    private void fetchAssetCountByArea() {
        if (assetMobileApiService == null) {
            Toast.makeText(getContext(), "Asset Mobile API not initialized", Toast.LENGTH_SHORT).show();
            return;
        }

        Call<List<AssetCountByAreaResponse>> call = assetMobileApiService.getAssetCountByArea();
        call.enqueue(new Callback<List<AssetCountByAreaResponse>>() {
            @Override
            public void onResponse(Call<List<AssetCountByAreaResponse>> call, Response<List<AssetCountByAreaResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<AssetCountByAreaResponse> areaData = response.body();
                    setupLineChartWithRealData(areaData);
                    Log.d("HomeFragment", "Fetched " + areaData.size() + " areas");
                } else {
                    Log.e("HomeFragment", "Failed to load area data: " + response.code());
                    Toast.makeText(getContext(), "Failed to load area data", Toast.LENGTH_SHORT).show();
                    setupLineChartWithStaticData(); // fallback
                }
            }

            @Override
            public void onFailure(Call<List<AssetCountByAreaResponse>> call, Throwable t) {
                Log.e("HomeFragment", "Network error loading area data", t);
                Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                setupLineChartWithStaticData(); // fallback
            }
        });
    }


    private Drawable createGradientDrawable(int startColor, int endColor) {
        // Create a 1x100 bitmap to hold the gradient (height doesn't matter much)
        Bitmap bitmap = Bitmap.createBitmap(1, 100, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        Paint paint = new Paint();
        LinearGradient shader = new LinearGradient(
                0, 0,
                0, canvas.getHeight(),
                startColor,
                endColor,
                Shader.TileMode.CLAMP
        );
        paint.setShader(shader);
        canvas.drawRect(0, 0, canvas.getWidth(), canvas.getHeight(), paint);

        return new BitmapDrawable(getResources(), bitmap);
    }
    private float roundUpToNice(float value, int intervals) {
        if (value <= 0) return 10f;

        // Find the magnitude (e.g., 1730 → 1000)
        float magnitude = (float) Math.pow(10, Math.floor(Math.log10(value)));
        float fraction = value / magnitude;

        // Round fraction up to nearest 1, 2, or 5 (common "nice" numbers)
        float niceFraction;
        if (fraction <= 1.0) niceFraction = 1f;
        else if (fraction <= 2.0) niceFraction = 2f;
        else if (fraction <= 5.0) niceFraction = 5f;
        else niceFraction = 10f;

        float niceValue = niceFraction * magnitude;

        // Ensure we have enough room for `intervals` steps
        // Optional: adjust to make sure niceValue / intervals is also "nice"
        return niceValue;
    }
    /**
     * Optional: Suggest a granularity (step size) for Y-axis labels (e.g., 200, 500)
     */
    private float calculateYAxisGranularity(float axisMax) {
        if (axisMax <= 10) return 1f;
        if (axisMax <= 50) return 5f;
        if (axisMax <= 100) return 10f;
        if (axisMax <= 500) return 50f;
        if (axisMax <= 1000) return 100f;
        return 200f; // for larger values
    }
    private void setupLineChart() {
        // Your existing line chart setup code
        String[] areas = {"Floor", "Gym", "Kitchen", "Bar", "Party Hall", "Store Room"};
        float[] assetCounts = {1600, 1700, 1500, 1650, 1700, 1600};

        List<Entry> assetEntries = new ArrayList<>();
        for (int i = 0; i < areas.length; i++) {
            assetEntries.add(new Entry(i, assetCounts[i]));
        }

        LineDataSet assetSet = new LineDataSet(assetEntries, "Asset Count");
        assetSet.setColor(Color.parseColor("#4A90E2"));
        assetSet.setCircleColor(Color.parseColor("#4A90E2"));
        assetSet.setLineWidth(2f);
        assetSet.setCircleRadius(4f);
        assetSet.setDrawCircles(true);
        assetSet.setDrawValues(false);
        assetSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);

        LineData lineData = new LineData(assetSet);
        lineChart.setData(lineData);
        lineChart.getDescription().setEnabled(false);
        lineChart.setPinchZoom(false);
        lineChart.setDoubleTapToZoomEnabled(false);
        lineChart.setDrawGridBackground(false);
        lineChart.setDrawBorders(false);

        XAxis xAxis = lineChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(areas));
        xAxis.setLabelCount(areas.length, true);
        xAxis.setDrawGridLines(false);

        YAxis leftAxis = lineChart.getAxisLeft();
        leftAxis.setAxisMinimum(0f);
        leftAxis.setAxisMaximum(2000f);
        leftAxis.setDrawGridLines(true);
        leftAxis.setGridColor(Color.LTGRAY);

        lineChart.getAxisRight().setEnabled(false);
        lineChart.getLegend().setEnabled(true);
        lineChart.getLegend().setWordWrapEnabled(true);
        lineChart.animateY(1000);
        lineChart.invalidate();
    }
}