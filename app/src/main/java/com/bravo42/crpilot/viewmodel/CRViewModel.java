package com.bravo42.crpilot.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.bravo42.crpilot.model.CR;
import com.bravo42.crpilot.repository.CRRepository;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class CRViewModel extends AndroidViewModel {
    private final CRRepository repository;
    private final MutableLiveData<String> actionState = new MutableLiveData<>();

    public CRViewModel(@NonNull Application application) {
        super(application);
        this.repository = new CRRepository(application);
    }

    public LiveData<List<CR>> getCrs() {
        return repository.getCrs();
    }

    public LiveData<CR> getCrDetails() {
        return repository.getCrDetails();
    }

    public LiveData<String> getErrorState() {
        return repository.getErrorState();
    }

    public LiveData<String> getActionState() {
        return actionState;
    }

    public void refreshCrs() {
        repository.refreshCrs();
    }

    public void refreshCrDetails(String crId) {
        repository.refreshCrDetails(crId);
    }

    public void updateCrDetails(String crId, CR cr) {
        repository.updateCrDetails(crId, cr, new CRRepository.CRActionCallback() {
            @Override
            public void onSuccess(String message) {
                actionState.postValue(message);
                refreshCrDetails(crId);
            }

            @Override
            public void onError(String message) {
                actionState.postValue(message);
            }
        });
    }

    public List<CR> filterCrs(List<CR> crs, String query, String dept, String level, String term) {
        if (crs == null) {
            return java.util.Collections.emptyList();
        }

        String normalizedQuery = query == null ? "" : query.toLowerCase(Locale.getDefault());
        return crs.stream()
                .filter(cr -> normalizedQuery.isEmpty()
                        || (cr.getName() != null && cr.getName().toLowerCase(Locale.getDefault()).contains(normalizedQuery))
                        || (cr.getPhone() != null && cr.getPhone().contains(normalizedQuery))
                        || (cr.getDepartment() != null && cr.getDepartment().toLowerCase(Locale.getDefault()).contains(normalizedQuery)))
                .filter(cr -> "All".equalsIgnoreCase(dept) || (cr.getDepartment() != null && cr.getDepartment().equalsIgnoreCase(dept)))
                .filter(cr -> "All".equalsIgnoreCase(level) || normalizeAcademicValue(cr.getLevel()).equals(level))
                .filter(cr -> "All".equalsIgnoreCase(term) || normalizeAcademicValue(cr.getTerm()).equals(term))
                .collect(Collectors.toList());
    }

    private String normalizeAcademicValue(String value) {
        if (value == null) {
            return "";
        }
        return value.replaceAll("[^0-9]", "");
    }
}
