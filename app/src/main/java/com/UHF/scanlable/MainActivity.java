package com.UHF.scanlable;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.SoundPool;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import com.UHF.scanlable.adapter.FragmentAdapter;
import com.UHF.scanlable.fragment.ReadFragment;
import com.UHF.scanlable.fragment.ReadWriteFragment;
import com.UHF.scanlable.fragment.SettingFragment;
import com.UHF.scanlable.utils.HardwareTriggerListener;
import com.UHF.scanlable.utils.RFIDManager;
import com.UHF.scanlable.utils.SPUtils;
//import com.android.usbserial.util.BuildConfig;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.lckj.lcrrgxmodule.factory.LcModule;
import com.rfid.PowerUtil;
import com.rfid.trans.ReaderParameter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class MainActivity extends BaseActivity implements Toolbar.OnMenuItemClickListener {

    private ViewPager mViewPager;
    private BottomNavigationView mBottomNavView;
    private FragmentAdapter adapter;
    private Fragment fg;
    private int currentVisiblePage = 0; // Track actual visible page

    //用户权限
    private String[] permissions = new String[]{
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.READ_EXTERNAL_STORAGE};
    private List<String> mPermissionList;
    private final int mRequestCode = 100;//权限请求码
    private AlertDialog mPermissionDialog;

    private static HashMap<Integer, Integer> soundMap = new HashMap<Integer, Integer>();
    private static SoundPool soundPool;
    private static AudioManager am;
    private long exitTime = 0;
    //    private String comPort = "/dev/ttyS2";
    private String comPort = "/dev/ttyS3";

    //TODO:2023-12-27
    private static final String TAG = "LJH########";
    //TODO:END

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentLayout(R.layout.activity_main);
        initPermission();
        setTitle(getString(R.string.tab_scan));//设置标题
        setToolBarMenuOnclick(this);
        mViewPager = findViewById(R.id.view_pager);
        mBottomNavView = findViewById(R.id.bottom_nav_view);

        mViewPager.setOffscreenPageLimit(3);
        List<Fragment> fragments = new ArrayList<>();
        fragments.add(new ReadFragment());
        fragments.add(new ReadWriteFragment());
        fragments.add(new SettingFragment());
        adapter = new FragmentAdapter(fragments, getSupportFragmentManager());
        mViewPager.setAdapter(adapter);
        fg = adapter.getItem(0);
        handleIntent(getIntent());

        mBottomNavView.setOnNavigationItemSelectedListener(menuItem -> {
            int menuId = menuItem.getItemId();
            if (menuId == R.id.tab_one) {
                setTitle(getString(R.string.tab_scan));
                mViewPager.setCurrentItem(0);
            } else if (menuId == R.id.tab_two) {
                setTitle(getString(R.string.tab_rw));
                mViewPager.setCurrentItem(1);
            } else if (menuId == R.id.tab_three) {
                setTitle(getString(R.string.tab_param));
                mViewPager.setCurrentItem(2);
            }

            return false;
        });
        mViewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {}

            @Override
            public void onPageSelected(int position) {
                currentVisiblePage = position; // 👈 Track visible page
                updateTitleAndNav(position);
            }

            @Override
            public void onPageScrollStateChanged(int state) {}
        });
        initSound();
        initSet();
    }
    private void updateTitleAndNav(int position) {
        switch (position) {
            case 0:
                setTitle(getString(R.string.tab_scan));
                break;
            case 1:
                setTitle(getString(R.string.tab_rw));
                break;
            case 2:
                setTitle(getString(R.string.tab_param));
                break;
        }
        mBottomNavView.getMenu().getItem(position).setChecked(true);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {

        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
    }
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        handleIntent(intent);
    }

    private void handleIntent(Intent intent) {
        if (intent != null && intent.hasExtra("SELECTED_TAB")) {
            int selectedTab = intent.getIntExtra("SELECTED_TAB", 0);
            mViewPager.setCurrentItem(selectedTab);

            // Update title based on selected tab
            switch (selectedTab) {
                case 0:
                    setTitle(getString(R.string.tab_scan));
                    break;
                case 1:
                    setTitle(getString(R.string.tab_rw));
                    break;
                case 2:
                    setTitle(getString(R.string.tab_param));
                    break;
            }
        } else {
            setTitle(getString(R.string.tab_scan)); // Default title
        }
    }
    private void initSet() {
        if (Reader.rrlib == null) {
            Log.w(TAG, "Reader.rrlib is null; skipping initSet");
            return;
        }

        int i = Reader.rrlib.GetModuleVersion();
        if (i == 1) {
            // Load settings from SharedPreferences with defaults
            SharedPreferences preferences = android.preference.PreferenceManager.getDefaultSharedPreferences(this);

            int tidlen = preferences.getInt("tidlen", 0);
            int tidptr = preferences.getInt("tidptr", 0);
            int qvalue = preferences.getInt("qvalue", 4);
            int scanTime = preferences.getInt("ScanTime", 0);
            int session = preferences.getInt("session", 0);
            int jgTimes = preferences.getInt("jgTimes", 0);

            ReaderParameter param = Reader.rrlib.GetInventoryParameter();
            param.QValue = qvalue;
            param.Session = session;
            param.TidLen = tidlen;
            param.TidPtr = tidptr;
            param.ScanTime = scanTime;
            int Session = session;
            if (Session == 4) Session = 255;
            param.Session = Session;
            param.Interval = jgTimes * 10;

            Reader.rrlib.SetInventoryParameter(param);
        }
    }    private void initSound() {
        soundPool = new SoundPool.Builder()
                .setMaxStreams(10)
                .setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build())
                .build();
        soundMap.put(1, soundPool.load(this, R.raw.barcodebeep, 1));
        am = (AudioManager) getSystemService(Context.AUDIO_SERVICE);

        // 🔥 SAFETY CHECK: Only set sound if rrlib is initialized
        if (Reader.rrlib != null) {
            Reader.rrlib.setsoundid(soundMap.get(1), soundPool);
        } else {
            Log.w(TAG, "Reader.rrlib is null; skipping setsoundid");
            // Optionally: show a message or defer sound setup
        }
    }



    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu, menu);
        return true;
    }

    @Override
    protected void onDestroy() {
        // TODO Auto-generated method stub
        // Only disconnect when the app is actually closing
        super.onDestroy();
        // DO NOT disconnect or power off here!
        // RFID is shared with DeviceNewActivity — powering off breaks it.

        // Only stop scanning (soft stop), don't kill hardware
        RFIDManager.getInstance().stopScanning("MainActivity");
    }

    @Override
    public boolean onMenuItemClick(MenuItem menuItem) {
        if (menuItem.getItemId() == R.id.menu_btn_export) {
            if (fg instanceof ReadFragment) {
                ((ReadFragment) fg).exportExcel();
            } else {
                Toast.makeText(this, getString(R.string.toast_export_clear), Toast.LENGTH_SHORT).show();
            }
        }
        else if (menuItem.getItemId() == R.id.menu_btn_about) {
            Intent intent = new Intent(this, AboutActivity.class);
            startActivity(intent);
        }
        return false;
    }
    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // Handle back press
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (System.currentTimeMillis() - exitTime > 2000) {
                Toast.makeText(this, getString(R.string.toast_exit), Toast.LENGTH_SHORT).show();
                exitTime = System.currentTimeMillis();
            } else {
                finish();
                return true;
            }
        }

        // 🔑 Handle hardware trigger keys globally
        if (keyCode == 305 || keyCode == 619 || keyCode == 621) {
            Fragment currentFragment = adapter.getItem(currentVisiblePage);
            if (currentFragment instanceof HardwareTriggerListener) {
                ((HardwareTriggerListener) currentFragment).onHardwareTriggerKeyDown(keyCode);
                return true; // Consume the event
            }
        }

        return super.onKeyDown(keyCode, event);
    }

    private void initPermission() {
        mPermissionList = new ArrayList<>();//清空没有通过的权限
        //逐个判断你要的权限是否已经通过
        for (int i = 0; i < permissions.length; i++) {
            if (ContextCompat.checkSelfPermission(this, permissions[i]) != PackageManager.PERMISSION_GRANTED) {
                mPermissionList.add(permissions[i]);//添加还未授予的权限
            }
        }
        //申请权限
        if (mPermissionList.size() > 0) {//有权限没有通过，需要申请
            ActivityCompat.requestPermissions(this, permissions, mRequestCode);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        boolean hasPermissionDismiss = false;//有权限没有通过
        if (mRequestCode == requestCode) {
            for (int i = 0; i < grantResults.length; i++) {
                if (grantResults[i] == -1) {
                    hasPermissionDismiss = true;
                }
            }
            //如果有权限没有被允许
            if (hasPermissionDismiss) {
                showPermissionDialog();//跳转到系统设置权限页面，或者直接关闭页面，不让他继续访问
            }
        }
    }

    /**
     * 不再提示权限时的展示对话框
     */
    private void showPermissionDialog() {
        if (mPermissionDialog == null) {
            mPermissionDialog = new AlertDialog.Builder(this)
                    .setMessage("Permission has been disabled, please enable it manually.")
                    .setPositiveButton("Ok", (dialog, which) -> cancelPermissionDialog())
                    .setNegativeButton("Cancel", (dialog, which) -> cancelPermissionDialog())
                    .create();
        }
        mPermissionDialog.show();
    }

    //关闭对话框
    private void cancelPermissionDialog() {
        mPermissionDialog.cancel();
    }
}