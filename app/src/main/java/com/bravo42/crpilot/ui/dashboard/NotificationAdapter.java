package com.bravo42.crpilot.ui.dashboard;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.bravo42.crpilot.R;
import com.bravo42.crpilot.databinding.ItemNotificationBinding;
import com.bravo42.crpilot.model.Notification;
import java.util.List;

public class NotificationAdapter extends ListAdapter<Notification, NotificationAdapter.NotificationViewHolder> {
    private OnNotificationClickListener listener;

    private static final DiffUtil.ItemCallback<Notification> DIFF_CALLBACK = new DiffUtil.ItemCallback<Notification>() {
        @Override
        public boolean areItemsTheSame(@NonNull Notification oldItem, @NonNull Notification newItem) {
            return oldItem.getId() != null && oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Notification oldItem, @NonNull Notification newItem) {
            return safeEquals(oldItem.getTitle(), newItem.getTitle())
                    && safeEquals(oldItem.getMessage(), newItem.getMessage())
                    && safeEquals(oldItem.getTimestamp(), newItem.getTimestamp())
                    && oldItem.isRead() == newItem.isRead()
                    && oldItem.getType() == newItem.getType();
        }
    };

    public NotificationAdapter() {
        super(DIFF_CALLBACK);
        setHasStableIds(true);
    }

    public interface OnNotificationClickListener {
        void onNotificationClick(Notification notification);
    }

    public void setNotifications(List<Notification> notifications) {
        submitList(notifications == null ? java.util.Collections.emptyList() : new java.util.ArrayList<>(notifications));
    }

    public void setOnNotificationClickListener(OnNotificationClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemNotificationBinding binding = ItemNotificationBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new NotificationViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    @Override
    public int getItemCount() {
        return getCurrentList().size();
    }

    @Override
    public long getItemId(int position) {
        Notification item = getItem(position);
        return item.getId() == null ? position : item.getId().hashCode();
    }

    private static boolean safeEquals(String left, String right) {
        if (left == null) {
            return right == null;
        }
        return left.equals(right);
    }

    class NotificationViewHolder extends RecyclerView.ViewHolder {
        private final ItemNotificationBinding binding;

        public NotificationViewHolder(ItemNotificationBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Notification notification) {
            binding.tvNotificationTitle.setText(notification.getTitle());
            binding.tvNotificationMessage.setText(notification.getMessage());
            binding.tvNotificationTime.setText(notification.getTimestamp());

            // Set Icon and Color based on type
            int iconRes = R.drawable.ic_notification;
            int tintColor = itemView.getContext().getResources().getColor(R.color.primary_blue);

            if (notification.getType() != null) {
                switch (notification.getType()) {
                    case BOOKING_CONFIRMED:
                        iconRes = R.drawable.ic_check;
                        tintColor = itemView.getContext().getResources().getColor(R.color.stat_green);
                        break;
                    case REMINDER:
                        iconRes = R.drawable.ic_notification;
                        tintColor = itemView.getContext().getResources().getColor(R.color.primary_blue);
                        break;
                    case ADMIN_ANNOUNCEMENT:
                        iconRes = R.drawable.ic_group;
                        tintColor = itemView.getContext().getResources().getColor(R.color.stat_orange);
                        break;
                    case CONFLICT_ALERT:
                        iconRes = R.drawable.ic_lock;
                        tintColor = itemView.getContext().getResources().getColor(R.color.danger_red);
                        break;
                }
            }

            binding.ivNotificationIcon.setImageResource(iconRes);
            binding.ivNotificationIcon.setColorFilter(tintColor);

            // Read/Unread Status UI
            if (notification.isRead()) {
                binding.layoutNotificationItem.setBackgroundResource(R.drawable.bg_inner_card);
            } else {
                // You can define a specific background for unread or use a light tint
                binding.layoutNotificationItem.setBackgroundResource(R.drawable.bg_inner_card);
                // For now, let's just use the same or a slightly different one if exists
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onNotificationClick(notification);
                }
            });
        }
    }
}
