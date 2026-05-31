package com.bravo42.crpilot.repository;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.bravo42.crpilot.api.ApiClient;
import com.bravo42.crpilot.api.ApiResponse;
import com.bravo42.crpilot.api.ApiService;
import com.bravo42.crpilot.model.Booking;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BookingRepository {
    public interface BookingActionCallback {
        void onSuccess(String message);
        void onError(String message);
    }

    private final ApiService apiService;
    private final MutableLiveData<List<Booking>> userBookingsLiveData = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<Booking>> roomBookingsLiveData = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<Booking>> dateBookingsLiveData = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    public BookingRepository(Context context) {
        this.apiService = ApiClient.getClient(context).create(ApiService.class);
    }

    public LiveData<List<Booking>> getUserBookings() {
        return userBookingsLiveData;
    }

    public LiveData<List<Booking>> getRoomBookings() {
        return roomBookingsLiveData;
    }

    public LiveData<List<Booking>> getDateBookings() {
        return dateBookingsLiveData;
    }

    public LiveData<String> getErrorState() {
        return errorLiveData;
    }

    public void refreshUserBookings(String userId) {
        fetchBookings(userId, null, null, userBookingsLiveData);
    }

    public void refreshBookingsForRoomAndDate(String roomId, String date) {
        fetchBookings(null, roomId, date, roomBookingsLiveData);
    }

    public void refreshBookingsForDate(String date) {
        fetchBookings(null, null, date, dateBookingsLiveData);
    }

    public void createBooking(Booking booking, BookingActionCallback callback) {
        apiService.bookRoom(booking).enqueue(new Callback<ApiResponse<Map<String, Object>>>() {
            @Override
            public void onResponse(Call<ApiResponse<Map<String, Object>>> call, Response<ApiResponse<Map<String, Object>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    if (callback != null) {
                        callback.onSuccess(response.body().getMessage() != null
                                ? response.body().getMessage()
                                : "Booking created successfully");
                    }
                    return;
                }

                String message = response.body() != null && response.body().getMessage() != null
                        ? response.body().getMessage()
                        : "Failed to create booking";
                errorLiveData.postValue(message);
                if (callback != null) {
                    callback.onError(message);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Map<String, Object>>> call, Throwable t) {
                String message = t.getMessage() != null ? t.getMessage() : "Failed to create booking";
                errorLiveData.postValue(message);
                if (callback != null) {
                    callback.onError(message);
                }
            }
        });
    }

    public void cancelBooking(String bookingId, BookingActionCallback callback) {
        Map<String, String> request = new HashMap<>();
        request.put("status", "Cancelled");

        updateBookingStatus(bookingId, request, callback, "Booking cancelled successfully", "Failed to cancel booking");
    }

    public void completeBooking(String bookingId) {
        Map<String, String> request = new HashMap<>();
        request.put("status", "Completed");
        updateBookingStatus(bookingId, request, null, "Booking completed successfully", "Failed to complete booking");
    }

    private void updateBookingStatus(String bookingId, Map<String, String> request, BookingActionCallback callback, String successFallback, String errorFallback) {
        apiService.updateBookingStatus(bookingId, request).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    if (callback != null) {
                        callback.onSuccess(response.body().getMessage() != null
                                ? response.body().getMessage()
                                : successFallback);
                    }
                    return;
                }

                String message = response.body() != null && response.body().getMessage() != null
                        ? response.body().getMessage()
                        : errorFallback;
                if (callback != null) {
                    errorLiveData.postValue(message);
                    callback.onError(message);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                String message = t.getMessage() != null ? t.getMessage() : errorFallback;
                if (callback != null) {
                    errorLiveData.postValue(message);
                    callback.onError(message);
                }
            }
        });
    }

    private void fetchBookings(String userId, String roomId, String date, MutableLiveData<List<Booking>> target) {
        apiService.getBookings(userId, roomId, date).enqueue(new Callback<ApiResponse<List<Booking>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Booking>>> call, Response<ApiResponse<List<Booking>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess() && response.body().getData() != null) {
                    target.postValue(response.body().getData());
                    errorLiveData.postValue(null);
                    return;
                }

                String message = response.body() != null && response.body().getMessage() != null
                        ? response.body().getMessage()
                        : "Failed to load bookings";
                errorLiveData.postValue(message);
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Booking>>> call, Throwable t) {
                errorLiveData.postValue(t.getMessage() != null ? t.getMessage() : "Failed to load bookings");
            }
        });
    }
}
