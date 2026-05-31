package com.bravo42.crpilot.repository;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.bravo42.crpilot.api.ApiClient;
import com.bravo42.crpilot.api.ApiResponse;
import com.bravo42.crpilot.api.ApiService;
import com.bravo42.crpilot.model.CR;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CRRepository {
    private static final long CACHE_WINDOW_MS = 45_000L;
    private static List<CR> cachedCrs = new ArrayList<>();
    private static long lastCrsFetchAt = 0L;

    public interface CRActionCallback {
        void onSuccess(String message);
        void onError(String message);
    }

    private final ApiService apiService;
    private final MutableLiveData<List<CR>> crsLiveData = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<CR> crDetailsLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    public CRRepository(Context context) {
        this.apiService = ApiClient.getClient(context).create(ApiService.class);
        if (!cachedCrs.isEmpty()) {
            crsLiveData.setValue(new ArrayList<>(cachedCrs));
        }
    }

    public LiveData<List<CR>> getCrs() {
        return crsLiveData;
    }

    public LiveData<CR> getCrDetails() {
        return crDetailsLiveData;
    }

    public LiveData<String> getErrorState() {
        return errorLiveData;
    }

    public void refreshCrs() {
        long now = System.currentTimeMillis();
        if (!cachedCrs.isEmpty() && now - lastCrsFetchAt < CACHE_WINDOW_MS) {
            crsLiveData.postValue(new ArrayList<>(cachedCrs));
            return;
        }
        apiService.getCRs().enqueue(new Callback<ApiResponse<List<CR>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<CR>>> call, Response<ApiResponse<List<CR>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess() && response.body().getData() != null) {
                    cachedCrs = new ArrayList<>(response.body().getData());
                    lastCrsFetchAt = System.currentTimeMillis();
                    crsLiveData.postValue(new ArrayList<>(cachedCrs));
                    errorLiveData.postValue(null);
                    return;
                }
                errorLiveData.postValue(response.body() != null ? response.body().getMessage() : "Failed to load CR directory");
            }

            @Override
            public void onFailure(Call<ApiResponse<List<CR>>> call, Throwable t) {
                errorLiveData.postValue(t.getMessage() != null ? t.getMessage() : "Failed to load CR directory");
            }
        });
    }

    public void refreshCrDetails(String crId) {
        apiService.getCR(crId).enqueue(new Callback<ApiResponse<CR>>() {
            @Override
            public void onResponse(Call<ApiResponse<CR>> call, Response<ApiResponse<CR>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess() && response.body().getData() != null) {
                    crDetailsLiveData.postValue(response.body().getData());
                    errorLiveData.postValue(null);
                    return;
                }
                errorLiveData.postValue(response.body() != null ? response.body().getMessage() : "Failed to load CR profile");
            }

            @Override
            public void onFailure(Call<ApiResponse<CR>> call, Throwable t) {
                errorLiveData.postValue(t.getMessage() != null ? t.getMessage() : "Failed to load CR profile");
            }
        });
    }

    public void updateCrDetails(String crId, CR cr, CRActionCallback callback) {
        apiService.updateCR(crId, cr).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    errorLiveData.postValue(null);
                    if (callback != null) {
                        callback.onSuccess(response.body().getMessage() != null
                                ? response.body().getMessage()
                                : "Profile updated successfully");
                    }
                    return;
                }

                String message = response.body() != null && response.body().getMessage() != null
                        ? response.body().getMessage()
                        : "Failed to update profile";
                errorLiveData.postValue(message);
                if (callback != null) {
                    callback.onError(message);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                String message = t.getMessage() != null ? t.getMessage() : "Failed to update profile";
                errorLiveData.postValue(message);
                if (callback != null) {
                    callback.onError(message);
                }
            }
        });
    }
}
