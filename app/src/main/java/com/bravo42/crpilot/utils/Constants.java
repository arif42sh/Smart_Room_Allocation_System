package com.bravo42.crpilot.utils;

public class Constants {
    public static final String PREF_NAME = "CRPilotPrefs";
    public static final String KEY_USER_ID = "userId";
    public static final String KEY_IS_LOGGED_IN = "isLoggedIn";

    // University Class Time Slots (Matched exactly with Admin Panel Image)
    public static final String[] CLASS_TIME_SLOTS = {
            "08:00 - 08:50",
            "09:00 - 09:50",
            "10:00 - 10:50",
            "11:30 - 12:20",
            "12:30 - 13:20",
            "13:30 - 14:20",
            "14:30 - 15:20",
            "15:30 - 16:20",
            "16:30 - 17:20"
    };

    /**
     * Converts a time string to minutes from midnight.
     * Handles range strings (e.g., "08:00-08:50") by choosing start or end.
     */
    public static int timeToMinutes(String time, boolean preferEnd) {
        if (time == null || time.isEmpty()) return -1;
        try {
            String trimmed = time.trim();
            if (trimmed.contains("-")) {
                String[] parts = trimmed.split("-");
                if (preferEnd && parts.length > 1) {
                    trimmed = parts[1].trim();
                } else {
                    trimmed = parts[0].trim();
                }
            }

            // Standardize format: remove AM/PM for initial split
            String cleanTime = trimmed.toUpperCase().replace("AM", "").replace("PM", "").trim();
            String[] parts = cleanTime.split(":");
            if (parts.length == 0) return -1;
            
            int hours = Integer.parseInt(parts[0].replaceAll("[^0-9]", ""));
            int minutes = 0;
            if (parts.length > 1) {
                String minPart = parts[1].replaceAll("[^0-9]", "");
                if (cleanTime.contains(":") && minPart.length() >= 2) {
                    minutes = Integer.parseInt(minPart.substring(0, 2));
                } else if (!minPart.isEmpty()) {
                    minutes = Integer.parseInt(minPart);
                }
            }

            // Context-aware hour adjustment
            String upper = trimmed.toUpperCase();
            if (upper.contains("PM") && hours < 12) {
                hours += 12;
            } else if (upper.contains("AM") && hours == 12) {
                hours = 0;
            } else if (!upper.contains("AM") && !upper.contains("PM")) {
                // Heuristic for university schedule: hours 1-7 are PM, 8-12 are AM/Noon
                if (hours >= 1 && hours <= 7) {
                    hours += 12;
                }
            }

            return hours * 60 + minutes;
        } catch (Exception e) {
            return -1;
        }
    }

    public static int timeToMinutes(String time) {
        return timeToMinutes(time, false);
    }
}
