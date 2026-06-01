package com.bravo42.crpilot.ui.teachers;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import com.bravo42.crpilot.R;
import com.bravo42.crpilot.databinding.ActivityTeacherProfileBinding;
import com.bravo42.crpilot.databinding.ItemRoutineBinding;
import com.bravo42.crpilot.model.RoutineItem;
import com.bravo42.crpilot.model.Teacher;
import com.bravo42.crpilot.utils.Constants;
import com.bravo42.crpilot.viewmodel.TeacherViewModel;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class TeacherProfileActivity extends AppCompatActivity {
    private ActivityTeacherProfileBinding binding;
    private String teacherId;
    private TeacherViewModel viewModel;
    private List<RoutineItem> allSchedules = new ArrayList<>();
    private String selectedDayName;
    private final String[] classDays = {"Sunday", "Monday", "Tuesday", "Wednesday", "Thursday"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTeacherProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Get Data from Intent
        teacherId = getIntent().getStringExtra("teacher_id");
        String name = getIntent().getStringExtra("teacher_name");
        String dept = getIntent().getStringExtra("teacher_dept");
        String desig = getIntent().getStringExtra("teacher_desig");

        binding.tvNameLarge.setText(name);
        binding.tvDeptLarge.setText(getString(R.string.dept_prefix, dept));
        binding.tvDesignation.setText(desig);
        binding.tvTodayScheduleLabel.setText(R.string.todays_schedule);
        
        viewModel = new ViewModelProvider(this).get(TeacherViewModel.class);

        setupRecyclerView();
        setupDayFilters();
        setupListeners();
        observeTeacherProfile();
        viewModel.refreshTeacherDetails(teacherId);
        
        // Initial status
        updateStatusToFree();
    }

    private void setupRecyclerView() {
        binding.rvTodaySchedule.setOrientation(LinearLayout.VERTICAL);
    }

    private void setupDayFilters() {
        selectedDayName = getTodayClassDay();
        binding.layoutDayFilters.removeAllViews();

        for (String day : classDays) {
            TextView chip = new TextView(this);
            chip.setText(day.substring(0, 3));
            chip.setTextSize(13);
            chip.setGravity(android.view.Gravity.CENTER);
            chip.setMinWidth(dpToPx(64));
            chip.setPadding(dpToPx(14), dpToPx(8), dpToPx(14), dpToPx(8));

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMarginEnd(dpToPx(8));
            chip.setLayoutParams(params);

            chip.setOnClickListener(v -> {
                selectedDayName = day;
                updateDayChipStyles();
                updateDisplayedSchedule();
            });

            binding.layoutDayFilters.addView(chip);
        }

        updateDayChipStyles();
        updateScheduleTitle();
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnCall.setOnClickListener(v -> {
            Toast.makeText(this, R.string.calling_teacher, Toast.LENGTH_SHORT).show();
        });

        binding.btnEmail.setOnClickListener(v -> {
            Toast.makeText(this, R.string.opening_email, Toast.LENGTH_SHORT).show();
        });

    }

    private void updateStatusToFree() {
        binding.tvStatusFull.setText(R.string.status_free);
        binding.tvStatusFull.setTextColor(getResources().getColor(R.color.stat_green));
        binding.tvCurrentRoomFull.setText(R.string.no_active_class);
        binding.tvCurrentTimeRange.setText(R.string.currently_free);
    }

    private void observeTeacherProfile() {
        viewModel.getTeacherDetails().observe(this, teacher -> {
            if (teacher == null) return;
            allSchedules = teacher.getSchedules() != null ? teacher.getSchedules() : new ArrayList<>();
            bindTeacher(teacher);
        });

        viewModel.getErrorState().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void bindTeacher(Teacher teacher) {
        binding.tvNameLarge.setText(teacher.getName());
        binding.tvDeptLarge.setText(getString(R.string.dept_prefix, teacher.getDepartment()));
        binding.tvDesignation.setText(teacher.getDesignation());
        updateDisplayedSchedule();
    }

    private void updateDisplayedSchedule() {
        if (allSchedules == null) return;

        RoutineItem current = findCurrentRoutine(allSchedules);
        List<RoutineItem> displayList = new ArrayList<>();

        displayList = filterScheduleForDay(allSchedules, selectedDayName);

        Collections.sort(displayList, this::compareByStartTime);

        String highlightId = current != null ? current.getId() : null;
        renderScheduleItems(displayList, highlightId);

        // Update top "Current Status" based on what's happening NOW
        if (current != null) {
            binding.tvStatusFull.setText(buildCourseLabel(current));
            binding.tvStatusFull.setTextColor(getResources().getColor(R.color.primary_blue_light));
            
            String roomLabel = current.getRoomNumber() != null && !current.getRoomNumber().isEmpty() 
                    ? current.getRoomNumber() 
                    : (current.getRoomId() != null ? current.getRoomId() : getString(R.string.n_a));
            
            binding.tvCurrentRoomFull.setText(getString(R.string.room_prefix, roomLabel));
            binding.tvCurrentTimeRange.setText(getString(R.string.end_time_prefix, current.getEndTime()));
        } else {
            updateStatusToFree();
        }
    }

    private int getDayWeight(String day) {
        if (day == null) return 7;
        String d = day.toLowerCase().trim();
        if (d.startsWith("sun")) return 0;
        if (d.startsWith("mon")) return 1;
        if (d.startsWith("tue")) return 2;
        if (d.startsWith("wed")) return 3;
        if (d.startsWith("thu")) return 4;
        if (d.startsWith("fri")) return 5;
        if (d.startsWith("sat")) return 6;
        return 7;
    }

    private boolean isToday(String itemDay) {
        if (itemDay == null || itemDay.isEmpty()) return false;
        Calendar calendar = Calendar.getInstance();
        String todayLong = calendar.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.LONG, Locale.US).toLowerCase();
        String todayShort = calendar.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.SHORT, Locale.US).toLowerCase();
        String day = itemDay.toLowerCase().trim();
        
        return day.equals(todayLong) || day.equals(todayShort) || 
               (day.length() >= 3 && todayShort.startsWith(day.substring(0, 3)));
    }

    private boolean isSameDay(String itemDay, String targetDay) {
        if (itemDay == null || itemDay.isEmpty() || targetDay == null || targetDay.isEmpty()) return false;
        String day = itemDay.toLowerCase(Locale.US).trim();
        String target = targetDay.toLowerCase(Locale.US).trim();
        return day.equals(target) || day.startsWith(target.substring(0, 3)) || target.startsWith(day.substring(0, Math.min(3, day.length())));
    }

    private int compareByStartTime(RoutineItem left, RoutineItem right) {
        return getStartMinutes(left) - getStartMinutes(right);
    }

    private int getStartMinutes(RoutineItem item) {
        return item == null ? -1 : Constants.timeToMinutes(item.getStartTime());
    }

    private int getEndMinutes(RoutineItem item) {
        return item == null ? -1 : Constants.timeToMinutes(item.getEndTime(), true);
    }

    private List<RoutineItem> filterScheduleForDay(List<RoutineItem> schedule, String dayName) {
        List<RoutineItem> daySchedule = new ArrayList<>();
        if (schedule == null) return daySchedule;
        Set<String> seenScheduleKeys = new HashSet<>();

        for (RoutineItem item : schedule) {
            if (isSameDay(item.getDayOfWeek(), dayName) && seenScheduleKeys.add(buildScheduleKey(item))) {
                daySchedule.add(item);
            }
        }
        return daySchedule;
    }

    private String buildScheduleKey(RoutineItem item) {
        if (item == null) return "";
        return safeText(item.getDayOfWeek()).toLowerCase(Locale.US) + "|"
                + safeText(item.getStartTime()) + "|"
                + safeText(item.getEndTime()) + "|"
                + safeText(item.getCourseName()).toLowerCase(Locale.US) + "|"
                + safeText(item.getCourseTitle()).toLowerCase(Locale.US) + "|"
                + safeText(item.getLevel()) + "|"
                + safeText(item.getTerm()) + "|"
                + safeText(item.getSection()).toLowerCase(Locale.US) + "|"
                + safeText(item.getRoomNumber()).toLowerCase(Locale.US);
    }

    private RoutineItem findCurrentRoutine(List<RoutineItem> schedule) {
        Calendar calendar = Calendar.getInstance();
        String now = String.format(Locale.US, "%02d:%02d",
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE));
        for (RoutineItem item : schedule) {
            if (isToday(item.getDayOfWeek())) {
                int start = getStartMinutes(item);
                int end = getEndMinutes(item);
                int current = Constants.timeToMinutes(now);
                if (start != -1 && end != -1
                        && current >= start
                        && current < end) {
                    return item;
                }
            }
        }
        return null;
    }

    private String buildCourseLabel(RoutineItem item) {
        String courseCode = safeText(item.getCourseName());
        String courseTitle = safeText(item.getCourseTitle());
        
        if (!courseCode.isEmpty() && !courseTitle.isEmpty()) {
            return courseCode + " - " + courseTitle;
        } else if (!courseCode.isEmpty()) {
            return courseCode;
        } else {
            return courseTitle.isEmpty() ? getString(R.string.class_fallback) : courseTitle;
        }
    }

    private String buildLevelTermLabel(RoutineItem item) {
        List<String> parts = new ArrayList<>();
        if (!safeText(item.getLevel()).isEmpty()) parts.add(normalizePrefix(item.getLevel(), getString(R.string.level_prefix_char)));
        if (!safeText(item.getTerm()).isEmpty()) parts.add(normalizePrefix(item.getTerm(), getString(R.string.term_prefix_char)));
        if (!safeText(item.getSection()).isEmpty()) parts.add(getString(R.string.section_prefix, item.getSection()));
        
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.size(); i++) {
            sb.append(parts.get(i));
            if (i < parts.size() - 1) sb.append(" ");
        }
        return sb.toString();
    }

    private String normalizePrefix(String value, String prefix) {
        String text = safeText(value).toUpperCase(Locale.US);
        if (text.isEmpty()) return "";
        return text.startsWith(prefix) ? text : prefix + text;
    }

    private String safeText(String value) {
        return value == null ? "" : value.trim();
    }

    private String getTodayClassDay() {
        Calendar calendar = Calendar.getInstance();
        String today = calendar.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.LONG, Locale.US);
        for (String day : classDays) {
            if (day.equalsIgnoreCase(today)) {
                return day;
            }
        }
        return classDays[0];
    }

    private void updateScheduleTitle() {
        String prefix = selectedDayName != null && selectedDayName.equalsIgnoreCase(getTodayClassDay())
                ? "Today's Schedule"
                : selectedDayName + " Schedule";
        binding.tvTodayScheduleLabel.setText(prefix);
    }

    private void updateDayChipStyles() {
        for (int i = 0; i < binding.layoutDayFilters.getChildCount(); i++) {
            View child = binding.layoutDayFilters.getChildAt(i);
            if (!(child instanceof TextView)) continue;

            TextView chip = (TextView) child;
            String day = classDays[i];
            boolean selected = day.equalsIgnoreCase(selectedDayName);
            chip.setBackgroundResource(selected ? R.drawable.bg_filter_green : R.drawable.bg_filter_outline);
            chip.setTextColor(ContextCompat.getColor(this, selected ? R.color.white : R.color.text_secondary));
        }
        updateScheduleTitle();
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    private void renderScheduleItems(List<RoutineItem> items, String currentRoutineId) {
        binding.rvTodaySchedule.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        for (RoutineItem item : items) {
            ItemRoutineBinding itemBinding = ItemRoutineBinding.inflate(inflater, binding.rvTodaySchedule, false);
            itemBinding.tvRoutineStartTime.setText(item.getStartTime());
            itemBinding.tvRoutineEndTime.setText(item.getEndTime());
            itemBinding.tvRoutineCourse.setText(buildCourseLabel(item));

            if (currentRoutineId != null && currentRoutineId.equals(item.getId())) {
                itemBinding.getRoot().setBackgroundResource(R.drawable.bg_filter_outline);
                itemBinding.tvRoutineCourse.setTextColor(getResources().getColor(R.color.primary_blue_light));
            } else {
                itemBinding.getRoot().setBackgroundResource(R.drawable.bg_teacher_schedule_card);
                itemBinding.tvRoutineCourse.setTextColor(getResources().getColor(R.color.text_primary));
            }

            itemBinding.tvRoutineDay.setVisibility(View.GONE);
            itemBinding.tvRoutineLevelTerm.setText(buildLevelTermLabel(item));

            String roomLabel = item.getRoomNumber() != null && !item.getRoomNumber().isEmpty()
                    ? item.getRoomNumber()
                    : item.getRoomId();
            itemBinding.tvRoutineRoom.setText(getString(R.string.room_prefix, roomLabel));

            binding.rvTodaySchedule.addView(itemBinding.getRoot());
        }
    }
}
