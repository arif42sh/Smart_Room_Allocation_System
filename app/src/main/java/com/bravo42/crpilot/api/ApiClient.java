package com.bravo42.crpilot.api;

import android.content.Context;
import android.util.Log;
import com.bravo42.crpilot.BuildConfig;
import com.bravo42.crpilot.utils.SessionManager;
import java.util.concurrent.TimeUnit;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {
    private static final String TAG = "ApiClient";
    private static Retrofit retrofit = null;
    private static final String CUSTOM_API_URL_KEY = "custom_api_url";

    public static String getBaseUrl(Context context) {
        SessionManager sessionManager = new SessionManager(context);
        String savedUrl = sessionManager.getString(CUSTOM_API_URL_KEY, BuildConfig.API_BASE_URL).trim();

        if (savedUrl.isEmpty()) {
            savedUrl = BuildConfig.API_BASE_URL;
        }

        // Handle spaces and slashes
        savedUrl = savedUrl.replace(" ", "%20");
        if (!savedUrl.startsWith("http://") && !savedUrl.startsWith("https://")) {
            savedUrl = "http://" + savedUrl;
        }
        if (!savedUrl.endsWith("/")) {
            savedUrl += "/";
        }
        
        return savedUrl;
    }

    public static Retrofit getClient(Context context) {
        String baseUrl = getBaseUrl(context);

        if (retrofit != null && !retrofit.baseUrl().toString().equals(baseUrl)) {
            retrofit = null;
        }

        if (retrofit == null) {
            OkHttpClient okHttpClient = new OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .addInterceptor(chain -> {
                        Request request = chain.request();
                        Log.d(TAG, "Sending request to: " + request.url());
                        return chain.proceed(request);
                    })
                    .retryOnConnectionFailure(true)
                    .build();

            try {
                retrofit = new Retrofit.Builder()
                        .baseUrl(baseUrl)
                        .client(okHttpClient)
                        .addConverterFactory(GsonConverterFactory.create())
                        .build();
                Log.d(TAG, "Retrofit initialized with: " + baseUrl);
            } catch (Exception e) {
                Log.e(TAG, "Initialization error: " + e.getMessage());
                // Fallback to default
                retrofit = new Retrofit.Builder()
                        .baseUrl(BuildConfig.API_BASE_URL.replace(" ", "%20"))
                        .client(okHttpClient)
                        .addConverterFactory(GsonConverterFactory.create())
                        .build();
            }
        }
        return retrofit;
    }
}
