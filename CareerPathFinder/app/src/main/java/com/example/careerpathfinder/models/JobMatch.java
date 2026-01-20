package com.example.careerpathfinder.models;

import java.util.List;

/**
 * Wrapper object containing a job and its match information.
 */
public class JobMatch {

    private Job job;
    private double matchPercentage;
    private List<String> missingSkills;
    private List<String> matchedSkills;

    public JobMatch(Job job, double matchPercentage, List<String> missingSkills, List<String> matchedSkills) {
        this.job = job;
        this.matchPercentage = matchPercentage;
        this.missingSkills = missingSkills;
        this.matchedSkills = matchedSkills;
    }

    public Job getJob() {
        return job;
    }

    public double getMatchPercentage() {
        return matchPercentage;
    }

    public List<String> getMissingSkills() {
        return missingSkills;
    }

    public List<String> getMatchedSkills() {
        return matchedSkills;
    }
}
