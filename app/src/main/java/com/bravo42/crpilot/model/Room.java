package com.bravo42.crpilot.model;

import androidx.annotation.NonNull;
import androidx.room.Ignore;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

@Entity(tableName = "room")
public class Room {
    @PrimaryKey
    @NonNull
    @SerializedName("id")
    private String id;

    @SerializedName("room_number")
    private String roomNumber;

    @SerializedName("building_name")
    private String buildingName;

    @SerializedName("capacity")
    private int capacity;

    @SerializedName("status")
    private String status;

    @SerializedName("floor")
    private int floor;

    @SerializedName("type")
    private String type;

    @SerializedName("room_type")
    private String roomType;

    @SerializedName("features")
    private String features;

    private boolean isAvailable;

    public Room() {}

    @Ignore
    public Room(@NonNull String id, String roomNumber, String buildingName, int capacity, boolean isAvailable) {
        this.id = id;
        this.roomNumber = roomNumber;
        this.buildingName = buildingName;
        this.capacity = capacity;
        this.isAvailable = isAvailable;
    }

    // Getters and Setters
    @NonNull
    public String getId() { return id; }
    public void setId(@NonNull String id) { this.id = id; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public String getBuildingName() { return buildingName; }
    public void setBuildingName(String buildingName) { this.buildingName = buildingName; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getFloor() { return floor; }
    public void setFloor(int floor) { this.floor = floor; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }
    public String getFeatures() { return features; }
    public void setFeatures(String features) { this.features = features; }
    public boolean isAvailable() {
        if (status != null && !status.isEmpty()) {
            return "available".equalsIgnoreCase(status);
        }
        return isAvailable;
    }
    public void setAvailable(boolean available) { isAvailable = available; }

    public String getDisplayFloor() {
        if (floor > 0) {
            return String.valueOf(floor);
        }
        if (roomNumber != null && !roomNumber.isEmpty() && Character.isDigit(roomNumber.charAt(0))) {
            return String.valueOf(roomNumber.charAt(0));
        }
        return "N/A";
    }

    public String getFeatureSummary() {
        if (features == null || features.trim().isEmpty()) {
            if (roomType != null && !roomType.trim().isEmpty()) {
                return roomType;
            }
            return "Standard room";
        }

        String normalized = features
                .replace("[", "")
                .replace("]", "")
                .replace("\"", "");

        List<String> parts = new ArrayList<>();
        for (String piece : normalized.split("[,|]")) {
            String value = piece.trim();
            if (!value.isEmpty()) {
                parts.add(value);
            }
        }

        if (parts.isEmpty()) {
            return roomType != null && !roomType.trim().isEmpty() ? roomType : "Standard room";
        }

        return String.join(", ", parts.subList(0, Math.min(parts.size(), 3)));
    }
}
