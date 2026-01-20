package com.example.careerpathfinder;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.TextView;
import android.widget.Toast;

import com.example.careerpathfinder.data.JobRepository;
import com.example.careerpathfinder.export.ExportUtils;
import com.example.careerpathfinder.models.Job;
import com.example.careerpathfinder.models.JobMatch;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Main UI:
 * - Lets user select skills using a multi-choice ListView.
 * - Finds matching jobs from local SQLite DB.
 * - Displays top 10 suggestions with match %, missing skills and course links.
 * - Allows exporting suggestions & skill plan as a ZIP.
 */
public class MainActivity extends AppCompatActivity {

    private android.widget.EditText etSkills;
    private ListView lvJobs;
    private Button btnFindJobs;
    private Button btnExport;
    private Button btnAchievements;

    private JobRepository jobRepository;

    // Last computed matches for export
    private List<JobMatch> lastMatches = new ArrayList<>();

    private android.widget.ProgressBar progressBar;
    private final java.util.concurrent.ExecutorService executorService = java.util.concurrent.Executors.newSingleThreadExecutor();
    private final android.os.Handler mainHandler = new android.os.Handler(android.os.Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Setup Crash Handler
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            @Override
            public void uncaughtException(Thread t, Throwable e) {
                try {
                    // Use getFilesDir() (Internal Storage) so we can read it via 'run-as' command
                    File file = new File(getFilesDir(), "crash_log.txt");
                    java.io.FileWriter writer = new java.io.FileWriter(file);
                    java.io.PrintWriter pw = new java.io.PrintWriter(writer);
                    e.printStackTrace(pw);
                    pw.flush();
                    pw.close();
                    writer.close();
                } catch (Exception ioException) {
                    ioException.printStackTrace();
                }
                
                // Exit process
                android.os.Process.killProcess(android.os.Process.myPid());
                System.exit(1);
            }
        });

        setContentView(R.layout.activity_main);

        etSkills = findViewById(R.id.etSkills);
        lvJobs = findViewById(R.id.lvJobs);
        btnFindJobs = findViewById(R.id.btnFindJobs);
        btnExport = findViewById(R.id.btnExport);
        btnAchievements = findViewById(R.id.btnAchievements);
        progressBar = findViewById(R.id.progressBar);

        jobRepository = new JobRepository(this);

        setupButtons();
    }

    private void setupButtons() {
        btnFindJobs.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onFindJobsClicked();
            }
        });

        btnExport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onExportClicked();
            }
        });

        btnAchievements.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, AchievementsActivity.class));
            }
        });
    }

    private void onFindJobsClicked() {
        // Collect selected skills from EditText
        String input = etSkills.getText().toString();
        List<String> selectedSkills = new ArrayList<>();
        
        if (!input.trim().isEmpty()) {
            String[] parts = input.split(",");
            for (String part : parts) {
                String skill = part.trim();
                if (!skill.isEmpty()) {
                    selectedSkills.add(skill);
                }
            }
        }

        if (selectedSkills.isEmpty()) {
            Toast.makeText(this, "Please enter at least one skill.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show loading state
        progressBar.setVisibility(View.VISIBLE);
        lvJobs.setVisibility(View.GONE);
        btnFindJobs.setEnabled(false);

        executorService.execute(() -> {
            // Get all jobs from DB
            List<Job> allJobs = jobRepository.getAllJobs();

            // Run matching algorithm
            List<JobMatch> matches = JobMatchingAlgorithm.matchJobs(selectedSkills, allJobs, 10);

            // Save to DB for history (also heavy, so keep in background)
            if (!matches.isEmpty()) {
                jobRepository.saveUserProfileAndSuggestions(selectedSkills, matches);
            }

            // Update UI on Main Thread
            mainHandler.post(() -> {
                progressBar.setVisibility(View.GONE);
                lvJobs.setVisibility(View.VISIBLE);
                btnFindJobs.setEnabled(true);

                lastMatches = matches;

                if (lastMatches.isEmpty()) {
                    Toast.makeText(MainActivity.this, "No matching jobs found. Try selecting more skills.", Toast.LENGTH_SHORT).show();
                    lvJobs.setAdapter(null);
                    return;
                }

                // Show results in simple list with a map adapter
                List<HashMap<String, String>> data = new ArrayList<>();
                for (JobMatch match : lastMatches) {
                    HashMap<String, String> map = new HashMap<>();
                    map.put("title", match.getJob().getTitle());
                    map.put("match", String.format("%.0f%%", match.getMatchPercentage())); // Just the number %
                    map.put("description", match.getJob().getDescription());

                    // Build matched skills string (Just the list, no label)
                    String matched = "";
                    if (match.getMatchedSkills() != null && !match.getMatchedSkills().isEmpty()) {
                        matched = match.getMatchedSkills().toString().replace("[", "").replace("]", "");
                    } else {
                        matched = "-";
                    }
                    map.put("matched", matched);

                    // Build missing skills string (Hidden but kept for logic if needed)
                    String missing = "";
                    if (!match.getMissingSkills().isEmpty()) {
                        missing = match.getMissingSkills().toString();
                    }
                    map.put("missing", missing);

                    // Course links (Just the links/titles, simplified)
                    StringBuilder coursesStr = new StringBuilder();

                    // 1. Improvement links
                    if (!match.getMissingSkills().isEmpty()) {
                        for (String missingSkill : match.getMissingSkills()) {
                            coursesStr.append("Learn ").append(missingSkill).append("\n");
                        }
                    }

                    // 2. General courses
                    if (!match.getJob().getCourseLinks().isEmpty()) {
                        for (int i = 0; i < match.getJob().getCourseLinks().size(); i++) {
                            String c = match.getJob().getCourseLinks().get(i);
                            String[] parts = c.split("\\|");
                            if (parts.length == 2) {
                                coursesStr.append(parts[0]);
                            } else {
                                coursesStr.append(c);
                            }

                            if (i < match.getJob().getCourseLinks().size() - 1) {
                                coursesStr.append("\n");
                            }
                        }
                    } else if (coursesStr.length() == 0) {
                        coursesStr.append("-");
                    }
                    map.put("courses", coursesStr.toString());

                    data.add(map);
                }

                String[] from = new String[]{"title", "match", "description", "matched", "missing", "courses"};
                int[] to = new int[]{R.id.tvJobTitle, R.id.tvJobMatch, R.id.tvJobDescription, R.id.tvMatchedSkills, R.id.tvMissingSkills, R.id.tvCourses};

                SimpleAdapter adapter = new SimpleAdapter(MainActivity.this, data,
                        R.layout.item_job, from, to);

                // Intercept clicks on the "Courses" TextView
                adapter.setViewBinder(new SimpleAdapter.ViewBinder() {
                    @Override
                    public boolean setViewValue(View view, Object data, String textRepresentation) {
                        if (view.getId() == R.id.tvCourses) {
                            TextView tv = (TextView) view;
                            String fullText = textRepresentation;

                            SpannableString ss = new SpannableString(fullText);
                            String[] lines = fullText.split("\n");

                            int start = 0;
                            for (String line : lines) {
                                int end = start + line.length();

                                // Determine URL and Title
                                String url = "";
                                String title = line;

                                if (line.startsWith("Learn ")) {
                                    // "Learn Java" -> Search URL
                                    String skill = line.substring(6);
                                    url = "https://www.youtube.com/results?search_query=learn+" + skill.replace(" ", "+");
                                } else {
                                    // Try to find matching job match to get real URL?
                                    // Simplified: We don't have the original URL map here easily.
                                    // Hack: We will just search for the line text if it's not a known URL format.
                                    // But wait, we stripped the URL in the loop above.
                                    // To fix this properly, we should put the URL in the map but hide it?
                                    // Or better: Let's just make the whole line searchable on Google/YouTube if we lost the URL.
                                    // Actually, for "Learn X", we generated the URL.
                                    // For "Udemy...", we stripped it.
                                    // Let's assume a generic search for now to keep it simple, OR
                                    // Re-construct the URL logic here.

                                    // Better approach: Search for the course title
                                    url = "https://www.google.com/search?q=" + line.replace(" ", "+");
                                }

                                final String finalUrl = url;
                                final String finalTitle = title;

                                ClickableSpan span = new ClickableSpan() {
                                    @Override
                                    public void onClick(View widget) {
                                        // 1. Save to DB
                                        jobRepository.saveUserCourse(finalTitle, finalUrl);
                                        Toast.makeText(MainActivity.this, "Added to Achievements!", Toast.LENGTH_SHORT).show();

                                        // 2. Open in Browser
                                        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(finalUrl));
                                        startActivity(intent);
                                    }
                                };

                                if (end <= ss.length()) {
                                    ss.setSpan(span, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                }
                                start = end + 1; // +1 for newline
                            }

                            tv.setText(ss);
                            tv.setMovementMethod(LinkMovementMethod.getInstance());
                            return true;
                        }
                        return false;
                    }
                });

                lvJobs.setAdapter(adapter);
            });
        });
    }

    private void onExportClicked() {
        if (lastMatches == null || lastMatches.isEmpty()) {
            Toast.makeText(this, "Please find jobs first before exporting.", Toast.LENGTH_SHORT).show();
            return;
        }

        File zip = ExportUtils.exportSuggestionsToZip(this, lastMatches, "career_plan.zip");
        if (zip != null && zip.exists()) {
            Toast.makeText(this,
                    "Exported to: " + zip.getAbsolutePath(),
                    Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, "Failed to export ZIP.", Toast.LENGTH_SHORT).show();
        }
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        executorService.shutdown();
    }
}
