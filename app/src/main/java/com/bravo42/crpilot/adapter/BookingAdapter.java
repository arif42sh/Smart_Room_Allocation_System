package com.bravo42.crpilot.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bravo42.crpilot.R;
import com.bravo42.crpilot.model.Booking;

import java.util.ArrayList;
import java.util.List;

public class BookingAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int VIEW_TYPE_DATE_HEADER = 0;
    private static final int VIEW_TYPE_BOOKING = 1;

    private List<Booking> bookings;
    private final List<Object> displayItems = new ArrayList<>();
    private OnBookingActionListener listener;

    public interface OnBookingActionListener {
        void onCancelBooking(Booking booking);
    }

    public BookingAdapter(List<Booking> bookings, OnBookingActionListener listener) {
        this.bookings = bookings;
        this.listener = listener;
        rebuildDisplayItems();
    }

    public void setBookings(List<Booking> bookings) {
        this.bookings = bookings;
        rebuildDisplayItems();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == VIEW_TYPE_DATE_HEADER) {
            View view = inflater.inflate(R.layout.item_booking_date_header, parent, false);
            return new DateHeaderViewHolder(view);
        }
        View view = inflater.inflate(R.layout.item_booking, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Object item = displayItems.get(position);
        if (holder instanceof DateHeaderViewHolder) {
            ((DateHeaderViewHolder) holder).bind((String) item);
        } else if (holder instanceof BookingViewHolder) {
            ((BookingViewHolder) holder).bind((Booking) item, listener);
        }
    }

    @Override
    public int getItemCount() {
        return displayItems.size();
    }

    @Override
    public int getItemViewType(int position) {
        return displayItems.get(position) instanceof String ? VIEW_TYPE_DATE_HEADER : VIEW_TYPE_BOOKING;
    }

    private void rebuildDisplayItems() {
        displayItems.clear();
        if (bookings == null) return;

        String lastDate = null;
        for (Booking booking : bookings) {
            String date = booking.getDate();
            if (date == null || date.trim().isEmpty()) {
                date = "No date";
            }

            if (!date.equals(lastDate)) {
                displayItems.add(date);
                lastDate = date;
            }
            displayItems.add(booking);
        }
    }

    static class DateHeaderViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvDateHeader;

        public DateHeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDateHeader = itemView.findViewById(R.id.tv_booking_date_header);
        }

        public void bind(String date) {
            tvDateHeader.setText(date);
        }
    }

    static class BookingViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvRoomNumber;
        private final TextView tvBookingTime;
        private final TextView tvStatus;
        private final TextView tvBookingDate;
        private final TextView tvPurpose;
        private final View btnCancel;

        public BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRoomNumber = itemView.findViewById(R.id.tv_room_number);
            tvBookingTime = itemView.findViewById(R.id.tv_booking_time);
            tvStatus = itemView.findViewById(R.id.tv_status);
            tvBookingDate = itemView.findViewById(R.id.tv_booking_date);
            tvPurpose = itemView.findViewById(R.id.tv_purpose);
            btnCancel = itemView.findViewById(R.id.btn_cancel);
        }

        public void bind(Booking booking, OnBookingActionListener listener) {
            String roomDisplay = booking.getRoomNumber();
            if (roomDisplay == null || roomDisplay.isEmpty()) roomDisplay = booking.getRoomId();
            if (roomDisplay != null && !roomDisplay.startsWith("Room ")) roomDisplay = "Room " + roomDisplay;
            
            tvRoomNumber.setText(roomDisplay);
            tvBookingTime.setText(booking.getStartTime() + " - " + booking.getEndTime());
            tvStatus.setText(booking.getStatus());
            tvBookingDate.setText(booking.getDate());
            tvPurpose.setText(booking.getPurpose());

            // Status color logic and cancel button visibility
            if ("Confirmed".equalsIgnoreCase(booking.getStatus())) {
                tvStatus.setBackgroundResource(R.drawable.bg_filter_green);
                btnCancel.setVisibility(View.VISIBLE);
            } else if ("Pending".equalsIgnoreCase(booking.getStatus())) {
                tvStatus.setBackgroundResource(R.drawable.bg_filter_blue);
                btnCancel.setVisibility(View.VISIBLE);
            } else if ("Cancelled".equalsIgnoreCase(booking.getStatus()) || "Declined".equalsIgnoreCase(booking.getStatus())) {
                tvStatus.setBackgroundResource(R.drawable.bg_filter_red);
                btnCancel.setVisibility(View.GONE);
            } else {
                tvStatus.setBackgroundResource(R.drawable.bg_filter_red);
                btnCancel.setVisibility(View.GONE);
            }

            if (btnCancel != null) {
                btnCancel.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onCancelBooking(booking);
                    }
                });
            }
        }
    }
}
