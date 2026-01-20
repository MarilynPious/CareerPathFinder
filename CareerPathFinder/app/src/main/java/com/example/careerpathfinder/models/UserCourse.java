package com.example.careerpathfinder.models;

/**
 * Model class representing a course that the user is tracking.
 */
public class UserCourse {
    private long id;
    private String title;
    private String url;
    private String status; // "In Progress", "Completed"
    private int progress; // 0 to 100
    private long timestamp;

    public UserCourse(long id, String title, String url, String status, int progress, long timestamp) {
        this.id = id;
        this.title = title;
        this.url = url;
        this.status = status;
        this.progress = progress;
        this.timestamp = timestamp;
    }

    public long getId() { return id; }
    public String getTitle() { return title; }
    public String getUrl() { return url; }
    public String getStatus() { return status; }
    public int getProgress() { return progress; }
    public long getTimestamp() { return timestamp; }

    public void setStatus(String status) { this.status = status; }
    public void setProgress(int progress) { this.progress = progress; }
}
