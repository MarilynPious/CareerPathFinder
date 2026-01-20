package com.example.careerpathfinder;

import com.example.careerpathfinder.models.Job;
import com.example.careerpathfinder.models.JobMatch;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Simple matching engine: calculates match percentage between user skills and each job.
 * match% = (matchedRequiredSkills / totalRequiredSkills) * 100
 */
public class JobMatchingAlgorithm {

    /**
     * Matches jobs with user skills and returns a ranked list (descending match%).
     *
     * @param userSkills      list of user-selected skills
     * @param allJobs         list of all jobs in DB
     * @param suggestionLimit maximum number of suggestions to return
     */
    public static List<JobMatch> matchJobs(List<String> userSkills,
                                           List<Job> allJobs,
                                           int suggestionLimit) {
        List<JobMatch> matches = new ArrayList<>();
        if (userSkills == null || userSkills.isEmpty() || allJobs == null) {
            return matches;
        }

        // Normalize user skills to lower case
        Set<String> userSkillSet = new HashSet<>();
        for (String s : userSkills) {
            if (s != null) {
                userSkillSet.add(s.trim().toLowerCase(Locale.US));
            }
        }

        for (Job job : allJobs) {
            List<String> requiredSkills = job.getRequiredSkills();
            if (requiredSkills == null || requiredSkills.isEmpty()) {
                continue;
            }

            int requiredCount = 0;
            int matchedCount = 0;
            List<String> missingSkills = new ArrayList<>();
            List<String> matchedSkillsList = new ArrayList<>();

            for (String req : requiredSkills) {
                if (req == null || req.trim().isEmpty()) continue;
                requiredCount++;
                String reqLower = req.trim().toLowerCase(Locale.US);
                
                boolean found = false;
                for (String userSkill : userSkillSet) {
                    // Check for partial match (e.g., "Dance" matches "Dancing", "Java" matches "Java Programming")
                    if (userSkill.contains(reqLower) || reqLower.contains(userSkill)) {
                        found = true;
                        break;
                    }
                }

                if (found) {
                    matchedCount++;
                    matchedSkillsList.add(req.trim());
                } else {
                    missingSkills.add(req.trim());
                }
            }

            if (requiredCount == 0) continue;

            double matchPercentage = (matchedCount * 100.0) / requiredCount;

            // Only consider jobs with at least some match > 0%
            if (matchPercentage > 0) {
                matches.add(new JobMatch(job, matchPercentage, missingSkills, matchedSkillsList));
            }
        }

        // Sort by match percentage descending
        Collections.sort(matches, new Comparator<JobMatch>() {
            @Override
            public int compare(JobMatch o1, JobMatch o2) {
                return Double.compare(o2.getMatchPercentage(), o1.getMatchPercentage());
            }
        });

        if (matches.size() > suggestionLimit) {
            return new ArrayList<>(matches.subList(0, suggestionLimit));
        } else {
            return matches;
        }
    }
}
