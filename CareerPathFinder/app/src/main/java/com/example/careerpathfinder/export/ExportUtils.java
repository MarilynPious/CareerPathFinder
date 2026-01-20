package com.example.careerpathfinder.export;

import android.content.Context;

import com.example.careerpathfinder.models.JobMatch;

                import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Utility for exporting job suggestions and skills improvement plan as a ZIP.
 */
public class ExportUtils {

    /**
     * Creates a ZIP file containing a human-readable text file and a JSON-like file
     * describing the suggestions. The zip is stored in the app's external files dir.
     *
     * @param context    context
     * @param matches    last computed matches
     * @param zipName    name of the resulting ZIP (e.g. "career_plan.zip")
     * @return File to the created ZIP, or null on failure
     */
    public static File exportSuggestionsToZip(Context context,
                                              List<JobMatch> matches,
                                              String zipName) {
        if (matches == null || matches.isEmpty()) {
            return null;
        }

        try {
            File externalDir = context.getExternalFilesDir(null);
            if (externalDir == null) {
                externalDir = context.getFilesDir();
            }

            File zipFile = new File(externalDir, zipName);

            FileOutputStream fos = new FileOutputStream(zipFile);
            ZipOutputStream zos = new ZipOutputStream(fos);

            // 1) human-readable text
            zos.putNextEntry(new ZipEntry("career_plan.txt"));
            Writer writer = new BufferedWriter(new OutputStreamWriter(zos));
            writer.write("Career Plan - Job Suggestions\n");
            writer.write("================================\n\n");

            for (JobMatch match : matches) {
                writer.write("Job Title: " + match.getJob().getTitle() + "\n");
                writer.write(String.format("Match: %.2f%%\n", match.getMatchPercentage()));
                writer.write("Description: " + match.getJob().getDescription() + "\n");
                writer.write("Qualifications: " + match.getJob().getQualifications() + "\n");
                writer.write("Missing Skills: " + match.getMissingSkills() + "\n");
                writer.write("Recommended Courses:\n");
                for (String c : match.getJob().getCourseLinks()) {
                    writer.write("  - " + c + "\n");
                }
                writer.write("\n----------------------------\n\n");
            }

            writer.flush();
            zos.closeEntry(); // closes career_plan.txt entry (not the stream)

            // 2) simple JSON-like format
            zos.putNextEntry(new ZipEntry("career_plan.json"));
            Writer writerJson = new BufferedWriter(new OutputStreamWriter(zos));
            writerJson.write("[\n");
            for (int i = 0; i < matches.size(); i++) {
                JobMatch m = matches.get(i);
                writerJson.write("  {\n");
                writerJson.write("    \"title\": \"" + escapeJson(m.getJob().getTitle()) + "\",\n");
                writerJson.write(String.format("    \"matchPercentage\": %.2f,\n", m.getMatchPercentage()));
                writerJson.write("    \"description\": \"" + escapeJson(m.getJob().getDescription()) + "\",\n");
                writerJson.write("    \"qualifications\": \"" + escapeJson(m.getJob().getQualifications()) + "\",\n");
                writerJson.write("    \"missingSkills\": \"" + escapeJson(m.getMissingSkills().toString()) + "\",\n");
                writerJson.write("    \"courses\": \"" + escapeJson(m.getJob().getCourseLinks().toString()) + "\"\n");
                writerJson.write("  }");
                if (i < matches.size() - 1) {
                    writerJson.write(",");
                }
                writerJson.write("\n");
            }
            writerJson.write("]\n");
            writerJson.flush();
            zos.closeEntry();

            zos.close();
            fos.close();

            return zipFile;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static String escapeJson(String input) {
        if (input == null) return "";
        return input.replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "");
    }
}
