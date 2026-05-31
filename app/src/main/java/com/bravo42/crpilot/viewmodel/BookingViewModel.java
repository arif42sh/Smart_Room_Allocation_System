package com.bravo42.crpilot.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.bravo42.crpilot.model.Booking;
import com.bravo42.crpilot.repository.BookingRepository;
import com.bravo42.crpilot.utils.Constants;
import com.bravo42.crpilot.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class BookingViewModel extends AndroidViewModel {
    private final BookingRepository repository;
    private final String currentUserId;
    private final MutableLiveData<String> actionState = new MutableLiveData<>();
    private final Set<String> autoCompletedBookingIds = new HashSet<>();

    public BookingViewModel(@NonNull Application application) {
        super(application);
        repository = new BookingRepository(application);
        SessionManager sessionManager = new SessionManager(application);
        currentUserId = sessionManager.getUserDetail(Constants.KEY_USER_ID, "");
        refreshUserBookings();
    }

    public LiveData<List<Booking>> getAllBookings() {
        return repository.getUserBookings();
    }

    public LiveData<List<Booking>> getDateBookings() {
        return repository.getDateBookings();
    }

    public LiveData<List<Booking>> getRoomBookings() {
        return repository.getRoomBookings();
    }

    public LiveData<String> getErrorState() {
        return repository.getErrorState();
    }

    public LiveData<String> getActionState() {
        return actionState;
    }

    public void refreshUserBookings() {
        if (currentUserId != null && !currentUserId.isEmpty()) {
            repository.refreshUserBookings(currentUserId);
        }
    }

    public void refreshBookingsForDate(String date) {
        repository.refreshBookingsForDate(date);
    }

    public void refreshBookingsForRoomAndDate(String roomId, String date) {
        repository.refreshBookingsForRoomAndDate(roomId, date);
    }

    public void createBooking(Booking booking) {
        // Validation: Max 2 bookings per day for a CR
        List<Booking> userBookings = getAllBookings().getValue();
        if (userBookings != null) {
            int dailyBookingCount = 0;
            String bookingDate = booking.getDate();
            
            for (Booking b : userBookings) {
                // Check if the booking is for the same date and not cancelled
                if (bookingDate != null && bookingDate.equals(b.getDate()) && 
                    !"Cancelled".equalsIgnoreCase(b.getStatus()) && 
                    !"Declined".equalsIgnoreCase(b.getStatus())) {
                    dailyBookingCount++;
                }
            }
            
            if (dailyBookingCount >= 2) {
                actionState.postValue("Limit Exceeded! You can book maximum 2 rooms per day.");
                return;
            }
        }

        repository.createBooking(booking, new BookingRepository.BookingActionCallback() {
            @Override
            public void onSuccess(String message) {
                actionState.postValue(message);
                refreshUserBookings();
                if (booking.getDate() != null) {
                    refreshBookingsForDate(booking.getDate());
                }
            }

            @Override
            public void onError(String message) {
                actionState.postValue(message);
            }
        });
    }

    public void cancelBooking(Booking booking) {
        if (booking == null || booking.getId() == null || booking.getId().isEmpty()) {
            actionState.postValue("Booking id is missing");
            return;
        }

        repository.cancelBooking(booking.getId(), new BookingRepository.BookingActionCallback() {
            @Override
            public void onSuccess(String message) {
                actionState.postValue(message);
                refreshUserBookings();
                if (booking != null && booking.getDate() != null) {
                    refreshBookingsForDate(booking.getDate());
                }
            }

            @Override
            public void onError(String message) {
                actionState.postValue(message);
            }
        });
    }

    public void completeExpiredUserBookings(List<Booking> bookings) {
        if (bookings == null) return;

        boolean completedAny = false;
        for (Booking booking : bookings) {
            if (!shouldAutoComplete(booking)) continue;

            autoCompletedBookingIds.add(booking.getId());
            repository.completeBooking(booking.getId());
            completedAny = true;
        }

        if (completedAny) {
            refreshUserBookings();
        }
    }

    private boolean shouldAutoComplete(Booking booking) {
        if (booking == null || booking.getId() == null || booking.getId().isEmpty()) return false;
        if (autoCompletedBookingIds.contains(booking.getId())) return false;

        String status = booking.getStatus();
        if (status != null) {
            String normalizedStatus = status.trim().toLowerCase(Locale.US);
            if (normalizedStatus.equals("cancelled")
                    || normalizedStatus.equals("declined")
                    || normalizedStatus.equals("rejected")
                    || normalizedStatus.equals("completed")) {
                return false;
            }
        }

        return hasBookingEnded(booking);
    }

    private boolean hasBookingEnded(Booking booking) {
        String bookingDate = booking.getDate();
        String endTime = booking.getEndTime();
        if (bookingDate == null || endTime == null) return false;

        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        String normalizedDate = bookingDate.trim();

        if (normalizedDate.compareTo(today) < 0) return true;
        if (!normalizedDate.startsWith(today)) return false;

        String now = new SimpleDateFormat("HH:mm", Locale.US).format(new Date());
        int nowMinutes = Constants.timeToMinutes(now);
        int endMinutes = Constants.timeToMinutes(endTime, true);
        return nowMinutes != -1 && endMinutes != -1 && nowMinutes >= endMinutes;
    }
}
