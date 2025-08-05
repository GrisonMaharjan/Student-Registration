package com.education.systemregistration.Model;

public class EnrolledCourse {
    private String username;
    private String email;
    private String courseId;
    private String courseName;

    public EnrolledCourse(String username, String email, String courseId, String courseName) {
        this.username = username;
        this.email = email;
        this.courseId = courseId;
        this.courseName = courseName;
    }

    // Getters and Setters
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getCourseId() { return courseId; }
    public String getCourseName() { return courseName; }

    public void setUsername(String username) { this.username = username; }
    public void setEmail(String email) { this.email = email; }
    public void setCourseId(String courseId) { this.courseId = courseId; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
}