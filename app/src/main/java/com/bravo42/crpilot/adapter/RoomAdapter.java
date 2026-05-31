package com.bravo42.crpilot.adapter;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.bravo42.crpilot.R;
import com.bravo42.crpilot.databinding.ItemRoomBinding;
import com.bravo42.crpilot.model.Room;
import com.bravo42.crpilot.ui.rooms.BookRoomActivity;
import com.bravo42.crpilot.ui.rooms.RoomDetailsActivity;
import java.util.List;

public class RoomAdapter extends ListAdapter<Room, RoomAdapter.RoomViewHolder> {
    private String selectedDate;
    private String selectedTime;

    private static final DiffUtil.ItemCallback<Room> DIFF_CALLBACK = new DiffUtil.ItemCallback<Room>() {
        @Override
        public boolean areItemsTheSame(@NonNull Room oldItem, @NonNull Room newItem) {
            return oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Room oldItem, @NonNull Room newItem) {
            return safeEquals(oldItem.getRoomNumber(), newItem.getRoomNumber())
                    && safeEquals(oldItem.getBuildingName(), newItem.getBuildingName())
                    && oldItem.getCapacity() == newItem.getCapacity()
                    && oldItem.isAvailable() == newItem.isAvailable()
                    && safeEquals(oldItem.getRoomType(), newItem.getRoomType())
                    && safeEquals(oldItem.getFeatures(), newItem.getFeatures());
        }
    };

    public RoomAdapter() {
        super(DIFF_CALLBACK);
        setHasStableIds(true);
    }

    public void setRooms(List<Room> rooms) {
        submitList(rooms == null ? java.util.Collections.emptyList() : new java.util.ArrayList<>(rooms));
    }

    public void setSelectedDate(String date) {
        this.selectedDate = date;
    }

    public void setSelectedTime(String time) {
        this.selectedTime = time;
    }

    @NonNull
    @Override
    public RoomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemRoomBinding binding = ItemRoomBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new RoomViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull RoomViewHolder holder, int position) {
        Room room = getItem(position);
        String roomLabel = room.getRoomNumber() == null ? "Room" : room.getRoomNumber();
        if (!roomLabel.toLowerCase().startsWith("room")) {
            roomLabel = "Room " + roomLabel;
        }
        holder.binding.tvRoomNumber.setText(roomLabel);
        String buildingName = room.getBuildingName() == null || room.getBuildingName().trim().isEmpty()
                ? "Academic Building"
                : room.getBuildingName();
        holder.binding.tvBuildingName.setText(buildingName + " • Floor " + room.getDisplayFloor());
        holder.binding.tvCapacity.setText(room.getCapacity() + " Seats");
        
        // Status Badge
        if (room.isAvailable()) {
            holder.binding.tvStatusBadge.setText("Available");
            holder.binding.tvStatusBadge.setBackgroundResource(R.drawable.bg_filter_green);
        } else {
            holder.binding.tvStatusBadge.setText("Occupied");
            holder.binding.tvStatusBadge.setBackgroundResource(R.drawable.bg_action_orange);
        }

        // Features
        holder.binding.tvFeatures.setText(room.getFeatureSummary());

        // Book Button
        holder.binding.btnBook.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), BookRoomActivity.class);
            intent.putExtra("room_id", room.getId());
            intent.putExtra("room_number", room.getRoomNumber());
            intent.putExtra("building_name", room.getBuildingName());
            intent.putExtra("room_capacity", room.getCapacity());
            if (selectedDate != null) {
                intent.putExtra("selected_date", selectedDate);
            }
            if (selectedTime != null) {
                intent.putExtra("selected_time", selectedTime);
            }
            v.getContext().startActivity(intent);
        });

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), RoomDetailsActivity.class);
            intent.putExtra("room_id", room.getId());
            intent.putExtra("room_number", room.getRoomNumber());
            intent.putExtra("room_capacity", room.getCapacity());
            intent.putExtra("building_name", room.getBuildingName());
            intent.putExtra("floor", String.valueOf(room.getFloor()));
            intent.putExtra("features", room.getFeatures());
            if (selectedDate != null) {
                intent.putExtra("selected_date", selectedDate);
            }
            if (selectedTime != null) {
                intent.putExtra("selected_time", selectedTime);
            }
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return getCurrentList().size();
    }

    @Override
    public long getItemId(int position) {
        return getItem(position).getId().hashCode();
    }

    private static boolean safeEquals(String left, String right) {
        if (left == null) {
            return right == null;
        }
        return left.equals(right);
    }

    static class RoomViewHolder extends RecyclerView.ViewHolder {
        ItemRoomBinding binding;
        RoomViewHolder(ItemRoomBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
