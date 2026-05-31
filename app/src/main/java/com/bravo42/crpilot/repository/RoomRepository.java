package com.bravo42.crpilot.repository;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.bravo42.crpilot.api.ApiClient;
import com.bravo42.crpilot.api.ApiResponse;
import com.bravo42.crpilot.api.ApiService;
import com.bravo42.crpilot.model.Room;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RoomRepository {
    private static final long CACHE_WINDOW_MS = 45_000L;
    private static List<Room> cachedRooms = new ArrayList<>();
    private static long lastRoomsFetchAt = 0L;

    private final ApiService apiService;
    private final MutableLiveData<List<Room>> roomsLiveData = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Boolean> loadingLiveData = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    public RoomRepository(Context context) {
        this.apiService = ApiClient.getClient(context).create(ApiService.class);
        if (!cachedRooms.isEmpty()) {
            roomsLiveData.setValue(new ArrayList<>(cachedRooms));
        }
    }

    public LiveData<List<Room>> getRooms() {
        return roomsLiveData;
    }

    public LiveData<Boolean> getLoadingState() {
        return loadingLiveData;
    }

    public LiveData<String> getErrorState() {
        return errorLiveData;
    }

    public void refreshRooms() {
        long now = System.currentTimeMillis();
        if (!cachedRooms.isEmpty() && now - lastRoomsFetchAt < CACHE_WINDOW_MS) {
            roomsLiveData.postValue(new ArrayList<>(cachedRooms));
            loadingLiveData.postValue(false);
            return;
        }
        loadingLiveData.postValue(true);
        apiService.getRooms().enqueue(new Callback<ApiResponse<List<Room>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Room>>> call, Response<ApiResponse<List<Room>>> response) {
                loadingLiveData.postValue(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess() && response.body().getData() != null) {
                    cachedRooms = new ArrayList<>(response.body().getData());
                    lastRoomsFetchAt = System.currentTimeMillis();
                    roomsLiveData.postValue(new ArrayList<>(cachedRooms));
                    errorLiveData.postValue(null);
                    return;
                }

                String message = response.body() != null && response.body().getMessage() != null
                        ? response.body().getMessage()
                        : "Failed to load rooms";
                errorLiveData.postValue(message);
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Room>>> call, Throwable t) {
                loadingLiveData.postValue(false);
                errorLiveData.postValue(t.getMessage() != null ? t.getMessage() : "Failed to load rooms");
            }
        });
    }
}
