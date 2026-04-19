package com.UHF.scanlable.utils;

import com.UHF.scanlable.Reader;
import com.rfid.trans.TagCallback;
import android.util.Log;

public class RFIDManager {
    private static final String TAG = "RFIDManager";
    private static RFIDManager instance;
    private boolean isScanning = false;
    private TagCallback currentCallback;
    private String currentUser;

    private RFIDManager() {}

    public static synchronized RFIDManager getInstance() {
        if (instance == null) {
            instance = new RFIDManager();
        }
        return instance;
    }

    public synchronized boolean startScanning(TagCallback callback, String user) {
        Log.d(TAG, "startScanning requested by: " + user + ", currently scanning: " + isScanning + ", current user: " + currentUser);

        if (isScanning) {
            // If it's the same user, allow restart (they might be changing settings)
            if (user.equals(currentUser)) {
                Log.d(TAG, "Same user requesting scan - stopping current scan first");
                stopScanning(user);
                // Small delay to ensure clean stop
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            } else {
                Log.w(TAG, "Scan already active for different user: " + currentUser +
                        ". New user: " + user + " will take control.");
                // Force stop the current scan and let new user take over
                stopScanning("ALL");
            }
        }

        try {
            Reader.rrlib.SetCallBack(callback);
            int result = Reader.rrlib.StartRead();

            if (result == 0) {
                isScanning = true;
                currentCallback = callback;
                currentUser = user;
                Log.d(TAG, "Scanning started successfully for: " + user);
                return true;
            } else {
                Log.e(TAG, "StartRead failed with result: " + result);
                return false;
            }
        } catch (Exception e) {
            Log.e(TAG, "Exception in startScanning: ", e);
            return false;
        }
    }
    public synchronized void stopScanning(String user) {
        Log.d(TAG, "stopScanning requested by: " + user + ", current user: " + currentUser);

        if (isScanning && (user.equals(currentUser) || "ALL".equals(user))) {
            try {
                Reader.rrlib.StopRead();
                isScanning = false;
                currentCallback = null;
                currentUser = null;
                Log.d(TAG, "Scanning stopped successfully for: " + user);
            } catch (Exception e) {
                Log.e(TAG, "Exception in stopScanning: ", e);
            }
        } else {
            Log.d(TAG, "Stop scanning ignored - user mismatch or not scanning");
        }
    }

    public synchronized boolean isScanning() {
        return isScanning;
    }

    public synchronized String getCurrentUser() {
        return currentUser;
    }

    public synchronized boolean isUserScanning(String user) {
        return isScanning && user.equals(currentUser);
    }

    public synchronized void forceStopAll() {
        Log.d(TAG, "Force stopping all scans");
        try {
            Reader.rrlib.StopRead();
            isScanning = false;
            currentCallback = null;
            currentUser = null;
        } catch (Exception e) {
            Log.e(TAG, "Exception in forceStopAll: ", e);
        }
    }
}