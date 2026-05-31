package com.bravo42.crpilot.ui.rooms;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bravo42.crpilot.R;
import com.bravo42.crpilot.databinding.ActivityRoomDetailsBinding;
import com.bravo42.crpilot.databinding.ItemDateBinding;
import com.bravo42.crpilot.databinding.ItemTimelineBinding;
import com.bravo42.crpilot.model.Booking;
import com.bravo42.crpilot.model.RoutineItem;
import com.bravo42.crpilot.utils.Constants;
import com.bravo42.crpilot.utils.SessionManager;
import com.bravo42.crpilot.viewmodel.BookingViewModel;
import com.bravo42.crpilot.viewmodel.RoutineViewModel;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class RoomDetailsActivity extends AppCompatActivity {
    private ActivityRoomDetailsBinding binding;
    private String roomId;
    private String roomNumber;
    private int roomCapacity;
    private String buildingName;
    private String floor;
    private String features;
    private BookingViewModel bookingViewModel;
    private RoutineViewModel routineViewModel;
    private DateAdapter dateAdapter;
    private TimelineAdapter timelineAdapter;
    private String selectedDate;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRoomDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        bookingViewModel = new ViewModelProvider(this).get(BookingViewModel.class);
        routineViewModel = new ViewModelProvider(this).get(RoutineViewModel.class);
        sessionManager = new SessionManager(this);

        if (getIntent().hasExtra("room_id")) {
            roomId = getIntent().getStringExtra("room_id");
            roomNumber = getIntent().getStringExtra("room_number");
            roomCapacity = getIntent().getIntExtra("room_capacity", 0);
            buildingName = getIntent().getStringExtra("building_name");
            floor = getIntent().getStringExtra("floor");
            features = getIntent().getStringExtra("features");
            
            binding.tvTitleRoom.setText("Room " + roomNumber + " Details");
            binding.tvRoomNameLarge.setText("Room " + roomNumber);
            
            if (roomCapacity > 0) {
                binding.tvCapacityCount.setText(roomCapacity + " Seats");
            } else {
                binding.tvCapacityCount.setText("N/A");
            }

            String bName = (buildingName != null && !buildingName.isEmpty()) ? buildingName : "Academic Building";
            String fNum = (floor != null && !floor.equals("0")) ? " • Floor " + floor : "";
            binding.tvBuildingFloor.setText(bName + fNum);

            if (features != null && !features.isEmpty()) {
                String cleanFeatures = features.replace("[", "").replace("]", "").replace("\"", "").replace(",", ", ");
                binding.tvFacilities.setText(cleanFeatures);
            } else {
                binding.tvFacilities.setText("Standard Classroom Facilities");
            }
            
            binding.tvCondition.setText("Operational");
        }

        if (getIntent().hasExtra("selected_date")) {
            selectedDate = getIntent().getStringExtra("selected_date");
        } else {
            selectedDate = dateFormat.format(new Date());
        }

        setupDateSelection();
        setupTimeline();
        setupListeners();

        bookingViewModel.getRoomBookings().observe(this, bookings -> {
            timelineAdapter.setBookings(bookings);
            updateCurrentStatus(bookings, routineViewModel.getRoutine().getValue());
        });

        routineViewModel.getRoutine().observe(this, routines -> {
            timelineAdapter.setRoutines(routines);
            updateCurrentStatus(bookingViewModel.getRoomBookings().getValue(), routines);
        });

        loadTimelineData(selectedDate);
    }

    private boolean isSameRoom(RoutineItem r) {
        if (r == null) return false;
        
        // Priority 1: Match by Room Number (most reliable for real-world data)
        String rNum = r.getRoomNumber();
        if (rNum != null && roomNumber != null) {
            String nr = rNum.toLowerCase().replace("room", "").trim();
            String nt = roomNumber.toLowerCase().replace("room", "").trim();
            if (!nr.isEmpty() && !nt.isEmpty()) {
                return nr.equals(nt);
            }
        }
        
        // Priority 2: Match by Room ID
        String rId = r.getRoomId();
        if (rId != null && roomId != null) {
            return rId.equals(roomId);
        }
        
        return false;
    }

    private void updateCurrentStatus(List<Booking> bookings, List<RoutineItem> routines) {
        boolean isOccupied = false;
        String currentTimeStr = new SimpleDateFormat("HH:mm", Locale.US).format(new Date());
        int currentMin = Constants.timeToMinutes(currentTimeStr);

        String today = dateFormat.format(new Date());
        if (today.equals(selectedDate)) {
            if (routines != null) {
                for (RoutineItem r : routines) {
                    // Room Filter - Ensure routine belongs to THIS room
                    if (!isSameRoom(r)) continue;

                    int start = Constants.timeToMinutes(r.getStartTime());
                    int end = Constants.timeToMinutes(r.getEndTime(), true);
                    if (currentMin >= start && currentMin < end) {
                        isOccupied = true;
                        break;
                    }
                }
            }
            if (!isOccupied && bookings != null) {
                for (Booking b : bookings) {
                    if ("Confirmed".equalsIgnoreCase(b.getStatus()) || "Pending".equalsIgnoreCase(b.getStatus())) {
                        int start = Constants.timeToMinutes(b.getStartTime());
                        int end = Constants.timeToMinutes(b.getEndTime());
                        if (currentMin >= start && currentMin < end) {
                            isOccupied = true;
                            break;
                        }
                    }
                }
            }
        }

        if (isOccupied) {
            binding.tvStatusBadge.setText("Occupied");
            binding.tvStatusBadge.setBackgroundResource(R.drawable.bg_action_orange);
        } else {
            binding.tvStatusBadge.setText("Free Now");
            binding.tvStatusBadge.setBackgroundResource(R.drawable.bg_filter_green);
        }
    }

    private void setupDateSelection() {
        binding.rvDates.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        List<DateItem> dates = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        
        int initialSelectedPos = 0;
        for (int i = 0; i < 14; i++) {
            Date date = cal.getTime();
            String dateString = dateFormat.format(date);
            DateItem item = new DateItem(date);
            if (dateString.equals(selectedDate)) {
                item.isSelected = true;
                initialSelectedPos = i;
            }
            dates.add(item);
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }
        
        dateAdapter = new DateAdapter(dates, initialSelectedPos, date -> {
            selectedDate = dateFormat.format(date);
            loadTimelineData(selectedDate);
        });
        binding.rvDates.setAdapter(dateAdapter);
        binding.rvDates.scrollToPosition(initialSelectedPos);
    }

    private void setupTimeline() {
        binding.rvTimeline.setLayoutManager(new LinearLayoutManager(this));
        timelineAdapter = new TimelineAdapter();
        binding.rvTimeline.setAdapter(timelineAdapter);
    }

    private void loadTimelineData(String date) {
        binding.tvTimelineTitle.setText("Timeline for " + date);
        bookingViewModel.refreshBookingsForRoomAndDate(roomId, date);
        try {
            Date parsedDate = dateFormat.parse(date);
            if (parsedDate != null) {
                String dayName = new SimpleDateFormat("EEEE", Locale.US).format(parsedDate);
                // FIX: Pass roomNumber instead of roomId as the API expects the literal room number (e.g., "306")
                routineViewModel.refreshRoutine(roomNumber, dayName);
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }

    private void setupListeners() {
        binding.btnReportIssue.setOnClickListener(v -> Toast.makeText(this, "Report Issue feature coming soon", Toast.LENGTH_SHORT).show());
        binding.btnBookNowDetails.setOnClickListener(v -> {
            Intent intent = new Intent(this, BookRoomActivity.class);
            intent.putExtra("room_id", roomId);
            intent.putExtra("room_number", roomNumber);
            intent.putExtra("selected_date", selectedDate);
            intent.putExtra("room_capacity", roomCapacity);
            startActivity(intent);
        });
    }

    private static class DateItem {
        Date date;
        boolean isSelected;
        DateItem(Date date) { this.date = date; }
    }

    private class DateAdapter extends RecyclerView.Adapter<DateAdapter.ViewHolder> {
        private final List<DateItem> dates;
        private final OnDateClickListener listener;
        private int selectedPos;

        DateAdapter(List<DateItem> dates, int initialPos, OnDateClickListener listener) {
            this.dates = dates;
            this.listener = listener;
            this.selectedPos = initialPos;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new ViewHolder(com.bravo42.crpilot.databinding.ItemDateBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            DateItem item = dates.get(position);
            SimpleDateFormat dayFormat = new SimpleDateFormat("EEE", Locale.US);
            SimpleDateFormat numFormat = new SimpleDateFormat("dd", Locale.US);
            
            holder.binding.tvDayName.setText(dayFormat.format(item.date));
            holder.binding.tvDate.setText(numFormat.format(item.date));
            
            if (item.isSelected) {
                holder.binding.rootDate.setBackgroundResource(R.drawable.bg_filter_green);
                holder.binding.tvDayName.setTextColor(Color.WHITE);
                holder.binding.tvDate.setTextColor(Color.WHITE);
            } else {
                holder.binding.rootDate.setBackgroundResource(R.drawable.bg_filter_outline);
                holder.binding.tvDayName.setTextColor(getResources().getColor(R.color.text_secondary));
                holder.binding.tvDate.setTextColor(getResources().getColor(R.color.text_primary));
            }
            
            holder.itemView.setOnClickListener(v -> {
                int oldPos = selectedPos;
                selectedPos = holder.getAdapterPosition();
                dates.get(oldPos).isSelected = false;
                dates.get(selectedPos).isSelected = true;
                notifyItemChanged(oldPos);
                notifyItemChanged(selectedPos);
                listener.onDateClick(item.date);
            });
        }

        @Override
        public int getItemCount() { return dates.size(); }
        class ViewHolder extends RecyclerView.ViewHolder {
            com.bravo42.crpilot.databinding.ItemDateBinding binding;
            ViewHolder(com.bravo42.crpilot.databinding.ItemDateBinding binding) { super(binding.getRoot()); this.binding = binding; }
        }
    }

    interface OnDateClickListener { void onDateClick(Date date); }

    private class TimelineAdapter extends RecyclerView.Adapter<TimelineAdapter.ViewHolder> {
        private final List<String> timeSlots = new ArrayList<>();
        private List<Booking> bookings = new ArrayList<>();
        private List<RoutineItem> routines = new ArrayList<>();

        TimelineAdapter() {
            timeSlots.addAll(Arrays.asList(Constants.CLASS_TIME_SLOTS));
        }

        void setBookings(List<Booking> bookings) {
            this.bookings = bookings != null ? bookings : new ArrayList<>();
            notifyDataSetChanged();
        }

        void setRoutines(List<RoutineItem> routines) {
            this.routines = routines != null ? routines : new ArrayList<>();
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new ViewHolder(com.bravo42.crpilot.databinding.ItemTimelineBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            String slotRange = timeSlots.get(position);
            int slotMinutes = Constants.timeToMinutes(slotRange);
            holder.binding.tvTimeSlot.setText(slotRange);
            
            RoutineItem activeRoutine = null;
            Booking activeBooking = null;

            if (slotMinutes != -1) {
                for (RoutineItem r : routines) {
                    // CRITICAL FIX: Ensure routine belongs to THIS room only
                    if (!isSameRoom(r)) continue;

                    int startMin = Constants.timeToMinutes(r.getStartTime());
                    // Use preferEnd = true for ranges like "08:00 - 08:50"
                    int endMin = Constants.timeToMinutes(r.getEndTime(), true); 

                    if (startMin != -1 && endMin != -1 && slotMinutes >= startMin && slotMinutes < endMin) {
                        activeRoutine = r;
                        break;
                    }
                }

                if (activeRoutine == null) {
                    for (Booking b : bookings) {
                        String status = b.getStatus();
                        if ("Cancelled".equalsIgnoreCase(status)
                                || "Declined".equalsIgnoreCase(status)
                                || "Rejected".equalsIgnoreCase(status)
                                || "Completed".equalsIgnoreCase(status)) {
                            continue;
                        }
                        
                        int startMin = Constants.timeToMinutes(b.getStartTime());
                        int endMin = Constants.timeToMinutes(b.getEndTime());
                        if (startMin != -1 && endMin != -1 && slotMinutes >= startMin && slotMinutes < endMin) {
                            activeBooking = b;
                            break;
                        }
                    }
                }
            }
            
            if (activeRoutine != null) {
                holder.binding.viewStatusBg.setBackgroundResource(R.drawable.bg_filter_outline);
                holder.binding.viewStatusBg.setAlpha(0.15f);
                String course = activeRoutine.getCourseName() != null ? activeRoutine.getCourseName() : "Class";
                holder.binding.tvStatusLabel.setText(course);
                holder.binding.tvStatusLabel.setTextColor(getResources().getColor(R.color.danger_red));
                StringBuilder details = new StringBuilder();
                if (activeRoutine.getTeacherName() != null) details.append(activeRoutine.getTeacherName());
                if (activeRoutine.getLevel() != null && activeRoutine.getTerm() != null) {
                    if (details.length() > 0) details.append("\n");
                    details.append(activeRoutine.getLevel()).append(" ").append(activeRoutine.getTerm());
                }
                holder.binding.tvBookedBy.setText(details.length() > 0 ? details.toString() : "Occupied");
            } else if (activeBooking != null) {
                holder.binding.viewStatusBg.setBackgroundResource(R.drawable.bg_filter_outline);
                holder.binding.viewStatusBg.setAlpha(0.1f);
                holder.binding.tvStatusLabel.setText("Booked (Extra)");
                holder.binding.tvStatusLabel.setTextColor(Color.parseColor("#FF9800"));
                holder.binding.tvBookedBy.setText(activeBooking.getPurpose());
            } else {
                holder.binding.viewStatusBg.setBackgroundResource(R.drawable.bg_filter_green);
                holder.binding.viewStatusBg.setAlpha(0.2f);
                holder.binding.tvStatusLabel.setText("Available");
                holder.binding.tvStatusLabel.setTextColor(getResources().getColor(R.color.stat_green));
                holder.binding.tvBookedBy.setText("---");
            }
        }

        @Override
        public int getItemCount() { return timeSlots.size(); }
        class ViewHolder extends RecyclerView.ViewHolder {
            com.bravo42.crpilot.databinding.ItemTimelineBinding binding;
            ViewHolder(com.bravo42.crpilot.databinding.ItemTimelineBinding binding) { super(binding.getRoot()); this.binding = binding; }
        }
    }
}
