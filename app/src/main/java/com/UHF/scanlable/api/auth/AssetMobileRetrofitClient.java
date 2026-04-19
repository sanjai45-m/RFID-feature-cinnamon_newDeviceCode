package com.UHF.scanlable.api.auth;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class AssetMobileRetrofitClient {
    private static Retrofit retrofit;
    private static final String BASE_URL2 = "https://cinnamon.assetra.ai/api/";

    public static Retrofit getRetrofitInstance(String authToken) {
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .connectTimeout(300, TimeUnit.SECONDS)
                .readTimeout(300, TimeUnit.SECONDS)
                .writeTimeout(120, TimeUnit.SECONDS)
                .addInterceptor(new AuthInterceptor(authToken))
                .followRedirects(true)
                .build();

        return new Retrofit.Builder()
                .baseUrl(BASE_URL2)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
    }

    static class AuthInterceptor implements okhttp3.Interceptor {
        private String authToken;

        public AuthInterceptor(String authToken) {
            this.authToken = authToken;
        }

        @Override
        public okhttp3.Response intercept(Chain chain) throws java.io.IOException {
            okhttp3.Request originalRequest = chain.request();

            // Add AuthToken in Cookie header
            okhttp3.Request modifiedRequest = originalRequest.newBuilder()
                    .header("Cookie", "AuthToken=" + authToken)
                    .build();

            return chain.proceed(modifiedRequest);
        }
    }
}