package com.bravo42.crpilot.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.bravo42.crpilot.model.Notification;
import com.bravo42.crpilot.repository.NotificationRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class NotificationViewModel extends AndroidViewModel {
    private final NotificationRepository repository;
    private final MutableLiveData<List<Notification>> allNotifications = new MutableLiveData<>(new java.util.ArrayList<>());
    private final MutableLiveData<List<Notification>> filteredNotifications = new MutableLiveData<>(new java.util.ArrayList<>());
    private String currentFilter = "ALL";

    public NotificationViewModel(@NonNull Application application) {
        super(application);
        repository = new NotificationRepository(application);
        repository.getNotifications().observeForever(notifications -> {
            allNotifications.setValue(notifications != null ? notifications : new java.util.ArrayList<>());
            applyFilter(currentFilter);
        });
    }

    public LiveData<String> getErrorState() {
        return repository.getErrorState();
    }

    public void refreshNotifications(String userId) {
        repository.refreshNotifications(userId);
    }

    public LiveData<List<Notification>> getNotifications() {
        return filteredNotifications;
    }

    public void applyFilter(String filter) {
        currentFilter = filter;
        List<Notification> all = allNotifications.getValue();
        if (all == null) return;

        if (filter.equals("ALL")) {
            filteredNotifications.setValue(new ArrayList<>(all));
        } else if (filter.equals("BOOKINGS")) {
            filteredNotifications.setValue(all.stream()
                    .filter(n -> n.getType() == Notification.Type.BOOKING_CONFIRMED || n.getType() == Notification.Type.REMINDER || n.getType() == Notification.Type.CONFLICT_ALERT)
                    .collect(Collectors.toList()));
        } else if (filter.equals("ANNOUNCEMENTS")) {
            filteredNotifications.setValue(all.stream()
                    .filter(n -> n.getType() == Notification.Type.ADMIN_ANNOUNCEMENT)
                    .collect(Collectors.toList()));
        }
    }

    public void markAsRead(String id) {
        List<Notification> all = allNotifications.getValue();
        if (all != null) {
            for (Notification n : all) {
                if (n.getId().equals(id)) {
                    n.setRead(true);
                    break;
                }
            }
            allNotifications.setValue(all);
            applyFilter(currentFilter);
        }
    }

    public void clearAll() {
        allNotifications.setValue(new java.util.ArrayList<>());
        filteredNotifications.setValue(new java.util.ArrayList<>());
    }

    public int getUnreadCount() {
        List<Notification> all = allNotifications.getValue();
        if (all == null) return 0;
        return (int) all.stream().filter(n -> !n.isRead()).count();
    }
}
