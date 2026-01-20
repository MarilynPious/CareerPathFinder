package com.example.careerpathfinder.models;

import java.util.List;

/**
 * Domain model for a Job in the app.
 */
public class Job {

    private long id;
    private String title;
    private String description;
    private String qualifications;
    /**
     * Required skills as a list of simple names, e.g. ["Java", "Android Development"].
     */
    private List<String> requiredSkills;
    /**
     * Course links in "title|url" pairs, e.g. "Android Basics|https://..."
     */
    private List<String> courseLinks;

    public Job(long id,
               String title,
               String description,
               String qualifications,
               List<String> requiredSkills,
               List<String> courseLinks) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.qualifications = qualifications;
        this.requiredSkills = requiredSkills;
        this.courseLinks = courseLinks;
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getQualifications() {
        return qualifications;
    }

    public List<String> getRequiredSkills() {
        return requiredSkills;
    }

    public List<String> getCourseLinks() {
        return courseLinks;
    }
}
