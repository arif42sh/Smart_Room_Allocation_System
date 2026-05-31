package com.bravo42.crpilot.model;

import com.google.gson.annotations.SerializedName;

public class User {
    @SerializedName("id")
    private String id;

    @SerializedName("studentId")
    private String studentId;

    private String name;
    private String email;
    private String role;

    @SerializedName("department")
    private String department;

    @SerializedName("level")
    private String level;

    @SerializedName("term")
    private String term;

    @SerializedName("section")
    private String section;

    public User() {}

    public User(String id, String studentId, String name, String email, String role, String department) {
        this.id = id;
        this.studentId = studentId;
        this.name = name;
        this.email = email;
        this.role = role;
        this.department = department;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }
    public String getTerm() { return term; }
    public void setTerm(String term) { this.term = term; }
    public String getSection() { return section; }
    public void setSection(String section) { this.section = section; }
}
