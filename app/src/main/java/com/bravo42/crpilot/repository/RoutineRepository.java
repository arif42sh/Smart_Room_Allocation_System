package com.bravo42.crpilot.repository;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.bravo42.crpilot.api.ApiClient;
import com.bravo42.crpilot.api.ApiResponse;
import com.bravo42.crpilot.api.ApiService;
import com.bravo42.crpilot.model.RoutineItem;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RoutineRepository {
    private final ApiService apiService;
    private final MutableLiveData<List<RoutineItem>> routineLiveData = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    public RoutineRepository(Context context) {
        this.apiService = ApiClient.getClient(context).create(ApiService.class);
    }

    public LiveData<List<RoutineItem>> getRoutine() {
        return routineLiveData;
    }

    public LiveData<String> getErrorState() {
        return errorLiveData;
    }

    public void refreshRoutine(String roomId, String day) {
        apiService.getRoutine(roomId, day).enqueue(new Callback<ApiResponse<List<RoutineItem>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<RoutineItem>>> call, Response<ApiResponse<List<RoutineItem>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess() && response.body().getData() != null) {
                    routineLiveData.postValue(response.body().getData());
                    errorLiveData.postValue(null);
                    return;
                }

                String message = response.body() != null && response.body().getMessage() != null
                        ? response.body().getMessage()
                        : "Failed to load routine";
                errorLiveData.postValue(message);
            }

            @Override
            public void onFailure(Call<ApiResponse<List<RoutineItem>>> call, Throwable t) {
                errorLiveData.postValue(t.getMessage() != null ? t.getMessage() : "Failed to load routine");
            }
        });
    }
}
