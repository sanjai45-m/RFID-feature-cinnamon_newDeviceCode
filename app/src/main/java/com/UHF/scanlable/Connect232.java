package com.UHF.scanlable;

import android.bld.RFIDManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.media.SoundPool;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.WindowManager;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.UHF.scanlable.Pages.DeviceNewActivity;
import com.lckj.lcrrgxmodule.factory.LcModule;
import com.rfid.PowerUtil;

import java.util.HashMap;

public class Connect232 extends AppCompatActivity {

    private static final String TAG = "CONNECT_RS232";
    private static String devport = "/dev/ttyS3"; // 蓝畅
    private static String devport2 = "/dev/ttyS2"; // 蓝畅

    private TextView mConectButton, txtSerialPort;
    private RadioButton mBaud57600View, mBaud115200View;
    private Context mContext;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON,
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(R.layout.activity_connect232);

        initializeViews();

        // ✅ Skip all permission checks — proceed directly
        PowerUtil.power("1"); // 上电
        mContext = this;

        try {
            RFIDManager rfidManager = RFIDManager.getDefaultInstance(mContext);
            Log.e(TAG, "getRFIDType --> " + rfidManager.getRFIDType());
            if (rfidManager.getRFIDType() == 0x10 || rfidManager.getRFIDType() == 0x20) {
                Reader.rrlib = new LcModule(this).createProduct();
                txtSerialPort.setText(devport);
                autoConnectPort();
            } else {
                Toast.makeText(mContext, "Unsupported RFID type: " + rfidManager.getRFIDType(), Toast.LENGTH_SHORT).show();
                setupManualConnection();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting RFID manager, using manual connection", e);
            setupManualConnection();
        }
    }

    private void initializeViews() {
        txtSerialPort = findViewById(R.id.txtSerialPort);
        mConectButton = findViewById(R.id.textview_connect);
        mBaud57600View = findViewById(R.id.baud_57600);
        mBaud115200View = findViewById(R.id.baud_115200);
    }

    private void autoConnectPort() {
        int res;
        try {
            if (Build.VERSION.SDK_INT == Build.VERSION_CODES.P) { // 安卓9
                res = Reader.rrlib.Connect(devport2, 115200);
                if (res == 48) {
                    res = Reader.rrlib.Connect(devport, 57600);
                }
            } else { // 其他版本
                res = Reader.rrlib.Connect(devport, 115200);
                if (res == 48) {
                    res = Reader.rrlib.Connect(devport, 57600);
                }
            }

            if (res == 0) {
                Toast.makeText(this, getString(R.string.openport_success), Toast.LENGTH_SHORT).show();
                navigateToMainActivity();
                // When connection succeeds
                SharedPreferences prefs = getSharedPreferences("RFID_PREFS", MODE_PRIVATE);
                prefs.edit().putBoolean("rfid_connected", true).apply();
            } else {
                Toast.makeText(this, getString(R.string.openport_failed), Toast.LENGTH_SHORT).show();
                Log.e(TAG, "autoConnectPort failed with code: " + res);
                setupManualConnection(); // Allow manual retry
                // When disconnected or failed
                SharedPreferences prefs = getSharedPreferences("RFID_PREFS", MODE_PRIVATE);
                prefs.edit().putBoolean("rfid_connected", false).apply();
            }
        } catch (Exception e) {
            Log.e(TAG, "autoConnectPort Exception: ", e);
            Toast.makeText(this, getString(R.string.openport_failed), Toast.LENGTH_SHORT).show();
            setupManualConnection();
        }
    }

    private void setupManualConnection() {
        try {
            Reader.rrlib = new LcModule(this).createProduct();
            txtSerialPort.setText(devport);

            mBaud57600View.setOnClickListener(v -> {
                try {
                    Reader.rrlib = new LcModule(Connect232.this).createProduct(0x20);
                    Toast.makeText(Connect232.this, "GX Mode Selected", Toast.LENGTH_SHORT).show();
                } catch (Exception e) {
                    Log.e(TAG, "Error setting GX mode", e);
                }
            });

            mBaud115200View.setOnClickListener(v -> {
                try {
                    Reader.rrlib = new LcModule(Connect232.this).createProduct(0x10);
                    Toast.makeText(Connect232.this, "RR Mode Selected", Toast.LENGTH_SHORT).show();
                } catch (Exception e) {
                    Log.e(TAG, "Error setting RR mode", e);
                }
            });

            mConectButton.setOnClickListener(v -> manualConnect());

        } catch (Throwable ex) {
            Log.e(TAG, "Error in manual connection setup", ex);
            Toast.makeText(Connect232.this, "Error initializing RFID module", Toast.LENGTH_LONG).show();
        }
    }

    private void manualConnect() {
        int result;
        try {
            if (Reader.rrlib == null) {
                Toast.makeText(this, "RFID module not initialized", Toast.LENGTH_SHORT).show();
                return;
            }

            if (Build.VERSION.SDK_INT == Build.VERSION_CODES.P) {
                result = Reader.rrlib.Connect(devport2, 115200);
                if (result == 48) {
                    result = Reader.rrlib.Connect(devport, 57600);
                }
            } else {
                result = Reader.rrlib.Connect(devport, 115200);
                if (result == 48) {
                    result = Reader.rrlib.Connect(devport, 57600);
                }
            }

        if (result == 0) {
                Toast.makeText(this, getString(R.string.openport_success), Toast.LENGTH_SHORT).show();
                // Store the successful connection result in SharedPreferences
                SharedPreferences sharedPreferences = getSharedPreferences("RFID_PREFS", MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putBoolean("isConnected", true);
                editor.apply();
                navigateToMainActivity();
            } else {
                navigateToMainActivity();

                Toast.makeText(this, "Test : " + "Testing View", Toast.LENGTH_SHORT).show();

                Log.e(TAG, "Manual connect failed: " + result);
                // Store the failed connection result in SharedPreferences
                SharedPreferences sharedPreferences = getSharedPreferences("RFID_PREFS", MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();
                Log.d(TAG, "Editor object: " + editor);
                System.out.println(editor);
                editor.putBoolean("isConnected", false);
                Log.d(TAG, "Setting isConnected to false");
                editor.apply();
            }
        } catch (Exception e) {
            Log.e(TAG, "Manual connect exception", e);
            Toast.makeText(this, "Connection error", Toast.LENGTH_SHORT).show();
        }
    }

    private void navigateToMainActivity() {
        Intent intent = new Intent(Connect232.this, DeviceNewActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            showExitConfirmation();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    private void showExitConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Exit App")
                .setMessage("Are you sure you want to exit?")
                .setPositiveButton("Yes", (dialog, which) -> finish())
                .setNegativeButton("No", null)
                .show();
    }

    // Sound pool (unused in this activity, but kept for compatibility)
    static HashMap<Integer, Integer> soundMap = new HashMap<>();
    private static SoundPool soundPool;
    private static AudioManager am;
}