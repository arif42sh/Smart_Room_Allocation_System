package com.bravo42.crpilot.repository;

import android.content.Context;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.lifecycle.MutableLiveData;
import com.bravo42.crpilot.api.ApiClient;
import com.bravo42.crpilot.api.ApiResponse;
import com.bravo42.crpilot.api.ApiService;
import com.bravo42.crpilot.model.LoginRequest;
import com.bravo42.crpilot.model.User;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import org.json.JSONObject;
import java.util.HashMap;
import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AuthRepository {
    private static final String TAG = "AuthRepository";
    private final ApiService apiService;
    private final Context context;

    public AuthRepository(Context context) {
        this.context = context;
        apiService = ApiClient.getClient(context).create(ApiService.class);
    }

    public MutableLiveData<ApiResponse<User>> login(String email, String password) {
        MutableLiveData<ApiResponse<User>> loginData = new MutableLiveData<>();
        
        Log.d(TAG, "Attempting login to: " + ApiClient.getBaseUrl(context));

        apiService.login(new LoginRequest(email, password)).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<User>> call, @NonNull Response<ApiResponse<User>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    loginData.setValue(response.body());
                } else {
                    Log.e(TAG, "Login response failed. Code: " + response.code());
                    ApiResponse<User> error = new ApiResponse<>();
                    error.setMessage(readLoginErrorMessage(response));
                    loginData.setValue(error);
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<User>> call, @NonNull Throwable t) {
                Log.e(TAG, "Login request failed: " + t.getMessage(), t);
                ApiResponse<User> error = new ApiResponse<>();
                error.setMessage(buildNetworkErrorMessage(t));
                loginData.setValue(error);
            }
        });

        return loginData;
    }

    // Other methods...
    public MutableLiveData<ApiResponse<Void>> changePassword(String userId, String currentPassword, String newPassword) {
        MutableLiveData<ApiResponse<Void>> changeData = new MutableLiveData<>();
        Map<String, String> request = new HashMap<>();
        request.put("user_id", userId);
        request.put("current_password", currentPassword);
        request.put("new_password", newPassword);

        apiService.changePassword(request).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<Void>> call, @NonNull Response<ApiResponse<Void>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    changeData.setValue(response.body());
                } else {
                    ApiResponse<Void> error = new ApiResponse<>();
                    error.setMessage("Password change request failed");
                    changeData.setValue(error);
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<Void>> call, @NonNull Throwable t) {
                ApiResponse<Void> error = new ApiResponse<>();
                error.setMessage(buildNetworkErrorMessage(t));
                changeData.setValue(error);
            }
        });

        return changeData;
    }

    private String buildNetworkErrorMessage(Throwable throwable) {
        if (throwable instanceof SocketTimeoutException) {
            return "Connection timeout. The server is taking too long to respond.";
        } else if (throwable instanceof ConnectException) {
            return "Cannot reach the classroom server. Make sure the phone and server PC are on the same Wi-Fi or have correct Public URL: "
                    + ApiClient.getBaseUrl(context);
        }

        String rawMessage = throwable != null ? throwable.getMessage() : null;
        if (rawMessage == null || rawMessage.trim().isEmpty()) {
            return "Network request failed";
        }

        return rawMessage;
    }

    private String readLoginErrorMessage(Response<?> response) {
        try (ResponseBody errorBody = response.errorBody()) {
            if (errorBody == null) {
                return "Login request failed (Error Code: " + response.code() + ")";
            }

            String rawError = errorBody.string();
            JSONObject json = new JSONObject(rawError);
            String message = json.optString("message", "");
            return message.trim().isEmpty() ? "Login request failed (" + response.code() + ")" : message;
        } catch (Exception ignored) {
            return "Login request failed (" + response.code() + ")";
        }
    }
}
