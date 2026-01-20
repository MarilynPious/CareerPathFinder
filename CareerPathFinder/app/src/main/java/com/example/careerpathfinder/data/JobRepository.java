package com.example.careerpathfinder.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.careerpathfinder.models.Job;
import com.example.careerpathfinder.models.JobMatch;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Repository providing high-level operations on jobs and suggestions.
 */
public class JobRepository {

    private final DatabaseHelper dbHelper;

    public JobRepository(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    /**
     * Returns all jobs from DB.
     */
    public List<Job> getAllJobs() {
        List<Job> jobs = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(DatabaseHelper.TABLE_JOBS,
                null, null, null, null, null, null);

        try {
            int idIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_JOB_ID);
            int titleIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_JOB_TITLE);
            int descIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_JOB_DESCRIPTION);
            int qualIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_JOB_QUALIFICATIONS);
            int skillsIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_JOB_REQUIRED_SKILLS);
            int coursesIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_JOB_COURSES);

            while (cursor.moveToNext()) {
                long id = cursor.getLong(idIndex);
                String title = cursor.getString(titleIndex);
                String description = cursor.getString(descIndex);
                String qualifications = cursor.getString(qualIndex);
                String skillsStr = cursor.getString(skillsIndex);
                String coursesStr = cursor.getString(coursesIndex);

                List<String> skills = new ArrayList<>();
                if (skillsStr != null && !skillsStr.trim().isEmpty()) {
                    skills.addAll(Arrays.asList(skillsStr.split(",")));
                }

                List<String> courses = new ArrayList<>();
                if (coursesStr != null && !coursesStr.trim().isEmpty()) {
                    courses.addAll(Arrays.asList(coursesStr.split(";")));
                }

                jobs.add(new Job(id, title, description, qualifications, skills, courses));
            }
        } finally {
            cursor.close();
        }

        return jobs;
    }

    /**
     * Stores a user profile and the suggestions list into DB for history.
     */
    public void saveUserProfileAndSuggestions(List<String> skills, List<JobMatch> matches) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            String skillsStr = join(skills, ",");

            ContentValues profileValues = new ContentValues();
            profileValues.put(DatabaseHelper.COL_USER_SKILLS, skillsStr);
            profileValues.put(DatabaseHelper.COL_CREATED_AT, System.currentTimeMillis());

            long profileId = db.insert(DatabaseHelper.TABLE_USER_PROFILES, null, profileValues);

            for (JobMatch match : matches) {
                ContentValues sugValues = new ContentValues();
                sugValues.put(DatabaseHelper.COL_SUGGESTION_PROFILE_ID, profileId);
                sugValues.put(DatabaseHelper.COL_SUGGESTION_JOB_ID, match.getJob().getId());
                sugValues.put(DatabaseHelper.COL_SUGGESTION_MATCH, match.getMatchPercentage());
                sugValues.put(DatabaseHelper.COL_SUGGESTION_MISSING_SKILLS,
                        join(match.getMissingSkills(), ","));
                db.insert(DatabaseHelper.TABLE_JOB_SUGGESTIONS, null, sugValues);
            }

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    private String join(List<String> list, String sep) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            sb.append(list.get(i).trim());
            if (i < list.size() - 1) {
                sb.append(sep);
            }
        }
        return sb.toString();
    }

    // --- Achievements / User Courses ---

    public void saveUserCourse(String title, String url) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_COURSE_TITLE, title);
        values.put(DatabaseHelper.COL_COURSE_URL, url);
        values.put(DatabaseHelper.COL_COURSE_STATUS, "In Progress");
        values.put(DatabaseHelper.COL_COURSE_PROGRESS, 0);
        values.put(DatabaseHelper.COL_COURSE_TIMESTAMP, System.currentTimeMillis());

        db.insert(DatabaseHelper.TABLE_USER_COURSES, null, values);
    }

    public List<com.example.careerpathfinder.models.UserCourse> getAllUserCourses() {
        List<com.example.careerpathfinder.models.UserCourse> courses = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(DatabaseHelper.TABLE_USER_COURSES,
                null, null, null, null, null, DatabaseHelper.COL_COURSE_TIMESTAMP + " DESC");

        try {
            int idIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_COURSE_ID);
            int titleIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_COURSE_TITLE);
            int urlIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_COURSE_URL);
            int statusIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_COURSE_STATUS);
            int progressIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_COURSE_PROGRESS);
            int timeIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_COURSE_TIMESTAMP);

            while (cursor.moveToNext()) {
                courses.add(new com.example.careerpathfinder.models.UserCourse(
                        cursor.getLong(idIndex),
                        cursor.getString(titleIndex),
                        cursor.getString(urlIndex),
                        cursor.getString(statusIndex),
                        cursor.getInt(progressIndex),
                        cursor.getLong(timeIndex)
                ));
            }
        } finally {
            cursor.close();
        }
        return courses;
    }

    public void updateCourseProgress(long id, int progress) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_COURSE_PROGRESS, progress);
        if (progress >= 100) {
            values.put(DatabaseHelper.COL_COURSE_STATUS, "Completed");
        } else {
            values.put(DatabaseHelper.COL_COURSE_STATUS, "In Progress");
        }
        db.update(DatabaseHelper.TABLE_USER_COURSES, values,
                DatabaseHelper.COL_COURSE_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public void deleteUserCourse(long id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(DatabaseHelper.TABLE_USER_COURSES,
                DatabaseHelper.COL_COURSE_ID + " = ?", new String[]{String.valueOf(id)});
    }
}
