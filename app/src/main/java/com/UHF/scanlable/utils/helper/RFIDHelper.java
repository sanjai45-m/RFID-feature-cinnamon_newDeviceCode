package com.UHF.scanlable.utils.helper;

// RFIDHelper.java

import android.content.Context;
import android.util.Log;

import com.lckj.lcrrgxmodule.factory.LcModule;
import com.rfid.PowerUtil;

public class RFIDHelper {
    private static final String TAG = "RFIDHelper";
    private static String devport = "/dev/ttyS3";
    private static String devport2 = "/dev/ttyS2";

    public static boolean isConnected = false;
    public static Object rrlib = null; // Keep as Object or use interface if possible

    public static boolean connect(Context context) {
        PowerUtil.power("1"); // Ensure power is on

        try {
            if (rrlib == null) {
                rrlib = new LcModule(context).createProduct();
            }

            int res;
            if (android.os.Build.VERSION.SDK_INT == android.os.Build.VERSION_CODES.P) {
                res = ((com.lckj.lcrrgxmodule.factory.RfidUhfProduct) rrlib).Connect(devport2, 115200);
                if (res == 48) {
                    res = ((com.lckj.lcrrgxmodule.factory.RfidUhfProduct) rrlib).Connect(devport, 57600);
                }
            } else {
                res = ((com.lckj.lcrrgxmodule.factory.RfidUhfProduct) rrlib).Connect(devport, 115200);
                if (res == 48) {
                    res = ((com.lckj.lcrrgxmodule.factory.RfidUhfProduct) rrlib).Connect(devport, 57600);
                }
            }

            isConnected = (res == 0);
            Log.d(TAG, "RFID connect result: " + res + " | isConnected: " + isConnected);
            return isConnected;

        } catch (Exception e) {
            Log.e(TAG, "RFID connection failed", e);
            isConnected = false;
            return false;
        }
    }

    public static void disconnect() {
        if (rrlib != null) {
            try {
                ((com.lckj.lcrrgxmodule.factory.RfidUhfProduct) rrlib).DisConnect();
            } catch (Exception e) {
                Log.e(TAG, "Disconnect error", e);
            }
        }
        isConnected = false;
        rrlib = null;
    }
}