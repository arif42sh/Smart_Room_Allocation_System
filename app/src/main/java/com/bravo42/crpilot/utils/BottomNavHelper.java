package com.bravo42.crpilot.utils;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import androidx.core.content.ContextCompat;
import com.bravo42.crpilot.R;
import com.bravo42.crpilot.databinding.LayoutBottomNavBinding;
import com.bravo42.crpilot.ui.dashboard.DashboardActivity;
import com.bravo42.crpilot.ui.rooms.RoomsActivity;
import com.bravo42.crpilot.ui.teachers.TeacherListActivity;
import com.bravo42.crpilot.ui.crdirectory.CRListActivity;
import com.bravo42.crpilot.ui.profile.ProfileActivity;

public class BottomNavHelper {
    private static final long NAV_CLICK_DEBOUNCE_MS = 300L;
    private static long lastNavigationAt = 0L;

    public static void updateBottomNavUI(LayoutBottomNavBinding binding, String activeTag) {
        Context context = binding.getRoot().getContext();
        
        // Reset all
        resetItem(binding.navDashboard, binding.ivNavDashboard, binding.tvNavDashboard, context);
        resetItem(binding.navRooms, binding.ivNavRooms, binding.tvNavRooms, context);
        resetItem(binding.navTeachers, binding.ivNavTeachers, binding.tvNavTeachers, context);
        resetItem(binding.navCrs, binding.ivNavCrs, binding.tvNavCrs, context);
        resetItem(binding.navProfile, binding.ivNavProfile, binding.tvNavProfile, context);

        // Set active
        switch (activeTag) {
            case "HOME":
                setActiveItem(binding.navDashboard, binding.ivNavDashboard, binding.tvNavDashboard, context);
                break;
            case "ROOMS":
                setActiveItem(binding.navRooms, binding.ivNavRooms, binding.tvNavRooms, context);
                break;
            case "TEACHERS":
                setActiveItem(binding.navTeachers, binding.ivNavTeachers, binding.tvNavTeachers, context);
                break;
            case "CRS":
                setActiveItem(binding.navCrs, binding.ivNavCrs, binding.tvNavCrs, context);
                break;
            case "PROFILE":
                setActiveItem(binding.navProfile, binding.ivNavProfile, binding.tvNavProfile, context);
                break;
        }
    }

    private static void resetItem(android.view.View container, android.widget.ImageView iv, android.widget.TextView tv, Context context) {
        container.setBackgroundResource(R.drawable.bg_nav_item_inactive);
        iv.setColorFilter(ContextCompat.getColor(context, R.color.icon_gray));
        tv.setTextColor(ContextCompat.getColor(context, R.color.text_hint));
    }

    private static void setActiveItem(android.view.View container, android.widget.ImageView iv, android.widget.TextView tv, Context context) {
        container.setBackgroundResource(R.drawable.bg_nav_item_active);
        iv.setColorFilter(ContextCompat.getColor(context, R.color.primary_blue_light));
        tv.setTextColor(ContextCompat.getColor(context, R.color.white));
    }
    
    public static void setupNavigation(LayoutBottomNavBinding binding, Activity activity) {
        binding.navDashboard.setOnClickListener(v -> handleNavigation(activity, "HOME"));
        binding.navRooms.setOnClickListener(v -> handleNavigation(activity, "ROOMS"));
        binding.navTeachers.setOnClickListener(v -> handleNavigation(activity, "TEACHERS"));
        binding.navCrs.setOnClickListener(v -> handleNavigation(activity, "CRS"));
        binding.navProfile.setOnClickListener(v -> handleNavigation(activity, "PROFILE"));
    }

    public static void handleNavigation(Activity activity, String target) {
        long now = System.currentTimeMillis();
        if (now - lastNavigationAt < NAV_CLICK_DEBOUNCE_MS) {
            return;
        }
        lastNavigationAt = now;

        Class<?> targetClass = null;
        switch (target) {
            case "HOME": targetClass = DashboardActivity.class; break;
            case "ROOMS": targetClass = RoomsActivity.class; break;
            case "TEACHERS": targetClass = TeacherListActivity.class; break;
            case "CRS": targetClass = CRListActivity.class; break;
            case "PROFILE": targetClass = ProfileActivity.class; break;
        }

        if (targetClass != null && !activity.getClass().equals(targetClass)) {
            Intent intent = new Intent(activity, targetClass);
            // Use CLEAR_TOP and SINGLE_TOP for smoother tab-like behavior without black screen issues often caused by REORDER_TO_FRONT
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            activity.startActivity(intent);
            // Use a very subtle or no transition to avoid lag/flashes
            activity.overridePendingTransition(0, 0);
        }
    }
}
