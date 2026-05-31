package com.bravo42.crpilot.model;

import com.google.gson.annotations.SerializedName;

public class CR {
    @SerializedName("id")
    private String id;

    @SerializedName(value = "studentId", alternate = {"student_id"})
    private String studentId;

    @SerializedName("name")
    private String name;

    @SerializedName("department")
    private String department;

    @SerializedName(value = "departmentName", alternate = {"department_name"})
    private String departmentName;

    @SerializedName("level")
    private String level;

    @SerializedName("term")
    private String term;

    @SerializedName("section")
    private String section;

    @SerializedName("phone")
    private String phone;

    @SerializedName("email")
    private String email;

    @SerializedName(value = "photo", alternate = {"profile_image"})
    private String photo;

    @SerializedName(value = "verificationStatus", alternate = {"verification_status"})
    private String verificationStatus;

    @SerializedName("accountStatus")
    private String accountStatus;

    public CR() {}

    public CR(String id, String name, String department, String level, String term, String phone, String email, boolean verified) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.level = level;
        this.term = term;
        this.phone = phone;
        this.email = email;
        this.verificationStatus = verified ? "Verified" : "Pending";
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }
    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }
    public String getTerm() { return term; }
    public void setTerm(String term) { this.term = term; }
    public String getSection() { return section; }
    public void setSection(String section) { this.section = section; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhoto() { return photo; }
    public void setPhoto(String photo) { this.photo = photo; }
    public boolean isVerified() { return "Verified".equalsIgnoreCase(verificationStatus); }
    public String getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(String verificationStatus) { this.verificationStatus = verificationStatus; }
    public String getAccountStatus() { return accountStatus; }
    public void setAccountStatus(String accountStatus) { this.accountStatus = accountStatus; }
}
