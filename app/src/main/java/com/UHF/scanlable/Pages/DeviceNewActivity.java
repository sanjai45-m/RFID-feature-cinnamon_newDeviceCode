    package com.UHF.scanlable.Pages;


    import android.annotation.SuppressLint;
    import android.content.Context;
    import android.content.DialogInterface;
    import android.content.Intent;
    import android.content.SharedPreferences;
    import android.graphics.PorterDuff;
    import android.graphics.drawable.Drawable;
    import android.net.ConnectivityManager;
    import android.net.Network;
    import android.net.NetworkCapabilities;
    import android.net.NetworkInfo;
    import android.net.NetworkRequest;
    import android.os.Build;
    import android.os.Bundle;
    import android.util.Log;
    import android.view.Menu;
    import android.view.MenuItem;
    import android.view.SubMenu;
    import android.view.View;
    import android.widget.Button;
    import android.widget.ImageView;
    import android.widget.TextView;
    import android.widget.Toast;

    import androidx.annotation.NonNull;
    import androidx.appcompat.app.AlertDialog;
    import androidx.appcompat.app.AppCompatActivity;
    import androidx.appcompat.widget.Toolbar;
    import androidx.core.content.ContextCompat;
    import androidx.drawerlayout.widget.DrawerLayout;
    import androidx.fragment.app.Fragment;
    import androidx.fragment.app.FragmentTransaction;


    import com.UHF.scanlable.Pages.area.AreaFragment;
    import com.UHF.scanlable.MainActivity;
    import com.UHF.scanlable.R;
    import com.UHF.scanlable.Reader;
    import com.UHF.scanlable.fragment.ReadFragment;
    import com.google.android.material.bottomnavigation.BottomNavigationView;
    import com.google.android.material.navigation.NavigationView;
    import com.UHF.scanlable.Login.LoginRfid;
    import com.lckj.lcrrgxmodule.factory.LcModule;

    import java.io.File;

    public class DeviceNewActivity extends AppCompatActivity {

        private static final String KEY_DISPLAY_NAME = "displayName";
        private static final String KEY_USERNAME = "username";
        private DrawerLayout drawerLayout;
        private NavigationView navigationView;
        private Toolbar toolbar;
        private TextView connectionStatusText;
        private ImageView connectionStatusDot;
        private ConnectivityManager.NetworkCallback networkCallback;
        private BottomNavigationView bottomNavigationView;
        private TextView toolbarTitle;
        private ImageView menuIcon , notificationIcon;
        private boolean isRfidConnected = false; // Add this field
        private Button connectButton; // Declare connectButton as a field
        private static final String SHARED_PREFS_NAME = "MyPrefs";

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_device_new);

            connectionStatusDot = findViewById(R.id.connection_status_dot);
            connectionStatusText = findViewById(R.id.connection_status_text); // 👈 Add this
            // Initial check
            updateConnectionStatus();

            // Listen for network changes
            setupNetworkCallback();
            initializeViews();
            setupToolbar();
            setupNavigationDrawer();
            setupBottomNavigation();
            NavigationView navigationView = findViewById(R.id.nav_view);
            View footerView = navigationView.inflateHeaderView(R.layout.drawer_footer);

            connectButton = footerView.findViewById(R.id.btn_connect); // Initialize the field

    // Set initial text based on stored state or default
            updateRfidConnectionButton();

            connectButton.setOnClickListener(v -> {
                if (isRfidConnected) {
                    new AlertDialog.Builder(this)
                            .setTitle("Confirm Disconnect")
                            .setMessage("Are you sure you want to disconnect from RFID?")
                            .setPositiveButton("Disconnect", (dialog, which) -> disconnectRfid())
                            .setNegativeButton("Cancel", null)
                            .show();

                } else {
                    connectRfid();
                }
            });
            checkInitialRfidConnection();
            // Load Area fragment by default
            loadFragment(new AreaFragment());
            toolbarTitle.setText("Area");

            // ✅ Delay selection to ensure it works
            bottomNavigationView.post(new Runnable() {
                @Override
                public void run() {
                    bottomNavigationView.setSelectedItemId(R.id.nav_area);
                }
            });
        }

        private void checkInitialRfidConnection() {
            SharedPreferences prefs = getSharedPreferences("RFID_PREFS", MODE_PRIVATE);
            boolean wasConnected = prefs.getBoolean("rfid_connected", false);

            if (wasConnected && Reader.rrlib != null) {
                isRfidConnected = true;
            } else {
                isRfidConnected = false;
                Reader.rrlib = null; // Reset if needed
            }
            updateRfidConnectionButton();
        }
        private void connectRfid() {
            try {
                // Initialize rrlib if not already done
                if (Reader.rrlib == null) {
                    Reader.rrlib = new LcModule(this).createProduct();
                }

                int res;
                String port = "/dev/ttyS3"; // Default
                int baud = 115200;

                if (Build.VERSION.SDK_INT == Build.VERSION_CODES.P) {
                    port = "/dev/ttyS2";
                    res = Reader.rrlib.Connect(port, baud);
                    if (res == 48) { // Port busy or wrong baud
                        port = "/dev/ttyS3";
                        baud = 57600;
                        res = Reader.rrlib.Connect(port, baud);
                    }
                } else {
                    res = Reader.rrlib.Connect(port, baud);
                    if (res == 48) {
                        baud = 57600;
                        res = Reader.rrlib.Connect(port, baud);
                    }
                }

                if (res == 0) {
                    isRfidConnected = true;
                    Toast.makeText(this, "RFID Connected", Toast.LENGTH_SHORT).show();
                } else {
                    isRfidConnected = false;
                    Toast.makeText(this, "RFID Connect Failed: " + res, Toast.LENGTH_SHORT).show();
                }

            } catch (Exception e) {
                Log.e("RFID", "Connection error", e);
                isRfidConnected = false;
                Toast.makeText(this, "RFID Connection Error", Toast.LENGTH_SHORT).show();
            } finally {
                updateRfidConnectionButton(); // Refresh UI
            }
        }
        private void updateRfidConnectionButton() {
            if (isRfidConnected) {
                connectButton.setText("Connected"); // Show "Connected" when actually connected
                connectButton.setBackgroundColor(ContextCompat.getColor(this, R.color.green)); // Green for connected
            } else {
                connectButton.setText("Disconnected"); // Show "Disconnected" when not connected
                connectButton.setBackgroundColor(ContextCompat.getColor(this, R.color.red4)); // Red for disconnected
            }
        }
        private void disconnectRfid() {
            try {
                if (Reader.rrlib != null) {
                    Reader.rrlib.DisConnect(); // Fixed: Remove capital 'C' - should be Disconnect()
                    isRfidConnected = false;
                    Toast.makeText(this, "RFID Disconnected", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Log.e("RFID", "Disconnection error", e);
                Toast.makeText(this, "Disconnection Error", Toast.LENGTH_SHORT).show();
            } finally {
                updateRfidConnectionButton();
            }
        }
        private void setupNetworkCallback() {
            ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            if (connectivityManager == null) return;

            networkCallback = new ConnectivityManager.NetworkCallback() {
                @Override
                public void onAvailable(@NonNull Network network) {
                    updateConnectionStatus();
                }

                public void onLost(@NonNull Network network) {
                    updateConnectionStatus();
                }
            };

            NetworkRequest request = new NetworkRequest.Builder()
                    .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    .build();

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                connectivityManager.registerDefaultNetworkCallback(networkCallback);
            } else {
                connectivityManager.registerNetworkCallback(request, networkCallback);
            }
        }

        private void updateConnectionStatus() {
            boolean isConnected = isNetworkAvailableAndValid();
            boolean isNetworkAvailable = isNetworkAvailableButNoInternet();

            runOnUiThread(() -> {
                if (isConnected) {
                    connectionStatusDot.setImageResource(R.drawable.wifi_circle_green);
                    connectionStatusText.setText("Connected");
                    connectionStatusText.setTextColor(getResources().getColor(android.R.color.white));
                } else if (isNetworkAvailable) {
                    connectionStatusDot.setImageResource(R.drawable.wifi_circle_yellow);
                    connectionStatusText.setText("Weak");
                    connectionStatusText.setTextColor(getResources().getColor(android.R.color.white));
                } else {
                    connectionStatusDot.setImageResource(R.drawable.wifi_circle_red);
                    connectionStatusText.setText("No Connection");
                    connectionStatusText.setTextColor(getResources().getColor(android.R.color.white));
                }
            });
        }

        private boolean isNetworkAvailableAndValid() {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return false;

            NetworkCapabilities capabilities = null;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                capabilities = cm.getNetworkCapabilities(cm.getActiveNetwork());
            }
            if (capabilities == null) return false;

            boolean hasInternet = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
            boolean hasValidated = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);

            return hasInternet && hasValidated;
        }

        private boolean isNetworkAvailableButNoInternet() {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return false;

            NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
            return activeNetwork != null && activeNetwork.isConnected();
            // But not validated → likely captive portal or no real internet
        }
        private void initializeViews() {
            drawerLayout = findViewById(R.id.drawer_layout);
            navigationView = findViewById(R.id.nav_view);
            toolbar = findViewById(R.id.toolbar);
            bottomNavigationView = findViewById(R.id.bottom_navigation);
            toolbarTitle = findViewById(R.id.toolbar_title);
            menuIcon = findViewById(R.id.menu_icon);
            notificationIcon = findViewById(R.id.notification_icon);
        }
        @Override
        protected void onDestroy() {
            super.onDestroy();
            if (networkCallback != null) {
                ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
                if (cm != null) {
                    cm.unregisterNetworkCallback(networkCallback);
                }
            }
        }
        private void setupToolbar() {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayShowTitleEnabled(false);
            }

            // Menu button click listener
            menuIcon.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (drawerLayout.isDrawerOpen(navigationView)) {
                        drawerLayout.closeDrawer(navigationView);
                    } else {
                        drawerLayout.openDrawer(navigationView);
                    }
                }
            });
            notificationIcon.setOnClickListener(v -> {
                // ✅ Allow opening MainActivity even if RFID is not connected
                Intent intent = new Intent(DeviceNewActivity.this, MainActivity.class);
                startActivity(intent);
            });
        }

        private void setupNavigationDrawer() {
            // Set up the header view if you want to access its elements
            View headerView = navigationView.getHeaderView(0);
            TextView userName = headerView.findViewById(R.id.user_name);
            TextView userEmail = headerView.findViewById(R.id.user_email);

            // Set user data if available
            SharedPreferences prefs = getSharedPreferences(SHARED_PREFS_NAME, Context.MODE_PRIVATE);
            String displayName = prefs.getString(KEY_DISPLAY_NAME, "User");
            userName.setText("Welcome " + displayName);

            // Set individual icon colors programmatically
            setIndividualIconColors();

            navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
                @Override
                public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                    int id = item.getItemId();

                    // Clear previous selections
                    Menu menu = navigationView.getMenu();
                    for (int i = 0; i < menu.size(); i++) {
                        MenuItem menuItem = menu.getItem(i);
                        if (menuItem.hasSubMenu()) {
                            SubMenu subMenu = menuItem.getSubMenu();
                            for (int j = 0; j < subMenu.size(); j++) {
                                subMenu.getItem(j).setChecked(false);
                            }
                        } else {
                            menuItem.setChecked(false);
                        }
                    }

                    // Set current item as checked
                    item.setChecked(true);

                    if (id == R.id.nav_profile) {
                        loadFragment(new AreaFragment());
                        toolbarTitle.setText("Area");
                        bottomNavigationView.setSelectedItemId(R.id.nav_area);
                    } else if (id == R.id.nav_about) {
                        clearAppCache();
                    } else if (id == R.id.nav_help) {
                        Intent intent = new Intent(DeviceNewActivity.this, AboutOur.class);
                        startActivity(intent);
                    } else if (id == R.id.settings) {
                        if (isRfidConnected && Reader.rrlib != null) {
                            Intent intent = new Intent(DeviceNewActivity.this, MainActivity.class);
                            startActivity(intent);
                        } else {
                            Toast.makeText(DeviceNewActivity.this, "RFID not connected", Toast.LENGTH_SHORT).show();
                        }
                    } else if (id == R.id.nav_logout) {
                        logoutUser();
                    }

                    drawerLayout.closeDrawer(navigationView);
                    return true;
                }
            });
        }

        private void setIndividualIconColors() {
            Menu menu = navigationView.getMenu();

            // Home - Red
            MenuItem homeItem = menu.findItem(R.id.nav_profile);
            if (homeItem != null) {
                Drawable homeIcon = homeItem.getIcon();
                if (homeIcon != null) {
                    homeIcon.setColorFilter(ContextCompat.getColor(this, R.color.home_color), PorterDuff.Mode.SRC_IN);
                }
            }

            // Clear Cache - Teal
            MenuItem clearCacheItem = menu.findItem(R.id.nav_about);
            if (clearCacheItem != null) {
                Drawable clearCacheIcon = clearCacheItem.getIcon();
                if (clearCacheIcon != null) {
                    clearCacheIcon.setColorFilter(ContextCompat.getColor(this, R.color.clear_cache_color), PorterDuff.Mode.SRC_IN);
                }
            }

            // Settings - Blue
            MenuItem settingsItem = menu.findItem(R.id.settings);
            if (settingsItem != null) {
                Drawable settingsIcon = settingsItem.getIcon();
                if (settingsIcon != null) {
                    settingsIcon.setColorFilter(ContextCompat.getColor(this, R.color.settings_color), PorterDuff.Mode.SRC_IN);
                }
            }

            // Help - Light Salmon
            MenuItem helpItem = menu.findItem(R.id.nav_help);
            if (helpItem != null) {
                Drawable helpIcon = helpItem.getIcon();
                if (helpIcon != null) {
                    helpIcon.setColorFilter(ContextCompat.getColor(this, R.color.help_color), PorterDuff.Mode.SRC_IN);
                }
            }

            // Logout - Bright Red
            MenuItem logoutItem = menu.findItem(R.id.nav_logout);
            if (logoutItem != null) {
                Drawable logoutIcon = logoutItem.getIcon();
                if (logoutIcon != null) {
                    logoutIcon.setColorFilter(ContextCompat.getColor(this, R.color.logout_color), PorterDuff.Mode.SRC_IN);
                }
            }
        }
        private void clearAppCache() {
            try {
                // Delete cache directory
                File cacheDir = getCacheDir();
                deleteDir(cacheDir);

                // Optional: Also delete external cache (if used)
                File externalCacheDir = getExternalCacheDir();
                if (externalCacheDir != null) {
                    deleteDir(externalCacheDir);
                }

                Toast.makeText(this, "Cache cleared successfully", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, "Failed to clear cache", Toast.LENGTH_SHORT).show();
                e.printStackTrace();
            }
        }

        private boolean deleteDir(File dir) {
            if (dir != null && dir.isDirectory()) {
                String[] children = dir.list();
                if (children != null) {
                    for (String child : children) {
                        boolean success = deleteDir(new File(dir, child));
                        if (!success) {
                            return false;
                        }
                    }
                }
            }
            return dir != null && dir.delete();
        }

        private void setupBottomNavigation() {
            bottomNavigationView.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {
                @SuppressLint("SetTextI18n")
                @Override
                public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                    int id = item.getItemId();

                    if (id == R.id.nav_home) {
                        loadFragment(new HomeFragment());
                        toolbarTitle.setText("Home");
                        return true;
                    } else
                        if (id == R.id.nav_area) {
                        loadFragment(new AreaFragment());
                        toolbarTitle.setText("Area");
                        return true;
                    } else if (id == R.id.nav_settings) {
                        loadFragment(new SettingsFragment());
                        toolbarTitle.setText("Settings");
                        return true;
                    }
                    return false;
                }
            });
        }

        private void loadFragment(Fragment fragment) {
            FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
            transaction.replace(R.id.fragment_container, fragment);
            transaction.commit();
        }

        private void logoutUser() {
            // Clear shared preferences
            SharedPreferences sharedPreferences = getSharedPreferences(SHARED_PREFS_NAME, MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putBoolean("isLoggedIn", false);
            editor.remove("username");
            editor.remove("password");
            editor.apply();

            // Redirect to login
            Intent intent = new Intent(DeviceNewActivity.this, LoginRfid.class);
            startActivity(intent);
            finish();
        }

        @Override
        public void onBackPressed() {
            if (drawerLayout.isDrawerOpen(navigationView)) {
                drawerLayout.closeDrawer(navigationView);
            } else {
                super.onBackPressed();
            }
        }
    }