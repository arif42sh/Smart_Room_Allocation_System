package com.bravo42.crpilot.model;

import androidx.annotation.NonNull;
import androidx.room.Ignore;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

@Entity(tableName = "teacher")
public class Teacher {
    @PrimaryKey
    @NonNull
    @SerializedName("id")
    private String id;

    @SerializedName("name")
    private String name;

    @SerializedName("initials")
    private String initials;

    @SerializedName(value = "department", alternate = {"department_short_name"})
    private String department;

    @SerializedName("designation")
    private String designation;

    @SerializedName("email")
    private String email;

    @SerializedName("phone")
    private String phone;

    @SerializedName(value = "photoUrl", alternate = {"profile_image"})
    private String photoUrl;

    @Ignore
    @SerializedName("schedules")
    private List<RoutineItem> schedules = new ArrayList<>();

    public Teacher() {}

    @Ignore
    public Teacher(@NonNull String id, String name, String initials, String department, String designation) {
        this.id = id;
        this.name = name;
        this.initials = initials;
        this.department = department;
        this.designation = designation;
    }

    // Getters and Setters
    @NonNull
    public String getId() { return id; }
    public void setId(@NonNull String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getInitials() { return initials; }
    public void setInitials(String initials) { this.initials = initials; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }
    public List<RoutineItem> getSchedules() { return schedules; }
    public void setSchedules(List<RoutineItem> schedules) {
        this.schedules = schedules != null ? schedules : new ArrayList<>();
    }
}
