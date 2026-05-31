package com.bravo42.crpilot.model;

import com.google.gson.annotations.SerializedName;

public class Notification {
    public enum Type {
        BOOKING_CONFIRMED,
        REMINDER,
        CONFLICT_ALERT,
        ADMIN_ANNOUNCEMENT
    }

    @SerializedName("id")
    private String id;

    @SerializedName("title")
    private String title;

    @SerializedName("message")
    private String message;

    @SerializedName(value = "timestamp", alternate = {"created_at"})
    private String timestamp;

    @SerializedName(value = "isRead", alternate = {"is_read"})
    private Integer isReadValue;

    @SerializedName("type")
    private String typeValue;

    public Notification() {}

    public Notification(String id, String title, String message, String timestamp, Type type, boolean isRead) {
        this.id = id;
        this.title = title;
        this.message = message;
        this.timestamp = timestamp;
        setType(type);
        setRead(isRead);
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
    public boolean isRead() {
        return isReadValue != null && isReadValue != 0;
    }
    public void setRead(boolean read) {
        isReadValue = read ? 1 : 0;
    }
    public Type getType() {
        if (typeValue == null) {
            return null;
        }
        switch (typeValue.toUpperCase()) {
            case "BOOKING":
                return Type.BOOKING_CONFIRMED;
            case "ANNOUNCEMENT":
                return Type.ADMIN_ANNOUNCEMENT;
            case "SYSTEM":
                return Type.REMINDER;
            default:
                return Type.REMINDER;
        }
    }
    public void setType(Type type) {
        this.typeValue = type != null ? type.name() : null;
    }
}
