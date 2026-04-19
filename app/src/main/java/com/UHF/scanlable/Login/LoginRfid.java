package com.UHF.scanlable.Login;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Rect;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;


import com.UHF.scanlable.Allvalues;
import com.UHF.scanlable.Connect232;
import com.UHF.scanlable.api.login.LoginRequest;
import com.UHF.scanlable.api.login.LoginResponse;
import com.UHF.scanlable.utils.ProgressDialogUtil;
import com.UHF.scanlable.LoggerDevice;
import com.UHF.scanlable.R;
import com.UHF.scanlable.api.ApiService;
import com.UHF.scanlable.api.auth.RetrofitClient;

import okhttp3.Headers;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginRfid extends AppCompatActivity {
    EditText mobileno, password;
    Button submit;

    private static final String SHARED_PREFS_NAME = "MyPrefs";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_PASSWORD = "password"; // Storing password is not recommended
    private static final String KEY_DISPLAY_NAME = "displayName";
    private boolean isPasswordVisible = false;

//    private static final String BASE_URL = "https://amsdemo.aastratech.com/";
@Override
public boolean dispatchTouchEvent(MotionEvent ev) {
    if (ev.getAction() == MotionEvent.ACTION_DOWN) {
        View v = getCurrentFocus();
        if (v instanceof EditText) {
            Rect outRect = new Rect();
            v.getGlobalVisibleRect(outRect);
            if (!outRect.contains((int) ev.getRawX(), (int) ev.getRawY())) {
                v.clearFocus();

                // Hide keyboard
                InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) {
                    imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
                }
            }
        }
    }
    return super.dispatchTouchEvent(ev);
}

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_rfid);
        isUserLoggedIn();
        // Hide the ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        mobileno = findViewById(R.id.mobileno);
        password = findViewById(R.id.password);

        submit = findViewById(R.id.submit);
        password.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.baseline_remove_red_eye_24, 0);

        submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                login(mobileno.getText().toString(), password.getText().toString());

            }
        }
        );

        password.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                final int DRAWABLE_RIGHT = 2;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    if (event.getRawX() >= (password.getRight() - password.getCompoundDrawables()[DRAWABLE_RIGHT].getBounds().width())) {
                        if (isPasswordVisible) {
                            // Hide password
                            password.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                            password.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.baseline_remove_red_eye_24, 0);
                        } else {
                            // Show password
                            password.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                            password.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.hidevisible, 0);
                        }
                        isPasswordVisible = !isPasswordVisible;
                        password.setSelection(password.getText().length());
                        return true;
                    }
                }
                return false;
            }
        });
    }

    private void isUserLoggedIn() {
        SharedPreferences sharedPreferences = getSharedPreferences(SHARED_PREFS_NAME, Context.MODE_PRIVATE);
        String username =sharedPreferences.getString(KEY_USERNAME, "");
        String password =sharedPreferences.getString(KEY_PASSWORD, "");
        if(!username.isEmpty() && !password.isEmpty()  ){
            login(username,password);
        }

    }
    void login(String mobileno, String password) {
        ApiService apiService = RetrofitClient.logingetRetrofitInstance().create(ApiService.class);

        // Call the API

        ProgressDialogUtil.showProgress(this, "Loading...");
         LoginRequest loginRequest = new LoginRequest(mobileno, password);

        apiService.login(loginRequest).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful()) {
                    ProgressDialogUtil.hideProgress();
                    LoginResponse loginResponse = response.body();
                    if (loginResponse != null) {
                        String displayName = loginResponse.getSuccess().getUserName(); // 👈 ADD THIS

                        saveLoginState(mobileno,password,displayName);

                        Headers value=response.headers();

//                        for (String name : value.names()) {
//                            String headerValue = value.get(name);
//                            Log.d("tag", name + ": " + headerValue);
//                        }


                        Allvalues.Token = response.headers().get("Set-Cookie");
                        for(String cookie:Allvalues.Token.split(";")){
                            if(cookie.trim().startsWith("AuthToken=")){
                                Allvalues.Token=cookie.trim().substring(10);
                                break;
                            }
                        }
                        Log.d("token",Allvalues.Token);

                        Allvalues.usermobileno = mobileno;
                        Allvalues.Usertype = loginResponse.getSuccess().getUserType().getRole();
                        Intent intent = new Intent(LoginRfid.this, Connect232.class);
                        startActivity(intent);
                        Toast.makeText(LoginRfid.this, "URL: " + call.request().url().toString(), Toast.LENGTH_LONG).show();

                        finish(); // Optional: prevent going back to login
                        Log.d("LoginSuccess", "User ID: " + loginResponse.getSuccess().getUserId());
                        // Inside your Activity or Application class
                        LoggerDevice.writeLog(LoginRfid.this,  "Response : " + response);

                        LoggerDevice.writeLog(LoginRfid.this, "User ID: " + loginResponse.getSuccess().getUserId());

                    }
                } else {
                    ProgressDialogUtil.hideProgress();
                    Toast.makeText(getApplicationContext(), "Login Failed", Toast.LENGTH_SHORT).show();
                    Log.e("LoginError", "Response code: " + response.code());
                    LoggerDevice.writeLog(LoginRfid.this,  "Response : " + response);

                    LoggerDevice.writeLog(LoginRfid.this,  "Response code: " + response.code());

                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                ProgressDialogUtil.hideProgress();
                Toast.makeText(getApplicationContext(), "Login Failed", Toast.LENGTH_SHORT).show();
                Log.e("LoginFailure", "Error: " + t.getMessage());
            }
        });
    }
    private void saveLoginState(String username, String password,String displayName) {
        SharedPreferences sharedPreferences = getSharedPreferences(SHARED_PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putString(KEY_USERNAME, username);
        editor.putString(KEY_PASSWORD, password); // Not recommended to store passwords
        editor.putString(KEY_DISPLAY_NAME, displayName); // 👈 NEW

        editor.apply();
    }
}

