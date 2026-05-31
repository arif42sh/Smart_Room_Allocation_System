package com.bravo42.crpilot.ui.rooms;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.RadioButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import com.bravo42.crpilot.R;
import com.bravo42.crpilot.databinding.ActivityBookRoomBinding;
import com.bravo42.crpilot.model.Booking;
import com.bravo42.crpilot.ui.dashboard.DashboardActivity;
import com.bravo42.crpilot.utils.BottomNavHelper;
import com.bravo42.crpilot.utils.Constants;
import com.bravo42.crpilot.utils.SessionManager;
import com.bravo42.crpilot.viewmodel.BookingViewModel;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class BookRoomActivity extends AppCompatActivity {
    private ActivityBookRoomBinding binding;
    private BookingViewModel viewModel;
    private SessionManager sessionManager;
    private Calendar calendar = Calendar.getInstance();

    private String selectedRoomId = "";
    private String selectedRoomNumber = "";
    private String selectedBuilding = "";
    private int selectedCapacity = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityBookRoomBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(BookingViewModel.class);
        sessionManager = new SessionManager(this);
        observeBookingState();

        // Get Data from Intent if available
        if (getIntent().hasExtra("room_number")) {
            selectedRoomNumber = getIntent().getStringExtra("room_number");
            selectedRoomId = getIntent().getStringExtra("room_id");
            selectedBuilding = getIntent().getStringExtra("building_name");
            selectedCapacity = getIntent().getIntExtra("room_capacity", 0);
            
            if (selectedBuilding == null) selectedBuilding = "";
            if (selectedRoomId == null) selectedRoomId = "";

            binding.tvRoomName.setText("Room " + selectedRoomNumber);
            binding.tvBuildingName.setText(selectedBuilding);
            
            if (selectedCapacity > 0) {
                binding.tvCapacity.setText("Capacity: " + selectedCapacity + " Students");
            }
        }

        // Auto-fill Date and Time if passed from RoomsActivity
        if (getIntent().hasExtra("selected_date")) {
            String dateFromIntent = getIntent().getStringExtra("selected_date");
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
                Date date = sdf.parse(dateFromIntent);
                if (date != null) {
                    calendar.setTime(date);
                    String displayDate = String.format(Locale.getDefault(), "%02d %s %d",
                            calendar.get(Calendar.DAY_OF_MONTH), getMonthName(calendar.get(Calendar.MONTH)), calendar.get(Calendar.YEAR));
                    binding.tvSelectedDate.setText(displayDate);
                }
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }

        if (getIntent().hasExtra("selected_time")) {
            binding.tvStartTime.setText(getIntent().getStringExtra("selected_time"));
        }

        setupListeners();
        updateSummary();
    }

    private void observeBookingState() {
        viewModel.getActionState().observe(this, message -> {
            if (message == null || message.isEmpty()) {
                return;
            }

            if (message.toLowerCase(Locale.getDefault()).contains("success")) {
                Toast.makeText(this, "Room " + selectedRoomNumber + " booked successfully", Toast.LENGTH_LONG).show();
                Intent intent = new Intent(this, DashboardActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
                return;
            }

            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        });

        viewModel.getErrorState().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setupListeners() {
        // Back Button
        binding.btnBack.setOnClickListener(v -> finish());

        // Date Picker
        binding.layoutDate.setOnClickListener(v -> showDatePicker());

        // Time Pickers
        binding.layoutStartTime.setOnClickListener(v -> showTimePicker(true));
        binding.layoutEndTime.setOnClickListener(v -> showTimePicker(false));

        // Purpose Selection
        binding.radioGroupPurpose.setOnCheckedChangeListener((group, checkedId) -> {
            updatePurposeUI(checkedId);
            updateSummary();
        });

        // Notes Change
        binding.etNotes.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateSummary();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Confirm Booking
        binding.btnConfirmBooking.setOnClickListener(v -> handleBooking());

        // Bottom Nav
        setupBottomNav();
    }

    private void updatePurposeUI(int checkedId) {
        // Reset all radio buttons style
        resetRadioButtonStyle(binding.rbCT);
        resetRadioButtonStyle(binding.rbExtraClass);
        resetRadioButtonStyle(binding.rbClub);

        // Apply active style
        RadioButton selected = findViewById(checkedId);
        if (selected != null) {
            selected.setBackgroundResource(R.drawable.bg_btn_blue);
            selected.setTextColor(ContextCompat.getColor(this, R.color.white));
        }
    }

    private void resetRadioButtonStyle(RadioButton rb) {
        rb.setBackground(null);
        rb.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
    }

    private void setupBottomNav() {
        BottomNavHelper.updateBottomNavUI(binding.bottomNav, "ROOMS");
        BottomNavHelper.setupNavigation(binding.bottomNav, this);
    }

    private void showDatePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            calendar.set(Calendar.YEAR, year);
            calendar.set(Calendar.MONTH, month);
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            String date = String.format(Locale.getDefault(), "%02d %s %d",
                dayOfMonth, getMonthName(month), year);
            binding.tvSelectedDate.setText(date);
            updateSummary();
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        
        // Match the 4-day restriction from RoomsActivity
        Calendar minDate = Calendar.getInstance();
        Calendar maxDate = Calendar.getInstance();
        maxDate.add(Calendar.DAY_OF_YEAR, 4);
        datePickerDialog.getDatePicker().setMinDate(minDate.getTimeInMillis());
        datePickerDialog.getDatePicker().setMaxDate(maxDate.getTimeInMillis());
        
        datePickerDialog.show();
    }

    private void showTimePicker(boolean isStart) {
        new TimePickerDialog(this, (view, hourOfDay, minute) -> {
            String time = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute);
            if (isStart) binding.tvStartTime.setText(time);
            else binding.tvEndTime.setText(time);
            updateSummary();
        }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show();
    }

    private void updateSummary() {
        String dateText = binding.tvSelectedDate.getText().toString();
        String startTime = binding.tvStartTime.getText().toString();
        String endTime = binding.tvEndTime.getText().toString();

        String purpose = getSelectedPurpose();

        binding.tvSummaryRoom.setText("Room " + selectedRoomNumber);
        binding.tvSummaryDate.setText(dateText + " \u2022 " + startTime + " - " + endTime);
        binding.tvSummaryPurpose.setText("Purpose: " + purpose);
    }

    private String getSelectedPurpose() {
        int checkedId = binding.radioGroupPurpose.getCheckedRadioButtonId();
        if (checkedId == R.id.rbCT) return "Class Test";
        if (checkedId == R.id.rbExtraClass) return "Extra Class";
        if (checkedId == R.id.rbClub) return "Club Activity";
        return "General";
    }

    private void handleBooking() {
        String date = resolveBookingDateForApi();
        String startTime = binding.tvStartTime.getText().toString();
        String endTime = binding.tvEndTime.getText().toString();
        String purpose = getSelectedPurpose();
        String notes = binding.etNotes.getText().toString();

        if (date.isEmpty()) {
            Toast.makeText(this, "Please select a date", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedRoomId == null || selectedRoomId.isEmpty()) {
            Toast.makeText(this, "Please select a room from the live room list", Toast.LENGTH_SHORT).show();
            return;
        }

        if (startTime.isEmpty() || endTime.isEmpty()) {
            Toast.makeText(this, "Please select a start and end time", Toast.LENGTH_SHORT).show();
            return;
        }

        if (endTime.compareTo(startTime) <= 0) {
            Toast.makeText(this, "End time must be later than start time", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validation: Prevent booking for past time today
        Calendar now = Calendar.getInstance();
        String todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(now.getTime());
        String currentTime = new SimpleDateFormat("HH:mm", Locale.US).format(now.getTime());

        if (date.equals(todayDate)) {
            if (startTime.compareTo(currentTime) < 0) {
                Toast.makeText(this, "Error: You cannot book a room for a time that has already passed.", Toast.LENGTH_LONG).show();
                return;
            }
        }

        Booking booking = new Booking();
        booking.setRoomId(selectedRoomId);
        booking.setRoomNumber(selectedRoomNumber);
        booking.setBuildingName(selectedBuilding);
        booking.setUserId(sessionManager.getUserDetail(Constants.KEY_USER_ID, ""));
        booking.setDate(date);
        booking.setStartTime(startTime);
        booking.setEndTime(endTime);
        booking.setStatus("Confirmed");
        booking.setPurpose(purpose);
        booking.setNotes(notes);
        booking.setCreatedBySource("android_app");

        viewModel.createBooking(booking);
    }

    private String getMonthName(int month) {
        String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        return months[month];
    }

    private String resolveBookingDateForApi() {
        String rawDate = binding.tvSelectedDate.getText().toString().trim();
        if (rawDate.isEmpty() || rawDate.equalsIgnoreCase("Select Date")) {
            return "";
        }

        // Try to parse the display date and convert to ISO format using Locale.US
        String[] patterns = {"dd MMM yyyy", "yyyy-MM-dd"};
        for (String pattern : patterns) {
            try {
                // Use default locale for parsing display date as it's shown in default locale
                SimpleDateFormat parser = new SimpleDateFormat(pattern, Locale.getDefault());
                Date parsedDate = parser.parse(rawDate);
                if (parsedDate != null) {
                    // Always use Locale.US for API date strings to ensure standard digits
                    return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(parsedDate);
                }
            } catch (ParseException ignored) {
            }
        }

        return "";
    }
}
