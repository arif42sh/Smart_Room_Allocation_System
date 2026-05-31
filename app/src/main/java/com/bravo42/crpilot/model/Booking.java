package com.bravo42.crpilot.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import com.google.gson.annotations.SerializedName;

@Entity(tableName = "booking")
public class Booking {
    @PrimaryKey
    @NonNull
    @SerializedName("id")
    private String id;

    @SerializedName(value = "room_id", alternate = {"roomId"})
    private String roomId;

    @SerializedName(value = "room_number", alternate = {"roomNumber"})
    @Ignore
    private String roomNumber;

    @SerializedName(value = "building_name", alternate = {"building"})
    @Ignore
    private String buildingName;

    @SerializedName(value = "user_id", alternate = {"userId"})
    private String userId;

    @SerializedName(value = "user_name", alternate = {"userName"})
    @Ignore
    private String userName;

    @SerializedName(value = "start_time", alternate = {"startTime"})
    private String startTime;

    @SerializedName(value = "end_time", alternate = {"endTime"})
    private String endTime;

    @SerializedName(value = "booking_date", alternate = {"date"})
    private String date;

    @SerializedName("status")
    private String status;

    @SerializedName("purpose")
    private String purpose;

    @SerializedName("notes")
    private String notes;

    @SerializedName("created_by_source")
    @Ignore
    private String createdBySource;

    public Booking() {}

    // Getters and Setters
    @NonNull
    public String getId() { return id; }
    public void setId(@NonNull String id) { this.id = id; }
    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public String getBuildingName() { return buildingName; }
    public void setBuildingName(String buildingName) { this.buildingName = buildingName; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }
    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public String getCreatedBySource() { return createdBySource; }
    public void setCreatedBySource(String createdBySource) { this.createdBySource = createdBySource; }
}
