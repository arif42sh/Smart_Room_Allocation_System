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
import com.bravo42.crpilot.databinding.ItemRoomSuggestedBinding;
import com.bravo42.crpilot.model.Room;
import com.bravo42.crpilot.ui.rooms.BookRoomActivity;
import com.bravo42.crpilot.ui.rooms.RoomDetailsActivity;
import java.util.List;

public class SuggestedRoomAdapter extends ListAdapter<Room, SuggestedRoomAdapter.ViewHolder> {
    private String selectedDate;
    private String selectedTime;

    private static final DiffUtil.ItemCallback<Room> DIFF_CALLBACK = new DiffUtil.ItemCallback<Room>() {
        @Override
        public boolean areItemsTheSame(@NonNull Room oldItem, @NonNull Room newItem) {
            return oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Room oldItem, @NonNull Room newItem) {
            return oldItem.isAvailable() == newItem.isAvailable()
                    && oldItem.getCapacity() == newItem.getCapacity()
                    && safeEquals(oldItem.getRoomNumber(), newItem.getRoomNumber());
        }
    };

    public SuggestedRoomAdapter() {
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
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemRoomSuggestedBinding binding = ItemRoomSuggestedBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Room room = getItem(position);
        holder.binding.tvRoomNumber.setText("Room " + room.getRoomNumber());
        holder.binding.tvCapacity.setText(room.getCapacity() + " Seats");

        // Book Button logic
        holder.binding.btnBook.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), BookRoomActivity.class);
            intent.putExtra("room_id", room.getId());
            intent.putExtra("room_number", room.getRoomNumber());
            intent.putExtra("building_name", room.getBuildingName());
            intent.putExtra("room_capacity", room.getCapacity());
            if (selectedDate != null) intent.putExtra("selected_date", selectedDate);
            if (selectedTime != null) intent.putExtra("selected_time", selectedTime);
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
            if (selectedDate != null) intent.putExtra("selected_date", selectedDate);
            if (selectedTime != null) intent.putExtra("selected_time", selectedTime);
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
        return left == null ? right == null : left.equals(right);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ItemRoomSuggestedBinding binding;
        ViewHolder(ItemRoomSuggestedBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
