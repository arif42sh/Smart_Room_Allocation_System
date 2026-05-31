package com.bravo42.crpilot.ui.bookings;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bravo42.crpilot.adapter.BookingAdapter;
import com.bravo42.crpilot.databinding.ActivityBookingHistoryBinding;
import com.bravo42.crpilot.model.Booking;
import com.bravo42.crpilot.viewmodel.BookingViewModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BookingHistoryActivity extends AppCompatActivity {
    private ActivityBookingHistoryBinding binding;
    private BookingViewModel bookingViewModel;
    private BookingAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityBookingHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupToolbar();
        setupRecyclerView();
        setupViewModel();
        setupRefresh();
    }

    private void setupToolbar() {
        binding.btnBack.setOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        adapter = new BookingAdapter(new ArrayList<>(), this::showCancelConfirmation);
        binding.rvBookingHistory.setLayoutManager(new LinearLayoutManager(this));
        binding.rvBookingHistory.setAdapter(adapter);
    }

    private void setupRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener(() -> {
            bookingViewModel.refreshUserBookings();
        });
    }

    private void setupViewModel() {
        bookingViewModel = new ViewModelProvider(this).get(BookingViewModel.class);
        
        binding.progressBar.setVisibility(View.VISIBLE);
        
        bookingViewModel.getAllBookings().observe(this, bookings -> {
            binding.progressBar.setVisibility(View.GONE);
            binding.swipeRefreshLayout.setRefreshing(false);
            bookingViewModel.completeExpiredUserBookings(bookings);
            
            if (bookings != null && !bookings.isEmpty()) {
                List<Booking> filteredBookings = new ArrayList<>();
                for (Booking booking : bookings) {
                    // Filter out Cancelled and Declined bookings as requested
                    if (!"Cancelled".equalsIgnoreCase(booking.getStatus()) && 
                        !"Declined".equalsIgnoreCase(booking.getStatus())) {
                        filteredBookings.add(booking);
                    }
                }

                if (filteredBookings.isEmpty()) {
                    showEmptyState();
                } else {
                    // Sort by date descending (latest first)
                    Collections.sort(filteredBookings, (b1, b2) -> {
                        if (b1.getDate() == null || b2.getDate() == null) return 0;
                        return b2.getDate().compareTo(b1.getDate());
                    });
                    
                    hideEmptyState();
                    adapter.setBookings(filteredBookings);
                }
            } else {
                showEmptyState();
            }
        });

        bookingViewModel.getActionState().observe(this, message -> {
            if (message != null && !message.isEmpty()) {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            }
        });

        bookingViewModel.refreshUserBookings();
    }

    private void showCancelConfirmation(Booking booking) {
        new AlertDialog.Builder(this)
                .setTitle("Cancel Booking")
                .setMessage("Are you sure you want to cancel this booking?")
                .setPositiveButton("Yes, Cancel", (dialog, which) -> {
                    bookingViewModel.cancelBooking(booking);
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void showEmptyState() {
        binding.rvBookingHistory.setVisibility(View.GONE);
        binding.layoutEmptyBookings.setVisibility(View.VISIBLE);
    }

    private void hideEmptyState() {
        binding.rvBookingHistory.setVisibility(View.VISIBLE);
        binding.layoutEmptyBookings.setVisibility(View.GONE);
    }
}
