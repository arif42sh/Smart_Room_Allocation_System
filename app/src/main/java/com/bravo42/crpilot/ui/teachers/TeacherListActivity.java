package com.bravo42.crpilot.ui.teachers;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bravo42.crpilot.databinding.ActivityTeacherListBinding;
import com.bravo42.crpilot.databinding.ItemTeacherBinding;
import com.bravo42.crpilot.model.Teacher;
import com.bravo42.crpilot.utils.BottomNavHelper;
import com.bravo42.crpilot.viewmodel.TeacherViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class TeacherListActivity extends AppCompatActivity {
    private static final long REFRESH_INTERVAL_MS = 45_000L;
    private static long lastTeacherRefreshAt = 0L;

    private ActivityTeacherListBinding binding;
    private TeacherAdapter adapter;
    private TeacherViewModel viewModel;
    private final List<Teacher> allTeachers = new ArrayList<>();
    private String selectedDept = "All Departments";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        overridePendingTransition(0, 0);
        binding = ActivityTeacherListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(TeacherViewModel.class);

        setupRecyclerView();
        setupSpinner();
        setupListeners();
        setupBottomNavigation();
        observeTeachers();
        refreshTeachersIfNeeded(true);
    }

    private void setupRecyclerView() {
        binding.rvTeachers.setLayoutManager(new LinearLayoutManager(this));
        binding.rvTeachers.setHasFixedSize(true);
        binding.rvTeachers.setItemViewCacheSize(12);
        adapter = new TeacherAdapter();
        binding.rvTeachers.setAdapter(adapter);
    }

    private void setupSpinner() {
        String[] departments = {"All Departments", "CSE", "EEE", "BBA", "English", "Civil", "Mechanical"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, departments);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerDept.setAdapter(spinnerAdapter);

        binding.spinnerDept.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedDept = departments[position];
                filterTeachers(binding.etSearchTeacher.getText().toString(), selectedDept);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> finish());

        // Search filter
        binding.etSearchTeacher.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterTeachers(s.toString(), selectedDept);
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupBottomNavigation() {
        BottomNavHelper.updateBottomNavUI(binding.bottomNav, "TEACHERS");
        BottomNavHelper.setupNavigation(binding.bottomNav, this);
    }

    private void filterTeachers(String query, String dept) {
        adapter.setTeachers(viewModel.filterTeachers(allTeachers, query, dept));
    }

    private void observeTeachers() {
        viewModel.getTeachers().observe(this, teachers -> {
            allTeachers.clear();
            if (teachers != null) {
                allTeachers.addAll(teachers);
            }
            filterTeachers(binding.etSearchTeacher.getText().toString(), selectedDept);
        });

        viewModel.getErrorState().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                adapter.setTeachers(new ArrayList<>());
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshTeachersIfNeeded(false);
    }

    private void refreshTeachersIfNeeded(boolean force) {
        long now = System.currentTimeMillis();
        if (force || now - lastTeacherRefreshAt > REFRESH_INTERVAL_MS || allTeachers.isEmpty()) {
            viewModel.refreshTeachers();
            lastTeacherRefreshAt = now;
        }
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(0, 0);
    }

    private class TeacherAdapter extends ListAdapter<Teacher, TeacherAdapter.ViewHolder> {
        TeacherAdapter() {
            super(new DiffUtil.ItemCallback<Teacher>() {
                @Override
                public boolean areItemsTheSame(@NonNull Teacher oldItem, @NonNull Teacher newItem) {
                    return oldItem.getId().equals(newItem.getId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull Teacher oldItem, @NonNull Teacher newItem) {
                    return Objects.equals(oldItem.getName(), newItem.getName())
                            && Objects.equals(oldItem.getDepartment(), newItem.getDepartment())
                            && Objects.equals(oldItem.getDesignation(), newItem.getDesignation())
                            && Objects.equals(oldItem.getEmail(), newItem.getEmail())
                            && Objects.equals(oldItem.getPhone(), newItem.getPhone())
                            && Objects.equals(oldItem.getInitials(), newItem.getInitials())
                            && oldItem.getSchedules().size() == newItem.getSchedules().size();
                }
            });
            setHasStableIds(true);
        }

        void setTeachers(List<Teacher> teachers) {
            submitList(teachers == null ? new ArrayList<>() : new ArrayList<>(teachers));
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new ViewHolder(ItemTeacherBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Teacher teacher = getItem(position);
            holder.binding.tvTeacherName.setText(teacher.getName());
            holder.binding.tvTeacherDept.setText(String.format("%s • %s", teacher.getDesignation(), teacher.getDepartment()));

            boolean hasSchedule = teacher.getSchedules() != null && !teacher.getSchedules().isEmpty();
            if (hasSchedule) {
                holder.binding.tvStatusBadge.setText("Schedule Added");
                holder.binding.tvStatusBadge.setBackgroundResource(com.bravo42.crpilot.R.drawable.bg_faculty_status_ready);
                holder.binding.tvStatusBadge.setTextColor(ContextCompat.getColor(TeacherListActivity.this, com.bravo42.crpilot.R.color.stat_green));
                holder.binding.tvCurrentRoom.setVisibility(View.GONE);
            } else {
                holder.binding.tvStatusBadge.setText("No Routine Data");
                holder.binding.tvStatusBadge.setBackgroundResource(com.bravo42.crpilot.R.drawable.bg_faculty_status_empty);
                holder.binding.tvStatusBadge.setTextColor(ContextCompat.getColor(TeacherListActivity.this, com.bravo42.crpilot.R.color.text_secondary));
                holder.binding.tvCurrentRoom.setVisibility(View.GONE);
            }

            View.OnClickListener openProfile = v -> {
                Intent intent = new Intent(TeacherListActivity.this, TeacherProfileActivity.class);
                intent.putExtra("teacher_id", teacher.getId());
                intent.putExtra("teacher_name", teacher.getName());
                intent.putExtra("teacher_dept", teacher.getDepartment());
                intent.putExtra("teacher_desig", teacher.getDesignation());
                intent.putExtra("teacher_email", teacher.getEmail());
                intent.putExtra("teacher_phone", teacher.getPhone());
                startActivity(intent);
            };

            holder.binding.btnViewProfile.setOnClickListener(openProfile);
            holder.itemView.setOnClickListener(openProfile);
        }

        @Override
        public int getItemCount() { return getCurrentList().size(); }
        @Override
        public long getItemId(int position) { return getItem(position).getId().hashCode(); }
        class ViewHolder extends RecyclerView.ViewHolder {
            ItemTeacherBinding binding;
            ViewHolder(ItemTeacherBinding binding) { super(binding.getRoot()); this.binding = binding; }
        }
    }
}
