package com.bravo42.crpilot.model;

import androidx.annotation.NonNull;
import androidx.room.Ignore;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.google.gson.annotations.SerializedName;

@Entity(tableName = "routine")
public class RoutineItem {
    @PrimaryKey
    @NonNull
    @SerializedName("id")
    private String id;

    @SerializedName(value = "teacherId", alternate = {"teacher_id"})
    private String teacherId;

    @SerializedName(value = "teacherName", alternate = {"Teacher Name", "teacher_name", "teacher"})
    private String teacherName;

    @SerializedName(value = "roomId", alternate = {"room_id"})
    private String roomId;

    @SerializedName(value = "dayOfWeek", alternate = {"Day", "day", "day_of_week", "day_name"})
    private String dayOfWeek;

    @SerializedName(value = "startTime", alternate = {"Time Slot", "time_slot", "start_time", "start", "time"})
    private String startTime; 

    @SerializedName(value = "endTime", alternate = {"end_time", "end"})
    private String endTime;

    @SerializedName(value = "courseName", alternate = {"Course Code", "course_code", "subject_name", "course_no"})
    private String courseName;

    @SerializedName(value = "courseTitle", alternate = {"Course Name", "course_name", "course_title", "subject_title"})
    private String courseTitle;

    @SerializedName(value = "roomNumber", alternate = {"Room Number", "room_number", "Room", "room_name"})
    private String roomNumber;

    @SerializedName(value = "level", alternate = {"Level", "level_name", "L"})
    private String level;

    @SerializedName(value = "term", alternate = {"Term", "term_name", "T"})
    private String term;

    @SerializedName(value = "section", alternate = {"Section", "section_name", "sec"})
    private String section;

    public RoutineItem() {}

    @Ignore
    public RoutineItem(@NonNull String id, String teacherId, String roomId, String dayOfWeek, String startTime, String endTime, String courseName) {
        this.id = id;
        this.teacherId = teacherId;
        this.roomId = roomId;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
        this.courseName = courseName;
    }

    // Getters and Setters
    @NonNull
    public String getId() { return id; }
    public void setId(@NonNull String id) { this.id = id; }
    public String getTeacherId() { return teacherId; }
    public void setTeacherId(String teacherId) { this.teacherId = teacherId; }
    public String getTeacherName() { return teacherName; }
    public void setTeacherName(String teacherName) { this.teacherName = teacherName; }
    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }
    public String getDayOfWeek() { return dayOfWeek; }
    public void setDayOfWeek(String dayOfWeek) { this.dayOfWeek = dayOfWeek; }
    
    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }
    
    public String getEndTime() { 
        if (endTime == null || endTime.isEmpty()) {
            return startTime;
        }
        return endTime; 
    }
    public void setEndTime(String endTime) { this.endTime = endTime; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    public String getCourseTitle() { return courseTitle; }
    public void setCourseTitle(String courseTitle) { this.courseTitle = courseTitle; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }
    public String getTerm() { return term; }
    public void setTerm(String term) { this.term = term; }
    public String getSection() { return section; }
    public void setSection(String section) { this.section = section; }
}
