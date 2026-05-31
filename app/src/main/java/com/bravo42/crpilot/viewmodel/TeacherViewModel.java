package com.bravo42.crpilot.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.bravo42.crpilot.model.Teacher;
import com.bravo42.crpilot.repository.TeacherRepository;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class TeacherViewModel extends AndroidViewModel {
    private final TeacherRepository repository;

    public TeacherViewModel(@NonNull Application application) {
        super(application);
        this.repository = new TeacherRepository(application);
    }

    public LiveData<List<Teacher>> getTeachers() {
        return repository.getTeachers();
    }

    public LiveData<Teacher> getTeacherDetails() {
        return repository.getTeacherDetails();
    }

    public LiveData<String> getErrorState() {
        return repository.getErrorState();
    }

    public void refreshTeachers() {
        repository.refreshTeachers();
    }

    public void refreshTeacherDetails(String teacherId) {
        repository.refreshTeacherDetails(teacherId);
    }

    public List<Teacher> filterTeachers(List<Teacher> teachers, String query, String department) {
        if (teachers == null) {
            return java.util.Collections.emptyList();
        }

        String normalizedQuery = query == null ? "" : query.toLowerCase(Locale.getDefault());
        boolean allDepartments = department == null || department.equalsIgnoreCase("All Departments");

        return teachers.stream()
                .filter(teacher -> allDepartments || (teacher.getDepartment() != null && teacher.getDepartment().equalsIgnoreCase(department)))
                .filter(teacher -> normalizedQuery.isEmpty()
                        || (teacher.getName() != null && teacher.getName().toLowerCase(Locale.getDefault()).contains(normalizedQuery))
                        || (teacher.getInitials() != null && teacher.getInitials().toLowerCase(Locale.getDefault()).contains(normalizedQuery)))
                .collect(Collectors.toList());
    }
}
