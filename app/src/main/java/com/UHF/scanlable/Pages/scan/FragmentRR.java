package com.UHF.scanlable.Pages.scan;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.UHF.scanlable.Allvalues;
import com.UHF.scanlable.MainActivity;
import com.UHF.scanlable.Pages.result.ActivityResultRFID;
import com.UHF.scanlable.Pages.Tag;
import com.UHF.scanlable.R;
import com.UHF.scanlable.Reader;
import com.UHF.scanlable.api.ApiService;
import com.UHF.scanlable.api.MyRequest;
import com.UHF.scanlable.api.MyResponse;
import com.UHF.scanlable.api.auth.RetrofitClient;
import com.UHF.scanlable.utils.RFIDManager;
import com.google.gson.Gson;
import com.rfid.InventoryTagMap;
import com.rfid.trans.ReadTag;
import com.rfid.trans.ReaderParameter;
import com.rfid.trans.TagCallback;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.CopyOnWriteArrayList;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FragmentRR extends Fragment {
    private static final String ARG_ROOM_NUMBER = "room_number";
    private static final String ARG_ASSET_COUNT = "asset_count";
    private static final String ARG_AREA_NAME = "area_name";
    private static final String FRAGMENT_TAG = "FragmentRR";

    private TextView circleAvatar;
    private String roomNumber;
    private boolean isRoomMode = false;
    private TextView totalTagContent;
    private TextView uniqueTagContent;
    private TextView readRateContent;
    private TextView readTimeContent;
    private FloatingActionButton inventoryButton;

    private boolean isScanning = false;
    private Timer timer;
    private int timeElapsed = 0;
    private final Map<String, Integer> dtIndexMap = new LinkedHashMap<>();
    private final List<InventoryTagMap> scannedTags = new CopyOnWriteArrayList<>();
    private final Map<String, Long> rateMap = new Hashtable<>();
    private ReaderParameter readerParameter;

    private static final int MSG_UPDATE_STATS = 0;
    private static final int SCAN_INTERVAL = 1000;
    private static final String TAG = "FragmentRR";
    private FloatingActionButton settingsButton;
    private static final int SETTINGS_REQUEST_CODE = 1001;

    private Handler mainHandler;
    private ApiService apiService;
    private String areaName;
    private int totalAssetCount;

    // Prevent multiple API calls
    private boolean isApiCallInProgress = false;

    private final TagCallback rfidCallback = new TagCallback() {
        @Override
        public void tagCallback(ReadTag tag) {
            if (tag == null || !isScanning || !isAdded()) return;

            try {
                String epc = tag.epcId.toUpperCase();

                int encodingFormat = getActivity() != null ?
                        android.preference.PreferenceManager.getDefaultSharedPreferences(getActivity())
                                .getInt("selectedFormat", readerParameter != null ? readerParameter.AsciiPtr : 0) : 0;
                boolean useAscii = (encodingFormat == 1 && (readerParameter == null || readerParameter.TidLen == 0));

                if (useAscii) {
                    epc = hexToAscii(epc);
                }

                synchronized (dtIndexMap) {
                    Integer existingIndex = dtIndexMap.get(epc);
                    if (existingIndex == null) {
                        dtIndexMap.put(epc, dtIndexMap.size());
                        InventoryTagMap m = new InventoryTagMap();
                        m.strEPC = epc;
                        m.antenna = tag.antId;
                        m.strRSSI = String.valueOf(tag.rssi);
                        m.nReadCount = 1;
                        scannedTags.add(m);
                    } else {
                        InventoryTagMap old = scannedTags.get(existingIndex);
                        InventoryTagMap updated = new InventoryTagMap();
                        updated.strEPC = old.strEPC;
                        updated.antenna = old.antenna | tag.antId;
                        updated.strRSSI = String.valueOf(tag.rssi);
                        updated.nReadCount = old.nReadCount + 1;
                        scannedTags.set(existingIndex, updated);
                    }
                }

                mainHandler.removeMessages(MSG_UPDATE_STATS);
                mainHandler.sendEmptyMessage(MSG_UPDATE_STATS);
            } catch (Exception e) {
                Log.e(TAG, "Callback error", e);
            }
        }

        @Override public int CRCErrorCallBack(int reason) { return 0; }
        @Override public void FinishCallBack() {}
        @Override public int tagCallbackFailed(int reason) { return 0; }
    };

    public static FragmentRR newInstance(int assetCount, String areaName) {
        FragmentRR fragment = new FragmentRR();
        Bundle args = new Bundle();
        args.putInt(ARG_ASSET_COUNT, assetCount);
        args.putString(ARG_AREA_NAME, areaName);
        fragment.setArguments(args);
        return fragment;
    }

    public static FragmentRR newInstanceForRoom(String roomNumber, int assetCount) {
        FragmentRR fragment = new FragmentRR();
        Bundle args = new Bundle();
        args.putString(ARG_ROOM_NUMBER, roomNumber);
        args.putInt(ARG_ASSET_COUNT, assetCount);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_rr, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        settingsButton = view.findViewById(R.id.settingsButton);

        totalTagContent = view.findViewById(R.id.totalTagContent);
        uniqueTagContent = view.findViewById(R.id.uniqueTagContent);
        readRateContent = view.findViewById(R.id.readRateContent);
        readTimeContent = view.findViewById(R.id.readTimeContent);
        inventoryButton = view.findViewById(R.id.rr_inventoryButton);
        Button resetButton = view.findViewById(R.id.resetvalue);
        Button postDataButton = view.findViewById(R.id.postdata);
        circleAvatar = view.findViewById(R.id.circleAvatar);

        apiService = RetrofitClient.getRetrofitInstance(Allvalues.Token).create(ApiService.class);

        if (getArguments() != null) {
            roomNumber = getArguments().getString(ARG_ROOM_NUMBER);
            totalAssetCount = getArguments().getInt(ARG_ASSET_COUNT);
            areaName = getArguments().getString(ARG_AREA_NAME);
            isRoomMode = roomNumber != null && !roomNumber.isEmpty();

            circleAvatar.setText(String.valueOf(totalAssetCount));
            totalTagContent.setText("0");
        }
        settingsButton.setOnClickListener(v -> navigateToSettings());

        resetButton.setOnClickListener(v -> resetValues());
        inventoryButton.setOnClickListener(v -> toggleScanning());
        postDataButton.setOnClickListener(v -> checkTags());

        try {
            readerParameter = Reader.rrlib.GetInventoryParameter();
        } catch (Exception e) {
            Log.e(TAG, "Failed to get reader params", e);
        }

        mainHandler = new Handler(Looper.getMainLooper(), msg -> {
            if (msg.what == MSG_UPDATE_STATS) {
                updateUI();
                return true;
            }
            return false;
        });

        view.setFocusableInTouchMode(true);
        view.requestFocus();
        view.setOnKeyListener((v, keyCode, event) -> {
            if (event.getAction() == KeyEvent.ACTION_DOWN) {
                if (keyCode == KeyEvent.KEYCODE_F9 || keyCode == KeyEvent.KEYCODE_F10 ||
                        keyCode == KeyEvent.KEYCODE_F11 || keyCode == 305 || keyCode == 619 || keyCode == 621) {
                    toggleScanning();
                    return true;
                }
            }
            return false;
        });

        // Check if we were scanning before and restore state
        checkAndRestoreScanState();
    }
    private void navigateToSettings() {
        // Create an intent to open MainActivity with settings page selected
        Intent intent = new Intent(getActivity(), MainActivity.class);
        intent.putExtra("SELECTED_TAB", 2); // 2 is the index for settings page
        startActivityForResult(intent, SETTINGS_REQUEST_CODE);
    }  @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == SETTINGS_REQUEST_CODE) {
            // Settings were updated, apply them to current scanning
            applyCurrentSettings();
        }
    }    private void applyCurrentSettings() {
        try {
            if (Reader.rrlib == null) {
                Toast.makeText(getContext(), "RFID reader not initialized", Toast.LENGTH_SHORT).show();
                return;
            }

            // Get current settings from SharedPreferences
            SharedPreferences preferences = android.preference.PreferenceManager.getDefaultSharedPreferences(getActivity());

            int tidlen = preferences.getInt("tidlen", 0);
            int tidptr = preferences.getInt("tidptr", 0);
            int qvalue = preferences.getInt("qvalue", 4);
            int scanTime = preferences.getInt("ScanTime", 0);
            int session = preferences.getInt("session", 0);
            int jgTimes = preferences.getInt("jgTimes", 0);
            int encodingFormat = preferences.getInt("selectedFormat", 0);

            // Update reader parameters
            ReaderParameter param = Reader.rrlib.GetInventoryParameter();
            if (param != null) {
                param.QValue = qvalue;
                param.Session = session;
                param.TidLen = tidlen;
                param.TidPtr = tidptr;
                param.ScanTime = scanTime;

                // Handle session value
                int Session = session;
                if (Session == 4) Session = 255;
                param.Session = Session;
                param.Interval = jgTimes * 10;

                // Apply encoding format
                param.AsciiPtr = encodingFormat;

                Reader.rrlib.SetInventoryParameter(param);
                readerParameter = param; // Update local reference

                Toast.makeText(getContext(), "Settings applied", Toast.LENGTH_SHORT).show();

                // If currently scanning, restart with new settings
                if (isScanning) {
                    restartScanningWithNewSettings();
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error applying settings", e);
            Toast.makeText(getContext(), "Error applying settings", Toast.LENGTH_SHORT).show();
        }
    }

    private void restartScanningWithNewSettings() {
        if (isScanning) {
            // Stop current scanning
            RFIDManager.getInstance().stopScanning(FRAGMENT_TAG);
            isScanning = false;

            // Small delay to ensure clean stop
            new Handler().postDelayed(() -> {
                // Restart scanning with new settings
                startScanning();
            }, 100);
        }
    }

    private void checkAndRestoreScanState() {
        RFIDManager rfidManager = RFIDManager.getInstance();
        if (rfidManager.isScanning() && FRAGMENT_TAG.equals(rfidManager.getCurrentUser())) {
            // We were scanning before configuration change, restore state
            Log.d(TAG, "Restoring previous scan state");
            isScanning = true;
            inventoryButton.setImageResource(android.R.drawable.ic_media_pause);

            // Restart timer for UI updates
            startTimer();

            // Update UI immediately
            updateUI();
        }
    }

    private void startTimer() {
        if (timer != null) {
            timer.cancel();
        }
        timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                timeElapsed++;
                mainHandler.removeMessages(MSG_UPDATE_STATS);
                mainHandler.sendEmptyMessage(MSG_UPDATE_STATS);
            }
        }, 0, SCAN_INTERVAL);
    }

    private void stopTimer() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }

    private void resetValues() {
        if (isScanning) {
            stopScanning();
        }
        synchronized (dtIndexMap) {
            scannedTags.clear();
            dtIndexMap.clear();
        }
        timeElapsed = 0;
        rateMap.clear();

        totalTagContent.setText("0");
        uniqueTagContent.setText("0");
        readRateContent.setText("0 (t/s)");
        readTimeContent.setText(secToTime(0));

        Toast.makeText(getContext(), "Values Reset", Toast.LENGTH_SHORT).show();
    }

    private void toggleScanning() {
        if (isScanning) {
            stopScanning();
        } else {
            startScanning();
        }
    }

    private void startScanning() {
        if (Reader.rrlib == null) {
            Toast.makeText(getContext(), "RFID not initialized", Toast.LENGTH_SHORT).show();
            return;
        }

        RFIDManager rfidManager = RFIDManager.getInstance();
        if (rfidManager.isScanning()) {
            if (FRAGMENT_TAG.equals(rfidManager.getCurrentUser())) {
                return; // already ours
            } else {
                Toast.makeText(getContext(), "Scan active in another screen", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        try {
//            synchronized (dtIndexMap) { // Keep existing tags
//                scannedTags.clear(); // Do not clear if you want to resume
//                dtIndexMap.clear(); // Do not clear if you want to resume
//            }
//            timeElapsed = 0; // Do not reset if resuming
//            rateMap.clear(); // Do not clear if resuming

            boolean started = rfidManager.startScanning(rfidCallback, FRAGMENT_TAG);

            if (started) {
                isScanning = true;
                startTimer();
                inventoryButton.setImageResource(android.R.drawable.ic_media_pause);
                Toast.makeText(getContext(), "Scanning started", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getContext(), "Start failed", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e(TAG, "Start error", e);
            Toast.makeText(getContext(), "Scan error", Toast.LENGTH_SHORT).show();
        }
    }
    private void stopScanning() {
        if (!isScanning) return;

        try {
            RFIDManager.getInstance().stopScanning(FRAGMENT_TAG);
            stopTimer();
            isScanning = false;
            inventoryButton.setImageResource(android.R.drawable.ic_media_play);
            Toast.makeText(getContext(), "Scanning stopped", Toast.LENGTH_SHORT).show();

            List<String> scannedTagIds = getScannedTagIds();
            if (scannedTagIds.isEmpty()) {
//                scannedTagIds.add("NO_TAGS_SCANNED_DUMMY_VALUE");
                Log.d(TAG, "No tags scanned during this session - sending dummy value");
            }

            if (isRoomMode) {
                callTagValidationApi(scannedTagIds);
            } else {
                sendScannedTagsToServer();
            }

        } catch (Exception e) {
            Log.e(TAG, "Stop error", e);
        }
    }
    private void sendScannedTagsToServer() {
        if (areaName == null || areaName.isEmpty()) {
            return;
        }

        List<String> scannedTagIds = getScannedTagIds();
        if (scannedTagIds.isEmpty()) {
//            scannedTagIds.add("NO_TAGS_SCANNED_DUMMY_VALUE");
            Log.d(TAG, "No tags to send - using dummy value");
            // Don't show toast or return here
        }

        Log.d(TAG, "Sending " + scannedTagIds.size() + " tags to server for area: " + areaName);

        MyRequest request = new MyRequest(scannedTagIds);
        apiService.postval(areaName, true, request).enqueue(new Callback<MyResponse>() {
            @Override
            public void onResponse(@NonNull Call<MyResponse> call, @NonNull Response<MyResponse> response) {
                if (isAdded() && response.isSuccessful() && response.body() != null) {
                    MyResponse apiResponse = response.body();
                    processApiResponse(apiResponse, scannedTagIds.size());
                } else {
                    Log.e(TAG, "API call failed: " + response.code());
                    if (isAdded()) {
                        Toast.makeText(getContext(), "Server error: " + response.code(), Toast.LENGTH_SHORT).show();
                    }                }
            }

            @Override
            public void onFailure(@NonNull Call<MyResponse> call, @NonNull Throwable t) {
                if (isAdded()) {
                    Log.e(TAG, "API call failed: " + t.getMessage());
                    Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
    private List<String> getScannedTagIds() {
        List<String> tagIds;
        synchronized (dtIndexMap) {
            tagIds = new ArrayList<>(dtIndexMap.keySet());
        }
        return tagIds;
    }

    private void processApiResponse(MyResponse response, int totalScanned) {
        if (response == null || response.getResponses() == null) {
            Toast.makeText(getContext(), "Invalid response from server", Toast.LENGTH_SHORT).show();
            return;
        }

        List<Tag> serverTags = response.getResponses();
        int found = 0, notFound = 0, invalid = 0;

        for (Tag tag : serverTags) {
            String status = tag.getStatus();
            if ("found".equalsIgnoreCase(status)) {
                found++;
            } else if ("not found".equalsIgnoreCase(status)) {
                notFound++;
            } else {
                invalid++;
            }
        }

        @SuppressLint("DefaultLocale") String message = String.format("Scanned: %d tags\nFound: %d, Not Found: %d, Invalid: %d",
                totalScanned, found, notFound, invalid);
        Toast.makeText(getContext(), message, Toast.LENGTH_LONG).show();
    }

    @SuppressLint("SetTextI18n")
    private void updateUI() {
        if (!isAdded()) return;

        int uniqueCount;
        long totalReads = 0;

        synchronized (dtIndexMap) {
            uniqueCount = dtIndexMap.size();
            for (InventoryTagMap tag : scannedTags) {
                totalReads += tag.nReadCount;
            }
        }

        circleAvatar.setText(String.valueOf(totalAssetCount));
        totalTagContent.setText(String.valueOf(totalReads));
        uniqueTagContent.setText(String.valueOf(uniqueCount));
        readTimeContent.setText(secToTime(timeElapsed));

        Long before = rateMap.get("before");
        rateMap.put("before", totalReads);
        if (before != null && timeElapsed > 0) {
            readRateContent.setText((totalReads - before) + " (t/s)");
        } else {
            readRateContent.setText("0 (t/s)");
        }
    }

    private String secToTime(long seconds) {
        @SuppressLint("SimpleDateFormat") SimpleDateFormat formatter = new SimpleDateFormat("HH:mm:ss");
        formatter.setTimeZone(TimeZone.getTimeZone("GMT+00:00"));
        return formatter.format(seconds * 1000);
    }

    private static String hexToAscii(String hexStr) {
        StringBuilder output = new StringBuilder();
        for (int i = 0; i < hexStr.length(); i += 2) {
            String str = hexStr.substring(i, Math.min(i + 2, hexStr.length()));
            output.append((char) Integer.parseInt(str, 16));
        }
        return output.toString();
    }

    private void checkTags() {
        List<String> scannedTagIds = getScannedTagIds();
        if (scannedTagIds.isEmpty()) {
//            scannedTagIds.add("NO_TAGS_SCANNED_DUMMY_VALUE");
            // Remove the toast that prevents the API call
            // Toast.makeText(getContext(), "No tags scanned", Toast.LENGTH_SHORT).show();
            // Don't return here - continue to call the API with dummy data
        }
        callTagValidationApi(scannedTagIds);
    }

    private void callTagValidationApi(List<String> scannedTagIds) {
        if (isApiCallInProgress) return;
        isApiCallInProgress = true;

        MyRequest request = new MyRequest(scannedTagIds);
        Call<MyResponse> call;

        if (isRoomMode) {
            call = apiService.postStrings(roomNumber, false, request);
        } else {
            if (areaName == null || areaName.isEmpty()) {
                isApiCallInProgress = false;
                return;
            }
            call = apiService.postval(areaName, false, request);
        }

        call.enqueue(new Callback<MyResponse>() {
            @Override
            public void onResponse(@NonNull Call<MyResponse> call, @NonNull Response<MyResponse> response) {
                isApiCallInProgress = false;
                if (isAdded() && response.isSuccessful() && response.body() != null) {
                    Log.d(TAG, "API Response Successful");
                    MyResponse apiResponse = response.body();
                    List<Tag> serverTags = apiResponse.getResponses();
                    if (serverTags == null || serverTags.isEmpty()) {
                        Toast.makeText(getContext(), "Empty response", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int found = 0, notFound = 0, invalid = 0;
                    for (Tag tag : serverTags) {
                        String status = tag.getStatus();
                        if ("found".equalsIgnoreCase(status)) {
                            found++;
                        } else if ("not found".equalsIgnoreCase(status)) {
                            notFound++;
                        } else {
                            invalid++;
                        }
                    }

                    @SuppressLint("DefaultLocale") String message = String.format("Scanned: %d tags\nFound: %d, Not Found: %d, Invalid: %d",
                            scannedTagIds.size(), found, notFound, invalid);
                    if (isAdded()) {
                        Toast.makeText(getContext(), message, Toast.LENGTH_LONG).show();

                        Integer reportId = serverTags.get(0).getUniqueReportKey();
                        if (reportId == null) reportId = 0;

                        Intent intent = new Intent(getContext(), ActivityResultRFID.class);
                        intent.putParcelableArrayListExtra("tags", new ArrayList<>(serverTags));
                        intent.putExtra("total", found + notFound + invalid);
                        intent.putExtra("found", found);
                        intent.putExtra("notFound", notFound);
                        intent.putExtra("invalid", invalid);
                        intent.putExtra("uniqueReportId", reportId);
                        startActivity(intent);
                    }
                } else {
                    if (isAdded()) {
                        Toast.makeText(getContext(), "Server error: " + response.code(), Toast.LENGTH_SHORT).show();
                    }                }
            }

            @Override
            public void onFailure(@NonNull Call<MyResponse> call, @NonNull Throwable t) {
                Log.e(TAG, "API Call Failure: " + t.getMessage(), t);
                isApiCallInProgress = false;
                if (isAdded()) {
                    Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();

        Log.d(TAG, "onResume: Fragment resumed");
        // Check if we need to restore scan state when coming back from other fragments
        checkAndRestoreScanState();
    }

    @Override
    public void onPause() {
        super.onPause();
        Log.d(TAG, "onPause: Fragment paused");
        // Don't stop scanning automatically - let user control it
        // Only update UI state
        if (isScanning) {
            inventoryButton.setImageResource(android.R.drawable.ic_media_pause);
        } else {
            inventoryButton.setImageResource(android.R.drawable.ic_media_play);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        Log.d(TAG, "onDestroyView: Fragment view destroyed");
        // Only stop if this fragment was the one scanning
        if (isScanning) {
            stopScanning();
        }
        stopTimer();
        mainHandler.removeCallbacksAndMessages(null);
    }
}