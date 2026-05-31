package com.bravo42.crpilot.ui.rooms;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.bravo42.crpilot.R;
import com.bravo42.crpilot.adapter.RoomAdapter;
import com.bravo42.crpilot.adapter.SuggestedRoomAdapter;
import com.bravo42.crpilot.databinding.ActivityRoomsBinding;
import com.bravo42.crpilot.model.Booking;
import com.bravo42.crpilot.model.RoutineItem;
import com.bravo42.crpilot.model.Room;
import com.bravo42.crpilot.utils.Constants;
import com.bravo42.crpilot.viewmodel.BookingViewModel;
import com.bravo42.crpilot.viewmodel.RoutineViewModel;
import com.bravo42.crpilot.viewmodel.RoomViewModel;
import com.bravo42.crpilot.utils.BottomNavHelper;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

public class RoomsActivity extends AppCompatActivity {
    private ActivityRoomsBinding binding;
    private RoomAdapter adapter;
    private SuggestedRoomAdapter suggestedAdapter;
    private RoomViewModel viewModel;
    private BookingViewModel bookingViewModel;
    private RoutineViewModel routineViewModel;
    private final Calendar calendar = Calendar.getInstance();
    private List<Room> allRoomsList = new ArrayList<>();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private final SimpleDateFormat displayTimeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());
    private final SimpleDateFormat filterTimeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
    private String selectedDate;
    private String selectedTime;
    private String selectedRoomType = "All Room Types";
    private String selectedBuilding = "All Buildings";
    private List<Booking> bookingsForSelectedDate = new ArrayList<>();
    private List<RoutineItem> routinesForSelectedDate = new ArrayList<>();
    private boolean quickFreeNowOnly = false;
    private boolean quickFreeSoonOnly = false;
    private boolean quickLargeRoomOnly = false;
    
    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Fix potential black screen by setting a window background before inflation
        getWindow().setBackgroundDrawableResource(android.R.color.white);
        super.onCreate(savedInstanceState);
        binding = ActivityRoomsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(RoomViewModel.class);
        bookingViewModel = new ViewModelProvider(this).get(BookingViewModel.class);
        routineViewModel = new ViewModelProvider(this).get(RoutineViewModel.class);
        
        selectedDate = dateFormat.format(calendar.getTime());
        selectedTime = filterTimeFormat.format(calendar.getTime());
        
        binding.tvFilterDate.setText(selectedDate);
        binding.tvFilterTime.setText(displayTimeFormat.format(calendar.getTime()));

        setupRecyclerViews();
        setupFilters();
        setupListeners();
        observeRooms();
        observeBookings();
        observeRoutines();
        observeLoading();
        
        // Slight delay to ensure activity transition is smooth
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            viewModel.refreshRooms();
            refreshAvailabilityDataForSelectedDate();
        }, 150);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        // Refresh data when brought back via singleTop/reorderToFront
        viewModel.refreshRooms();
        refreshAvailabilityDataForSelectedDate();
    }

    private void setupRecyclerViews() {
        binding.rvAvailableRooms.setLayoutManager(new LinearLayoutManager(this));
        binding.rvAvailableRooms.setHasFixedSize(true); // Performance optimization
        adapter = new RoomAdapter();
        binding.rvAvailableRooms.setAdapter(adapter);

        binding.rvSuggestedRooms.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        binding.rvSuggestedRooms.setHasFixedSize(true);
        suggestedAdapter = new SuggestedRoomAdapter();
        binding.rvSuggestedRooms.setAdapter(suggestedAdapter);
    }

    private void setupFilters() {
        updateRoomTypeFilterOptions();
        updateBuildingFilterOptions(new ArrayList<>());
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnFilterTop.setOnClickListener(v -> binding.drawerLayout.openDrawer(GravityCompat.END));

        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Debounce search to prevent UI lag while typing
                if (searchRunnable != null) searchHandler.removeCallbacks(searchRunnable);
                searchRunnable = () -> applyAvailabilityFilters(false);
                searchHandler.postDelayed(searchRunnable, 300);
            }
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}
        });

        binding.layoutFilterDatePicker.setOnClickListener(v -> showDatePicker());
        binding.layoutFilterTimePicker.setOnClickListener(v -> showTimePicker());
        
        binding.btnApplyFilters.setOnClickListener(v -> {
            selectedRoomType = binding.spinnerFilterSection.getSelectedItem().toString();
            selectedBuilding = binding.spinnerFilterBuilding.getSelectedItem().toString();
            applyAvailabilityFilters(true);
            binding.drawerLayout.closeDrawer(GravityCompat.END);
        });

        binding.btnResetFilters.setOnClickListener(v -> resetFilters());
        
        binding.filterFreeNow.setOnClickListener(v -> {
            quickFreeNowOnly = !quickFreeNowOnly;
            if (quickFreeNowOnly) {
                quickFreeSoonOnly = false;
                Calendar now = Calendar.getInstance();
                setSelectedDateTime(now);
                refreshAvailabilityDataForSelectedDate();
            }
            updateQuickFilterState();
            applyAvailabilityFilters(false);
        });

        binding.filterFree30.setOnClickListener(v -> {
            quickFreeSoonOnly = !quickFreeSoonOnly;
            if (quickFreeSoonOnly) {
                quickFreeNowOnly = false;
                Calendar thirtyMinutesLater = Calendar.getInstance();
                thirtyMinutesLater.add(Calendar.MINUTE, 30);
                setSelectedDateTime(thirtyMinutesLater);
                refreshAvailabilityDataForSelectedDate();
            }
            updateQuickFilterState();
            applyAvailabilityFilters(false);
        });

        binding.filterCapacity.setOnClickListener(v -> {
            quickLargeRoomOnly = !quickLargeRoomOnly;
            updateQuickFilterState();
            applyAvailabilityFilters(false);
        });

        setupBottomNav();
    }

    private void resetFilters() {
        binding.etFilterStudents.setText("");
        selectedDate = dateFormat.format(Calendar.getInstance().getTime());
        selectedTime = filterTimeFormat.format(Calendar.getInstance().getTime());
        selectedRoomType = "All Room Types";
        selectedBuilding = "All Buildings";
        quickFreeNowOnly = false;
        quickFreeSoonOnly = false;
        quickLargeRoomOnly = false;
        binding.tvFilterDate.setText(selectedDate);
        binding.tvFilterTime.setText(displayTimeFormat.format(Calendar.getInstance().getTime()));
        binding.spinnerFilterSection.setSelection(0);
        binding.spinnerFilterBuilding.setSelection(0);
        refreshAvailabilityDataForSelectedDate();
        updateQuickFilterState();
        applyAvailabilityFilters(false);
    }

    private void showDatePicker() {
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            calendar.set(year, month, dayOfMonth);
            selectedDate = dateFormat.format(calendar.getTime());
            binding.tvFilterDate.setText(selectedDate);
            quickFreeNowOnly = false;
            quickFreeSoonOnly = false;
            updateQuickFilterState();
            refreshAvailabilityDataForSelectedDate();
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void showTimePicker() {
        new TimePickerDialog(this, (view, hourOfDay, minute) -> {
            calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
            calendar.set(Calendar.MINUTE, minute);
            selectedTime = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute);
            binding.tvFilterTime.setText(displayTimeFormat.format(calendar.getTime()));
            quickFreeNowOnly = false;
            quickFreeSoonOnly = false;
            updateQuickFilterState();
            applyAvailabilityFilters(true);
        }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), false).show();
    }

    private void observeRooms() {
        viewModel.getAllRooms().observe(this, rooms -> {
            if (rooms != null) {
                allRoomsList = rooms;
                updateBuildingFilterOptions(rooms);
                applyAvailabilityFilters(false);
            }
        });
    }

    private void observeBookings() {
        bookingViewModel.getDateBookings().observe(this, bookings -> {
            bookingsForSelectedDate = bookings != null ? bookings : new ArrayList<>();
            applyAvailabilityFilters(false);
        });
    }

    private void observeRoutines() {
        routineViewModel.getRoutine().observe(this, routines -> {
            routinesForSelectedDate = routines != null ? routines : new ArrayList<>();
            applyAvailabilityFilters(false);
        });
    }
    
    private void observeLoading() {
        if (binding.progressBar == null) return;
        viewModel.getLoadingState().observe(this, loading -> {
            binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        });
    }

    private void applyAvailabilityFilters(boolean showActiveFilters) {
        if (allRoomsList == null || allRoomsList.isEmpty()) return;
        
        String studentCountStr = binding.etFilterStudents.getText().toString().trim();
        int minimumCapacity = parseMinimumCapacity(studentCountStr);
        String searchQuery = binding.etSearch.getText().toString().trim();
        
        // Use Sets for O(1) lookup during filtering
        final Set<String> bookedRoomIds = getBookedRoomIdsAtTimeSet(selectedTime);
        final Set<String> routineRoomKeys = getRoutineRoomKeysAtTimeSet(selectedTime);

        List<Room> filtered = allRoomsList.stream()
                .filter(r -> !bookedRoomIds.contains(r.getId()))
                .filter(r -> !isRoomInRoutineSet(r, routineRoomKeys))
                .filter(Room::isAvailable)
                .filter(r -> minimumCapacity <= 0 || r.getCapacity() >= minimumCapacity)
                .filter(r -> !quickLargeRoomOnly || r.getCapacity() >= 50)
                .filter(r -> "All Room Types".equals(selectedRoomType) || safeText(r.getRoomType()).equalsIgnoreCase(selectedRoomType))
                .filter(r -> "All Buildings".equals(selectedBuilding) || safeText(r.getBuildingName()).equalsIgnoreCase(selectedBuilding))
                .collect(Collectors.toList());

        List<Room> displayRooms = searchQuery.isEmpty() ? filtered : viewModel.searchRooms(filtered, searchQuery);
        
        adapter.setRooms(displayRooms);
        adapter.setSelectedDate(selectedDate);
        adapter.setSelectedTime(selectedTime);

        List<Room> suggestedRooms = displayRooms.stream()
                .sorted((left, right) -> Integer.compare(right.getCapacity(), left.getCapacity()))
                .limit(5)
                .collect(Collectors.toList());
        
        suggestedAdapter.setRooms(suggestedRooms);
        suggestedAdapter.setSelectedDate(selectedDate);
        suggestedAdapter.setSelectedTime(selectedTime);

        binding.tvResultHeader.setText(displayRooms.isEmpty() ? "No Rooms Available" : "Available Rooms (" + displayRooms.size() + ")");
        updateActiveFilterIndicator(displayRooms.size());
    }

    private Set<String> getBookedRoomIdsAtTimeSet(String time) {
        return bookingsForSelectedDate.stream()
                .filter(booking -> isTimeWithinBooking(time, booking))
                .map(Booking::getRoomId)
                .collect(Collectors.toSet());
    }

    private boolean isTimeWithinBooking(String time, Booking booking) {
        int checkMin = Constants.timeToMinutes(time);
        int startMin = Constants.timeToMinutes(booking.getStartTime());
        int endMin = Constants.timeToMinutes(booking.getEndTime(), true);
        String status = booking.getStatus();
        boolean isCancelled = "Cancelled".equalsIgnoreCase(status)
                || "Declined".equalsIgnoreCase(status)
                || "Rejected".equalsIgnoreCase(status)
                || "Completed".equalsIgnoreCase(status);
        return !isCancelled && checkMin != -1 && startMin != -1 && endMin != -1 && checkMin >= startMin && checkMin < endMin;
    }

    private Set<String> getRoutineRoomKeysAtTimeSet(String time) {
        return routinesForSelectedDate.stream()
                .filter(routine -> isTimeWithinRoutine(time, routine))
                .map(routine -> normalizeRoomKey(routine.getRoomNumber() != null ? routine.getRoomNumber() : routine.getRoomId()))
                .filter(key -> !key.isEmpty())
                .collect(Collectors.toSet());
    }

    private boolean isTimeWithinRoutine(String time, RoutineItem routine) {
        int checkMin = Constants.timeToMinutes(time);
        int startMin = Constants.timeToMinutes(routine.getStartTime());
        int endMin = Constants.timeToMinutes(routine.getEndTime(), true);
        return checkMin != -1 && startMin != -1 && endMin != -1 && checkMin >= startMin && checkMin < endMin;
    }

    private boolean isRoomInRoutineSet(Room room, Set<String> routineRoomKeys) {
        if (room == null || routineRoomKeys == null || routineRoomKeys.isEmpty()) return false;
        return routineRoomKeys.contains(normalizeRoomKey(room.getRoomNumber()))
                || routineRoomKeys.contains(normalizeRoomKey(room.getId()));
    }

    private String normalizeRoomKey(String value) {
        return safeText(value).toLowerCase(Locale.US).replace("room", "").replaceAll("\\s+", "");
    }

    private void refreshAvailabilityDataForSelectedDate() {
        bookingViewModel.refreshBookingsForDate(selectedDate);
        routineViewModel.refreshRoutine(null, getSelectedDayName());
    }

    private void setSelectedDateTime(Calendar source) {
        calendar.setTime(source.getTime());
        selectedDate = dateFormat.format(calendar.getTime());
        selectedTime = filterTimeFormat.format(calendar.getTime());
        binding.tvFilterDate.setText(selectedDate);
        binding.tvFilterTime.setText(displayTimeFormat.format(calendar.getTime()));
    }

    private String getSelectedDayName() {
        try {
            Date date = dateFormat.parse(selectedDate);
            if (date != null) {
                return new SimpleDateFormat("EEEE", Locale.US).format(date);
            }
        } catch (ParseException ignored) {
            // Use today's day if the selected date cannot be parsed.
        }
        return new SimpleDateFormat("EEEE", Locale.US).format(Calendar.getInstance().getTime());
    }

    private void updateBuildingFilterOptions(List<Room> rooms) {
        if (rooms == null) return;
        Set<String> buildingSet = new HashSet<>();
        buildingSet.add("All Buildings");
        for (Room room : rooms) if (room.getBuildingName() != null) buildingSet.add(room.getBuildingName());
        List<String> options = new ArrayList<>(buildingSet);
        options.sort(String::compareToIgnoreCase);
        binding.spinnerFilterBuilding.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, options));
    }

    private void updateRoomTypeFilterOptions() {
        String[] roomTypes = {"All Room Types", "Theory", "Lab", "Seminar"};
        binding.spinnerFilterSection.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, roomTypes));
    }

    private void updateQuickFilterState() {
        updateChip(binding.filterFreeNow, quickFreeNowOnly);
        updateChip(binding.filterFree30, quickFreeSoonOnly);
        updateChip(binding.filterCapacity, quickLargeRoomOnly);
    }

    private void updateActiveFilterIndicator(int resultCount) {
        boolean hasFilters = quickFreeNowOnly
                || quickFreeSoonOnly
                || quickLargeRoomOnly
                || !"All Room Types".equals(selectedRoomType)
                || !"All Buildings".equals(selectedBuilding)
                || parseMinimumCapacity(binding.etFilterStudents.getText().toString().trim()) > 0
                || !selectedDate.equals(dateFormat.format(Calendar.getInstance().getTime()))
                || !selectedTime.equals(filterTimeFormat.format(Calendar.getInstance().getTime()));

        binding.tvActiveFilters.setVisibility(hasFilters ? View.VISIBLE : View.GONE);
        binding.tvActiveFilters.setText(hasFilters ? "Filters Active" : "");
        binding.tvBuildingStatusIndicator.setText("Showing " + resultCount + " room(s) free at " + binding.tvFilterTime.getText());
    }

    private void updateChip(TextView chip, boolean selected) {
        chip.setBackgroundResource(selected ? R.drawable.bg_filter_green : R.drawable.bg_filter_outline);
        chip.setTextColor(ContextCompat.getColor(this, selected ? R.color.white : R.color.text_secondary));
    }

    private int parseMinimumCapacity(String value) {
        try { return Integer.parseInt(value); } catch (Exception e) { return 0; }
    }

    private String safeText(String value) {
        return value == null ? "" : value.trim();
    }

    private void setupBottomNav() {
        BottomNavHelper.updateBottomNavUI(binding.bottomNav, "ROOMS");
        BottomNavHelper.setupNavigation(binding.bottomNav, this);
    }
}
