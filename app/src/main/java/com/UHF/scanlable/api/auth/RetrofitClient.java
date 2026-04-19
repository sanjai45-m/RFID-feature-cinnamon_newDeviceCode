//package com.zebra.rfid.api;
//
//import java.util.concurrent.TimeUnit;
//
//import okhttp3.OkHttpClient;
//import retrofit2.Retrofit;
//import retrofit2.converter.gson.GsonConverterFactory;
//
//public class RetrofitClient {
//    private static Retrofit retrofit;
////    private static final String BASE_URL = "https://aastraams.com/api/RFID/";
//    private static final String BASE_URL = "http://192.168.0.131:21882/api/RFID/";
//
//    public static Retrofit getRetrofitInstance(String token) {
//        if (retrofit == null) {
//            OkHttpClient okHttpClient = new OkHttpClient.Builder()
//                    .connectTimeout(240, TimeUnit.SECONDS)  // Connection timeout (Default is 10 seconds)
//                    .readTimeout(60, TimeUnit.SECONDS)     // Read timeout (Default is 10 seconds)
//                    .writeTimeout(60, TimeUnit.SECONDS)
//                    .addInterceptor(new AuthInterceptor(token))
//                    .followRedirects(true) // Enable redirects if needed
//                    .build();
//
//            retrofit = new Retrofit.Builder()
//                    .baseUrl(BASE_URL)
//                    .client(okHttpClient)
//                    .addConverterFactory(GsonConverterFactory.create())
//                    .build();
//        }
//        return retrofit;
//    }
//
//    public static Retrofit logingetRetrofitInstance() {
//        // Separate instance for login without the token
//        OkHttpClient okHttpClient = new OkHttpClient.Builder()
//                .followRedirects(true) // Handle redirects for login if necessary
//                .build();
//
//        return new Retrofit.Builder()
//                .baseUrl(BASE_URL)
//                .client(okHttpClient)
//                .addConverterFactory(GsonConverterFactory.create())
//                .build();
//    }
//}
//
//
//
//
//
package com.UHF.scanlable.api.auth;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {
    private static Retrofit retrofit;
    private static final String BASE_URL = "https://cinnamon.assetra.ai/api/RFID/";
//    private static final String BASE_URL = "https://ams.aastratech.com/api/RFID/";

//        private static final String BASE_URL = "http://192.168.1.37/api/RFID/";
//    private static final String BASE_URL = "http://192.168.0.5:21882/api/RFID/";

    public static Retrofit getRetrofitInstance(String authToken) {
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .connectTimeout(300, TimeUnit.SECONDS)
                .readTimeout(300, TimeUnit.SECONDS)
                .writeTimeout(120, TimeUnit.SECONDS)
                .addInterceptor(new AuthInterceptor(authToken))  // Add token interceptor
                .followRedirects(true)
                .build();

        return new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
    }

    public static Retrofit logingetRetrofitInstance() {
        // Separate instance for login without the token
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .followRedirects(true)
                .build();

        return new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
    }

    // Inner class to add token in Cookie header
    static class AuthInterceptor implements Interceptor {
        private String authToken;

        public AuthInterceptor(String authToken) {
            this.authToken = authToken;
        }

        @Override
        public Response intercept(Chain chain) throws IOException {
            Request originalRequest = chain.request();

            // Add AuthToken in Cookie header
            Request modifiedRequest = originalRequest.newBuilder()
                    .header("Cookie", "AuthToken=" + authToken)  // Send token as a cookie
                    .build();

            return chain.proceed(modifiedRequest);
        }
    }
}
