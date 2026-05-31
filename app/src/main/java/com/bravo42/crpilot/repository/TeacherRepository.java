package com.bravo42.crpilot.repository;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.bravo42.crpilot.api.ApiClient;
import com.bravo42.crpilot.api.ApiResponse;
import com.bravo42.crpilot.api.ApiService;
import com.bravo42.crpilot.model.Teacher;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TeacherRepository {
    private static List<Teacher> cachedTeachers = new ArrayList<>();

    private final ApiService apiService;
    private final MutableLiveData<List<Teacher>> teachersLiveData = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Teacher> teacherDetailsLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    public TeacherRepository(Context context) {
        this.apiService = ApiClient.getClient(context).create(ApiService.class);
        if (!cachedTeachers.isEmpty()) {
            teachersLiveData.setValue(new ArrayList<>(cachedTeachers));
        }
    }

    public LiveData<List<Teacher>> getTeachers() {
        return teachersLiveData;
    }

    public LiveData<Teacher> getTeacherDetails() {
        return teacherDetailsLiveData;
    }

    public LiveData<String> getErrorState() {
        return errorLiveData;
    }

    public void refreshTeachers() {
        apiService.getTeachers().enqueue(new Callback<ApiResponse<List<Teacher>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Teacher>>> call, Response<ApiResponse<List<Teacher>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess() && response.body().getData() != null) {
                    cachedTeachers = new ArrayList<>(response.body().getData());
                    teachersLiveData.postValue(new ArrayList<>(cachedTeachers));
                    errorLiveData.postValue(null);
                    return;
                }

                String message = response.body() != null && response.body().getMessage() != null
                        ? response.body().getMessage()
                        : "Failed to load teachers";
                errorLiveData.postValue(message);
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Teacher>>> call, Throwable t) {
                errorLiveData.postValue(t.getMessage() != null ? t.getMessage() : "Failed to load teachers");
            }
        });
    }

    public void refreshTeacherDetails(String teacherId) {
        apiService.getTeacher(teacherId).enqueue(new Callback<ApiResponse<Teacher>>() {
            @Override
            public void onResponse(Call<ApiResponse<Teacher>> call, Response<ApiResponse<Teacher>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess() && response.body().getData() != null) {
                    teacherDetailsLiveData.postValue(response.body().getData());
                    errorLiveData.postValue(null);
                    return;
                }

                String message = response.body() != null && response.body().getMessage() != null
                        ? response.body().getMessage()
                        : "Failed to load teacher profile";
                errorLiveData.postValue(message);
            }

            @Override
            public void onFailure(Call<ApiResponse<Teacher>> call, Throwable t) {
                errorLiveData.postValue(t.getMessage() != null ? t.getMessage() : "Failed to load teacher profile");
            }
        });
    }
}
