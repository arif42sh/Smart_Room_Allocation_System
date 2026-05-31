package com.bravo42.crpilot.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.bravo42.crpilot.model.Booking;
import com.bravo42.crpilot.model.Room;
import com.bravo42.crpilot.repository.RoomRepository;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class RoomViewModel extends AndroidViewModel {
    private final RoomRepository repository;

    public RoomViewModel(@NonNull Application application) {
        super(application);
        repository = new RoomRepository(application);
    }

    public LiveData<List<Room>> getAllRooms() {
        return repository.getRooms();
    }

    public LiveData<Boolean> getLoadingState() {
        return repository.getLoadingState();
    }

    public LiveData<String> getErrorState() {
        return repository.getErrorState();
    }

    public void refreshRooms() {
        repository.refreshRooms();
    }

    private int timeToMinutes(String time) {
        if (time == null || !time.contains(":")) return -1;
        try {
            String trimmed = time.trim();
            String[] parts = trimmed.split(":");
            int hours = Integer.parseInt(parts[0].replaceAll("[^0-9]", ""));
            String minPart = parts[1].length() >= 2 ? parts[1].substring(0, 2) : parts[1];
            int minutes = Integer.parseInt(minPart.replaceAll("[^0-9]", ""));
            
            String upper = trimmed.toUpperCase();
            if (upper.contains("PM") && hours < 12) hours += 12;
            else if (upper.contains("AM") && hours == 12) hours = 0;
            
            return hours * 60 + minutes;
        } catch (Exception e) {
            return -1;
        }
    }

    public List<Room> getRealtimeAvailableRooms(List<Room> rooms, List<Booking> allBookings) {
        if (rooms == null) return java.util.Collections.emptyList();
        
        // Always use Locale.US for comparing with API/DB date strings to avoid non-ASCII digit issues
        SimpleDateFormat sdfDate = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        SimpleDateFormat sdfTime = new SimpleDateFormat("HH:mm", Locale.US);
        String currentDate = sdfDate.format(new Date());
        String currentTimeStr = sdfTime.format(new Date());
        int currentMinutes = timeToMinutes(currentTimeStr);

        return rooms.stream().filter(room -> {
            if (!room.isAvailable()) return false;

            if (allBookings != null) {
                for (Booking booking : allBookings) {
                    String bDate = booking.getDate();
                    // Use startsWith for flexibility with timestamp strings
                    if (room.getId().equals(booking.getRoomId()) && 
                        bDate != null && bDate.trim().startsWith(currentDate)) {
                        
                        String status = booking.getStatus();
                        if (status != null && (status.equalsIgnoreCase("Cancelled") || status.equalsIgnoreCase("Declined") || status.equalsIgnoreCase("Rejected") || status.equalsIgnoreCase("Completed"))) {
                            continue;
                        }

                        int startMinutes = timeToMinutes(booking.getStartTime());
                        int endMinutes = timeToMinutes(booking.getEndTime());

                        if (currentMinutes != -1 && startMinutes != -1 && endMinutes != -1) {
                            if (currentMinutes >= startMinutes && currentMinutes < endMinutes) {
                                return false; 
                            }
                        }
                    }
                }
            }
            return true;
        }).collect(Collectors.toList());
    }

    public List<Room> searchRooms(List<Room> rooms, String query) {
        if (rooms == null) return java.util.Collections.emptyList();
        if (query == null || query.trim().isEmpty()) return rooms;

        String normalized = query.toLowerCase(Locale.getDefault());
        return rooms.stream()
                .filter(room ->
                        (room.getRoomNumber() != null && room.getRoomNumber().toLowerCase(Locale.getDefault()).contains(normalized))
                                || (room.getBuildingName() != null && room.getBuildingName().toLowerCase(Locale.getDefault()).contains(normalized))
                                || (room.getRoomType() != null && room.getRoomType().toLowerCase(Locale.getDefault()).contains(normalized))
                                || (room.getFeatureSummary() != null && room.getFeatureSummary().toLowerCase(Locale.getDefault()).contains(normalized))
                )
                .collect(Collectors.toList());
    }
}
