package com.education.systemregistration.Model;

public class Course {
    private String courseId;
    private String courseName;
    private String field;
    private String difficulty;
    private String dates;
    private String duration;
    private String price;

    public Course(String courseId, String courseName, String field, String difficulty,
                  String dates, String duration, String price) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.field = field;
        this.difficulty = difficulty;
        this.dates = dates;
        this.duration = duration;
        this.price = price;
    }

    // Getters
    public String getCourseId() { return courseId; }
    public String getCourseName() { return courseName; }
    public String getField() { return field; }
    public String getDifficulty() { return difficulty; }
    public String getDates() { return dates; }
    public String getDuration() { return duration; }
    public String getPrice() { return price; }

    // Setters
    public void setCourseId(String courseId) { this.courseId = courseId; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    public void setField(String field) { this.field = field; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
    public void setDates(String dates) { this.dates = dates; }
    public void setDuration(String duration) { this.duration = duration; }
    public void setPrice(String price) { this.price = price; }

    @Override
    public String toString() {
        return String.format("%s (%s)", courseName, courseId);
    }
}