package com.bravo42.crpilot.ui.dashboard;

import android.app.AlertDialog;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bravo42.crpilot.R;
import com.bravo42.crpilot.databinding.ActivityDashboardBinding;
import com.bravo42.crpilot.model.Booking;
import com.bravo42.crpilot.ui.bookings.BookingHistoryActivity;
import com.bravo42.crpilot.ui.crdirectory.CRListActivity;
import com.bravo42.crpilot.ui.profile.ProfileActivity;
import com.bravo42.crpilot.ui.rooms.BookRoomActivity;
import com.bravo42.crpilot.ui.rooms.RoomsActivity;
import com.bravo42.crpilot.ui.teachers.TeacherListActivity;
import com.bravo42.crpilot.model.Room;
import com.bravo42.crpilot.utils.BottomNavHelper;
import com.bravo42.crpilot.utils.Constants;
import com.bravo42.crpilot.utils.SessionManager;
import com.bravo42.crpilot.viewmodel.BookingViewModel;
import com.bravo42.crpilot.viewmodel.NotificationViewModel;
import com.bravo42.crpilot.viewmodel.RoomViewModel;
import com.bravo42.crpilot.viewmodel.TeacherViewModel;

import java.io.File;
import java.util.ArrayList;
import java.util.Calendar;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity {
    private static final long REFRESH_INTERVAL_MS = 15_000L; 
    private static long lastDashboardDataRefreshAt = 0L;

    private ActivityDashboardBinding binding;
    private NotificationViewModel notificationViewModel;
    private BookingViewModel bookingViewModel;
    private RoomViewModel roomViewModel;
    private TeacherViewModel teacherViewModel;
    private NotificationAdapter notificationAdapter;
    private SessionManager sessionManager;
    private Booking activeBooking1;
    private Booking activeBooking2;
    private Booking activeBooking3;
    
    private List<Room> latestRooms = null;
    private List<Booking> todaysAllBookings = null;

    private final Handler greetingHandler = new Handler(Looper.getMainLooper());
    private final Runnable greetingRefreshRunnable = new Runnable() {
        @Override
        public void run() {
            updateUI();
            refreshDashboardDataIfNeeded(true);
            greetingHandler.postDelayed(this, 60_000L);
        }
    };

    // Cycle variables for Current Booking stat card
    private List<Booking> activeBookingsForCycle = new ArrayList<>();
    private int activeBookingCycleIndex = 0;
    private final Handler cycleHandler = new Handler(Looper.getMainLooper());
    private Runnable cycleRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        overridePendingTransition(0, 0);
        binding = ActivityDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(this);
        notificationViewModel = new ViewModelProvider(this).get(NotificationViewModel.class);
        bookingViewModel = new ViewModelProvider(this).get(BookingViewModel.class);
        roomViewModel = new ViewModelProvider(this).get(RoomViewModel.class);
        teacherViewModel = new ViewModelProvider(this).get(TeacherViewModel.class);

        setupNotificationDrawer();
        setupBottomNavigation();
        setupHomeLogic();
        
        updateUI();
        observeBookings();
        observeRooms();
        observeTeachers();
        observeNotifications();
        refreshDashboardDataIfNeeded(true);
        runDashboardEntranceAnimation();
    }

    private void setupHomeLogic() {
        binding.btnNotification.setOnClickListener(v -> openNotificationDrawer());

        binding.statFreeRooms.setOnClickListener(v -> {
            startActivity(new Intent(this, RoomsActivity.class));
        });

        binding.statActiveBooking.setOnClickListener(v -> {
            startActivity(new Intent(this, BookingHistoryActivity.class));
        });

        binding.layoutUserProfile.setOnClickListener(v -> {
            startActivity(new Intent(this, ProfileActivity.class));
        });

        binding.btnCancelActiveBooking.setOnClickListener(v -> {
            if (activeBooking1 != null) showCancelConfirmationDialog(activeBooking1);
        });

        binding.btnCancelActiveBooking2.setOnClickListener(v -> {
            if (activeBooking2 != null) showCancelConfirmationDialog(activeBooking2);
        });

        binding.btnCancelActiveBooking3.setOnClickListener(v -> {
            if (activeBooking3 != null) showCancelConfirmationDialog(activeBooking3);
        });

        binding.btnReadMoreAnnouncement.setOnClickListener(v -> {
            Toast.makeText(this, "No live announcement available", Toast.LENGTH_SHORT).show();
        });

        binding.btnBookNowRoom210.setEnabled(false);
        binding.btnBookNowRoom402.setEnabled(false);
        binding.btnReadMoreAnnouncement.setEnabled(false);
    }

    private void runDashboardEntranceAnimation() {
        View[] animatedViews = new View[] {
                binding.topBar,
                binding.layoutUserProfile,
                binding.statFreeRooms,
                binding.statFreeTeachers,
                binding.statActiveBooking,
                binding.statTodaysBookings,
                binding.layoutActiveBookingsContainer
        };

        for (int i = 0; i < animatedViews.length; i++) {
            View view = animatedViews[i];
            if (view == null) continue;
            view.setAlpha(0f);
            view.setTranslationY(30f);
            view.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(420)
                    .setStartDelay(70L * i)
                    .start();
        }

        ObjectAnimator pulseAnimator = ObjectAnimator.ofPropertyValuesHolder(
                binding.btnNotification,
                PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 1.05f, 1f),
                PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 1.05f, 1f)
        );
        pulseAnimator.setStartDelay(800);
        pulseAnimator.setDuration(900);
        pulseAnimator.start();
    }

    private void openBookingForRoom(Room room) {
        Intent intent = new Intent(this, BookRoomActivity.class);
        intent.putExtra("room_id", room.getId());
        intent.putExtra("room_number", room.getRoomNumber());
        intent.putExtra("building_name", room.getBuildingName());
        intent.putExtra("room_capacity", room.getCapacity());
        startActivity(intent);
    }

    private void showCancelConfirmationDialog(Booking booking) {
        new AlertDialog.Builder(this)
                .setTitle("Cancel Booking")
                .setMessage("Are you sure you want to cancel this booking?")
                .setPositiveButton("Yes, Cancel", (dialog, which) -> {
                    cancelBooking(booking);
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void cancelBooking(Booking booking) {
        if (booking != null) {
            bookingViewModel.cancelBooking(booking);
        }
    }

    private void observeNotifications() {
        notificationViewModel.getNotifications().observe(this, notifications -> {
            int unreadCount = notificationViewModel.getUnreadCount();
            binding.tvNotificationBadge.setVisibility(unreadCount > 0 ? View.VISIBLE : View.GONE);
            bindAnnouncement(notifications);
        });
    }

    private void observeRooms() {
        roomViewModel.getAllRooms().observe(this, rooms -> {
            latestRooms = rooms;
            filterAndDisplayAvailableRooms();
        });
    }

    private void observeTeachers() {
        teacherViewModel.getTeachers().observe(this, teachers -> {
            if (teachers == null) return;
            binding.tvFreeTeachersCount.setText(String.format(Locale.getDefault(), "%d Listed", teachers.size()));
        });
    }

    private void observeBookings() {
        bookingViewModel.getAllBookings().observe(this, bookings -> {
            bookingViewModel.completeExpiredUserBookings(bookings);
            List<Booking> userDashboardBookings = new ArrayList<>();

            if (bookings != null) {
                for (Booking booking : bookings) {
                    if (shouldShowUserBookingOnDashboard(booking)) {
                        userDashboardBookings.add(booking);
                    }
                }
            }

            binding.tvActiveBookingsCount.setText(String.format(Locale.getDefault(), "%d Bookings", userDashboardBookings.size()));
            if (userDashboardBookings.isEmpty()) {
                stopActiveBookingCycle();
            } else {
                startActiveBookingCycle(userDashboardBookings);
            }

            if (!userDashboardBookings.isEmpty()) {
                activeBooking1 = userDashboardBookings.get(0);
                updateActiveBookingUI(activeBooking1, 1);
                
                if (userDashboardBookings.size() > 1) {
                    activeBooking2 = userDashboardBookings.get(1);
                    updateActiveBookingUI(activeBooking2, 2);
                } else {
                    activeBooking2 = null;
                }

                if (userDashboardBookings.size() > 2) {
                    activeBooking3 = userDashboardBookings.get(2);
                    updateActiveBookingUI(activeBooking3, 3);
                } else {
                    activeBooking3 = null;
                }
            } else {
                activeBooking1 = null;
                activeBooking2 = null;
                activeBooking3 = null;
            }
            binding.layoutActiveBookingsContainer.setVisibility(View.GONE);
            binding.tvNoActiveBooking.setVisibility(View.GONE);
        });

        bookingViewModel.getDateBookings().observe(this, bookings -> {
            todaysAllBookings = bookings;
            filterAndDisplayAvailableRooms();
        });

        bookingViewModel.getActionState().observe(this, message -> {
            if (message != null && !message.isEmpty()) Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        });

        bookingViewModel.getErrorState().observe(this, error -> {
            if (error != null && !error.isEmpty()) Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
        });
    }

    private boolean isBookingActive(Booking b) {
        if (b == null) return false;
        String status = b.getStatus();
        if (status == null || status.trim().isEmpty()) return true;
        String s = status.toLowerCase(Locale.US).trim();
        // Very lenient status check
        return !s.equals("cancelled") && !s.equals("declined") && !s.equals("rejected") && !s.equals("completed");
    }

    private boolean shouldShowUserBookingOnDashboard(Booking booking) {
        if (booking == null) return false;
        String status = booking.getStatus();
        boolean hasVisibleStatus = status == null
                || (!"Cancelled".equalsIgnoreCase(status)
                && !"Declined".equalsIgnoreCase(status)
                && !"Rejected".equalsIgnoreCase(status)
                && !"Completed".equalsIgnoreCase(status));
        return hasVisibleStatus && !hasBookingEnded(booking);
    }

    private boolean hasBookingEnded(Booking booking) {
        String bookingDate = booking.getDate();
        String endTime = booking.getEndTime();
        if (bookingDate == null || endTime == null) return false;

        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        String normalizedDate = bookingDate.trim();
        if (normalizedDate.compareTo(today) < 0) return true;
        if (!normalizedDate.startsWith(today)) return false;

        int nowMinutes = com.bravo42.crpilot.utils.Constants.timeToMinutes(new SimpleDateFormat("HH:mm", Locale.US).format(new Date()));
        int endMinutes = com.bravo42.crpilot.utils.Constants.timeToMinutes(endTime, true);
        return nowMinutes != -1 && endMinutes != -1 && nowMinutes >= endMinutes;
    }

    private boolean isDateToday(String dateStr, String todayStr) {
        if (dateStr == null || dateStr.trim().isEmpty() || todayStr == null) return false;
        
        String d = dateStr.trim().replace("/", "-").replace(".", "-");
        // Direct match (including yyyy-MM-dd)
        if (d.startsWith(todayStr)) return true;

        try {
            String[] dParts = d.split("-");
            String[] tParts = todayStr.split("-");
            
            if (dParts.length >= 3 && tParts.length >= 3) {
                int dDay, dMonth, dYear;
                int tDay, tMonth, tYear;

                // Detect format by first part length
                if (dParts[0].length() == 4) { // yyyy-MM-dd
                    dYear = Integer.parseInt(dParts[0]);
                    dMonth = Integer.parseInt(dParts[1]);
                    dDay = Integer.parseInt(dParts[2].substring(0, Math.min(2, dParts[2].length())));
                } else { // dd-MM-yyyy
                    dDay = Integer.parseInt(dParts[0]);
                    dMonth = Integer.parseInt(dParts[1]);
                    dYear = Integer.parseInt(dParts[2].substring(0, 4));
                }

                // todayStr is always yyyy-MM-dd from our SimpleDateFormat
                tYear = Integer.parseInt(tParts[0]);
                tMonth = Integer.parseInt(tParts[1]);
                tDay = Integer.parseInt(tParts[2]);

                return dDay == tDay && dMonth == tMonth && dYear == tYear;
            }
        } catch (Exception ignored) {}
        
        return false;
    }

    private void startActiveBookingCycle(List<Booking> bookings) {
        if (cycleRunnable != null) {
            cycleHandler.removeCallbacks(cycleRunnable);
        }
        activeBookingsForCycle = new ArrayList<>(bookings);
        activeBookingCycleIndex = 0;

        if (bookings.isEmpty()) {
            stopActiveBookingCycle();
            return;
        }

        updateStatCardUI(bookings.get(0));
        animateActiveSlotCard();
        if (bookings.size() <= 1) return;

        activeBookingCycleIndex = 1;
        cycleRunnable = new Runnable() {
            @Override
            public void run() {
                if (activeBookingsForCycle == null || activeBookingsForCycle.isEmpty()) return;
                
                if (activeBookingCycleIndex >= activeBookingsForCycle.size()) {
                    activeBookingCycleIndex = 0;
                }
                
                Booking next = activeBookingsForCycle.get(activeBookingCycleIndex);
                
                binding.tvStatActiveRoom.animate().alpha(0f).translationY(-8f).setDuration(250).start();
                binding.tvStatActiveTime.animate().alpha(0f).translationY(-8f).setDuration(250).withEndAction(() -> {
                    updateStatCardUI(next);
                    binding.tvStatActiveRoom.setTranslationY(8f);
                    binding.tvStatActiveTime.setTranslationY(8f);
                    binding.tvStatActiveRoom.animate().alpha(1f).translationY(0f).setDuration(300).start();
                    binding.tvStatActiveTime.animate().alpha(1f).translationY(0f).setDuration(300).start();
                    animateActiveSlotCard();
                }).start();

                activeBookingCycleIndex = (activeBookingCycleIndex + 1) % activeBookingsForCycle.size();
                cycleHandler.postDelayed(this, 4000L);
            }
        };
        cycleHandler.postDelayed(cycleRunnable, 4000L);
    }

    private void stopActiveBookingCycle() {
        if (cycleRunnable != null) {
            cycleHandler.removeCallbacks(cycleRunnable);
        }
        activeBookingsForCycle.clear();
        activeBookingCycleIndex = 0;
        binding.tvStatActiveTime.setText("Tap to view date wise");
        binding.tvStatActiveRoom.setText("No Booking");
    }

    private void filterAndDisplayAvailableRooms() {
        if (latestRooms == null) return;
        List<Room> availableRooms = roomViewModel.getRealtimeAvailableRooms(latestRooms, todaysAllBookings);
        binding.tvFreeRoomsCount.setText(String.format(Locale.getDefault(), "%d Available", availableRooms.size()));
        bindSuggestedRooms(availableRooms);
    }

    private void updateStatCardUI(Booking booking) {
        String roomDisplay = booking.getRoomNumber();
        if (roomDisplay == null || roomDisplay.isEmpty()) roomDisplay = booking.getRoomId();
        if (roomDisplay != null && !roomDisplay.startsWith("Room ")) roomDisplay = "Room " + roomDisplay;
        String dateDisplay = booking.getDate() != null ? booking.getDate() : "No date";
        String startTime = booking.getStartTime() != null ? booking.getStartTime() : "--:--";
        String endTime = booking.getEndTime() != null ? booking.getEndTime() : "--:--";
        binding.tvStatActiveRoom.setText(roomDisplay);
        binding.tvStatActiveTime.setText(dateDisplay + " | " + startTime + "-" + endTime);
    }

    private void animateActiveSlotCard() {
        binding.statActiveBooking.animate().cancel();
        binding.statActiveBooking.setAlpha(1f);
        binding.statActiveBooking.setScaleX(0.98f);
        binding.statActiveBooking.setScaleY(0.98f);
        binding.statActiveBooking.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(260)
                .start();
    }

    private void updateActiveBookingUI(Booking booking, int cardIndex) {
        String roomDisplay = booking.getRoomNumber();
        if (roomDisplay == null || roomDisplay.isEmpty()) roomDisplay = booking.getRoomId();
        if (roomDisplay != null && !roomDisplay.startsWith("Room ")) roomDisplay = "Room " + roomDisplay;
        
        String timeDisplay = (booking.getStartTime() != null ? booking.getStartTime() : "--:--") + " - " + (booking.getEndTime() != null ? booking.getEndTime() : "--:--");
        String dateDisplay = booking.getDate() != null ? booking.getDate() : new SimpleDateFormat("MMMM dd, yyyy", Locale.US).format(new Date());
        String purposeDisplay = (booking.getPurpose() != null && !booking.getPurpose().isEmpty()) ? booking.getPurpose() : "Booking for " + roomDisplay;

        if (cardIndex == 1) {
            binding.tvActiveBookingRoom.setText(roomDisplay);
            binding.tvActiveBookingTime.setText(timeDisplay);
            binding.tvActiveBookingStatus.setText(booking.getStatus());
            binding.tvActiveBookingDate.setText(dateDisplay);
            binding.tvActiveBookingPurposeDetail.setText(purposeDisplay);
        } else if (cardIndex == 2) {
            binding.tvActiveBookingRoom2.setText(roomDisplay);
            binding.tvActiveBookingTime2.setText(timeDisplay);
            binding.tvActiveBookingStatus2.setText(booking.getStatus());
            binding.tvActiveBookingDate2.setText(dateDisplay);
            binding.tvActiveBookingPurposeDetail2.setText(purposeDisplay);
        } else if (cardIndex == 3) {
            binding.tvActiveBookingRoom3.setText(roomDisplay);
            binding.tvActiveBookingTime3.setText(timeDisplay);
            binding.tvActiveBookingStatus3.setText(booking.getStatus());
            binding.tvActiveBookingDate3.setText(dateDisplay);
            binding.tvActiveBookingPurposeDetail3.setText(purposeDisplay);
        }
    }

    private void updateUI() {
        String name = sessionManager.getUserDetail("name", "User");
        String dept = sessionManager.getUserDetail("department", "CSE");
        String level = sessionManager.getUserDetail("level", "4");
        String term = sessionManager.getUserDetail("term", "2");
        String section = sessionManager.getUserDetail("section", "A");
        String imagePath = sessionManager.getUserDetail("profile_image_path", null);

        binding.tvDashboardName.setText(String.format("%s, %s", getRealtimeGreeting(), name));
        binding.tvDashboardDept.setText(String.format("%s, Level %s Term %s (%s)", dept, level, term, section));

        if (imagePath != null) {
            File imgFile = new File(imagePath);
            if (imgFile.exists()) {
                Bitmap myBitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
                binding.ivDashboardProfile.setImageBitmap(myBitmap);
                binding.ivDashboardProfile.setColorFilter(null);
            }
        }
    }

    private void bindSuggestedRooms(List<Room> availableRooms) {
        if (availableRooms == null || availableRooms.isEmpty()) {
            binding.tvSuggestedRoomPrimary.setText("No room suggestion");
            binding.tvSuggestedRoomPrimaryMeta.setText("No available room found right now");
            binding.tvSuggestedRoomSecondary.setText("No room suggestion");
            binding.tvSuggestedRoomSecondaryMeta.setText("No available room found right now");
            binding.btnBookNowRoom210.setEnabled(false);
            binding.btnBookNowRoom402.setEnabled(false);
            return;
        }

        Room primary = availableRooms.get(0);
        binding.tvSuggestedRoomPrimary.setText(String.format("Room %s", primary.getRoomNumber()));
        binding.tvSuggestedRoomPrimaryMeta.setText(String.format(Locale.getDefault(), "%d Seats | %s", primary.getCapacity(), primary.getBuildingName()));
        binding.btnBookNowRoom210.setEnabled(true);
        binding.btnBookNowRoom210.setText("Book");
        binding.btnBookNowRoom210.setOnClickListener(v -> openBookingForRoom(primary));

        if (availableRooms.size() > 1) {
            Room secondary = availableRooms.get(1);
            binding.tvSuggestedRoomSecondary.setText(String.format("Room %s", secondary.getRoomNumber()));
            binding.tvSuggestedRoomSecondaryMeta.setText(String.format(Locale.getDefault(), "%d Seats | %s", secondary.getCapacity(), secondary.getBuildingName()));
            binding.btnBookNowRoom402.setEnabled(true);
            binding.btnBookNowRoom402.setText("Book");
            binding.btnBookNowRoom402.setOnClickListener(v -> openBookingForRoom(secondary));
        } else {
            binding.tvSuggestedRoomSecondary.setText("No second suggestion");
            binding.tvSuggestedRoomSecondaryMeta.setText("Only one room is currently available");
            binding.btnBookNowRoom402.setEnabled(false);
            binding.btnBookNowRoom402.setText("Unavailable");
        }
    }

    private void bindAnnouncement(List<com.bravo42.crpilot.model.Notification> notifications) {
        if (notifications == null || notifications.isEmpty()) {
            binding.tvAnnouncementTitle.setText("No announcement available");
            binding.tvAnnouncementBody.setText("Admin announcements and reminders will appear here.");
            binding.btnReadMoreAnnouncement.setText("No announcement");
            binding.btnReadMoreAnnouncement.setEnabled(false);
            return;
        }

        com.bravo42.crpilot.model.Notification latest = notifications.get(0);
        binding.tvAnnouncementTitle.setText(latest.getTitle() != null ? latest.getTitle() : "Latest update");
        binding.tvAnnouncementBody.setText(latest.getMessage() != null ? latest.getMessage() : "No details available.");
        binding.btnReadMoreAnnouncement.setText("Latest update");
        binding.btnReadMoreAnnouncement.setEnabled(true);
    }

    private void setupNotificationDrawer() {
        notificationAdapter = new NotificationAdapter();
        binding.notificationDrawer.rvNotifications.setLayoutManager(new LinearLayoutManager(this));
        binding.notificationDrawer.rvNotifications.setAdapter(notificationAdapter);

        notificationAdapter.setOnNotificationClickListener(notification -> {
            notificationViewModel.markAsRead(notification.getId());
        });

        binding.notificationDrawer.btnClearAll.setOnClickListener(v -> notificationViewModel.clearAll());

        binding.notificationDrawer.tabAll.setOnClickListener(v -> {
            updateTabUI(binding.notificationDrawer.tabAll);
            notificationViewModel.applyFilter("ALL");
        });
        binding.notificationDrawer.tabBookings.setOnClickListener(v -> {
            updateTabUI(binding.notificationDrawer.tabBookings);
            notificationViewModel.applyFilter("BOOKINGS");
        });
        binding.notificationDrawer.tabAnnouncements.setOnClickListener(v -> {
            updateTabUI(binding.notificationDrawer.tabAnnouncements);
            notificationViewModel.applyFilter("ANNOUNCEMENTS");
        });
    }

    private void updateTabUI(TextView activeTab) {
        resetTabStyle(binding.notificationDrawer.tabAll);
        resetTabStyle(binding.notificationDrawer.tabBookings);
        resetTabStyle(binding.notificationDrawer.tabAnnouncements);
        activeTab.setBackgroundResource(R.drawable.bg_btn_blue);
        activeTab.setTextColor(getResources().getColor(R.color.white));
    }

    private void resetTabStyle(TextView tab) {
        tab.setBackgroundResource(R.drawable.bg_inner_card);
        tab.setTextColor(getResources().getColor(R.color.text_secondary));
    }

    private void setupBottomNavigation() {
        BottomNavHelper.updateBottomNavUI(binding.bottomNav, "HOME");
        BottomNavHelper.setupNavigation(binding.bottomNav, this);
    }

    public void openNotificationDrawer() {
        if (binding.drawerLayout != null) binding.drawerLayout.openDrawer(GravityCompat.END);
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateUI();
        greetingHandler.removeCallbacks(greetingRefreshRunnable);
        greetingHandler.postDelayed(greetingRefreshRunnable, 60_000L);
        refreshDashboardDataIfNeeded(true);
    }

    @Override
    protected void onPause() {
        super.onPause();
        greetingHandler.removeCallbacks(greetingRefreshRunnable);
        cycleHandler.removeCallbacks(cycleRunnable);
    }

    private void refreshDashboardDataIfNeeded(boolean force) {
        long now = System.currentTimeMillis();
        if (force || now - lastDashboardDataRefreshAt > REFRESH_INTERVAL_MS) {
            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
            notificationViewModel.refreshNotifications(sessionManager.getUserDetail(Constants.KEY_USER_ID, ""));
            roomViewModel.refreshRooms();
            teacherViewModel.refreshTeachers();
            bookingViewModel.refreshUserBookings();
            bookingViewModel.refreshBookingsForDate(today);
            lastDashboardDataRefreshAt = now;
        }
    }

    private String getRealtimeGreeting() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour < 12) return "Good Morning";
        if (hour < 17) return "Good Afternoon";
        if (hour < 21) return "Good Evening";
        return "Good Night";
    }

    @Override
    public void onBackPressed() {
        if (binding.drawerLayout != null && binding.drawerLayout.isDrawerOpen(GravityCompat.END)) {
            binding.drawerLayout.closeDrawer(GravityCompat.END);
        } else {
            super.onBackPressed();
        }
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(0, 0);
    }
}
