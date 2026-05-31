package com.bravo42.crpilot.repository;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.bravo42.crpilot.api.ApiClient;
import com.bravo42.crpilot.api.ApiResponse;
import com.bravo42.crpilot.api.ApiService;
import com.bravo42.crpilot.model.Notification;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NotificationRepository {
    private final ApiService apiService;
    private final MutableLiveData<List<Notification>> notificationsLiveData = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    public NotificationRepository(Context context) {
        this.apiService = ApiClient.getClient(context).create(ApiService.class);
    }

    public LiveData<List<Notification>> getNotifications() {
        return notificationsLiveData;
    }

    public LiveData<String> getErrorState() {
        return errorLiveData;
    }

    public void refreshNotifications(String userId) {
        apiService.getNotifications(userId).enqueue(new Callback<ApiResponse<List<Notification>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Notification>>> call, Response<ApiResponse<List<Notification>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess() && response.body().getData() != null) {
                    notificationsLiveData.postValue(response.body().getData());
                    errorLiveData.postValue(null);
                    return;
                }

                String message = response.body() != null && response.body().getMessage() != null
                        ? response.body().getMessage()
                        : "Failed to load notifications";
                errorLiveData.postValue(message);
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Notification>>> call, Throwable t) {
                errorLiveData.postValue(t.getMessage() != null ? t.getMessage() : "Failed to load notifications");
            }
        });
    }
}
