package com.example.careerpathfinder;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.careerpathfinder.data.JobRepository;
import com.example.careerpathfinder.models.UserCourse;

import java.util.List;

public class AchievementsActivity extends AppCompatActivity {

    private ListView lvAchievements;
    private com.example.careerpathfinder.views.ProgressGraphView progressGraph;
    private JobRepository jobRepository;
    private List<UserCourse> courses;
    private CourseAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_achievements);

        lvAchievements = findViewById(R.id.lvAchievements);
        progressGraph = findViewById(R.id.progressGraph);
        jobRepository = new JobRepository(this);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Achievements");
        }

        loadCourses();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void loadCourses() {
        // Run database operations in background to avoid blocking UI thread
        new Thread(new Runnable() {
            @Override
            public void run() {
                courses = jobRepository.getAllUserCourses();
                
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (courses.isEmpty()) {
                            Toast.makeText(AchievementsActivity.this, "No achievements yet. Start a course!", Toast.LENGTH_SHORT).show();
                        }

                        // Update Graph
                        progressGraph.setCourses(courses);

                        adapter = new CourseAdapter(courses);
                        lvAchievements.setAdapter(adapter);
                    }
                });
            }
        }).start();
    }

    private class CourseAdapter extends ArrayAdapter<UserCourse> {
        public CourseAdapter(List<UserCourse> courses) {
            super(AchievementsActivity.this, 0, courses);
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_achievement, parent, false);
            }

            UserCourse course = getItem(position);
            if (course == null) return convertView;

            TextView tvTitle = convertView.findViewById(R.id.tvCourseTitle);
            TextView tvUrl = convertView.findViewById(R.id.tvCourseUrl);
            TextView tvStatus = convertView.findViewById(R.id.tvStatus);
            TextView tvProgressValue = convertView.findViewById(R.id.tvProgressValue);
            SeekBar sbProgress = convertView.findViewById(R.id.sbProgress);

            tvTitle.setText(course.getTitle());
            tvUrl.setText(course.getUrl());
            tvStatus.setText(course.getStatus());
            tvProgressValue.setText(course.getProgress() + "%");
            sbProgress.setProgress(course.getProgress());

            // Handle progress updates
            sbProgress.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (fromUser) {
                        tvProgressValue.setText(progress + "%");
                        if (progress >= 100) {
                            tvStatus.setText("Completed");
                        } else {
                            tvStatus.setText("In Progress");
                        }
                    }
                }

                @Override
                public void onStartTrackingTouch(SeekBar seekBar) {}

                @Override
                public void onStopTrackingTouch(SeekBar seekBar) {
                    int progress = seekBar.getProgress();
                    course.setProgress(progress);
                    if (progress >= 100) {
                        course.setStatus("Completed");
                    } else {
                        course.setStatus("In Progress");
                    }
                    jobRepository.updateCourseProgress(course.getId(), progress);
                    
                    // Refresh Graph
                    progressGraph.setCourses(courses);
                }
            });

            return convertView;
        }
    }
}
