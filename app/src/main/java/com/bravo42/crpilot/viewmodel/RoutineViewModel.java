package com.bravo42.crpilot.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.bravo42.crpilot.model.RoutineItem;
import com.bravo42.crpilot.repository.RoutineRepository;

import java.util.List;

public class RoutineViewModel extends AndroidViewModel {
    private final RoutineRepository repository;

    public RoutineViewModel(@NonNull Application application) {
        super(application);
        this.repository = new RoutineRepository(application);
    }

    public LiveData<List<RoutineItem>> getRoutine() {
        return repository.getRoutine();
    }

    public LiveData<String> getErrorState() {
        return repository.getErrorState();
    }

    public void refreshRoutine(String roomId, String day) {
        repository.refreshRoutine(roomId, day);
    }
}
