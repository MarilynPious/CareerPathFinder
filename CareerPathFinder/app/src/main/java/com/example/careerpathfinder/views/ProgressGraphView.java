package com.example.careerpathfinder.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import com.example.careerpathfinder.models.UserCourse;

import java.util.ArrayList;
import java.util.List;

public class ProgressGraphView extends View {

    private List<UserCourse> courses = new ArrayList<>();
    private Paint barPaint;
    private Paint axisPaint;
    private Paint textPaint;

    public ProgressGraphView(Context context) {
        super(context);
        init();
    }

    public ProgressGraphView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        barPaint = new Paint();
        barPaint.setColor(Color.parseColor("#6200EE")); // Purple
        barPaint.setStyle(Paint.Style.FILL);

        axisPaint = new Paint();
        axisPaint.setColor(Color.BLACK);
        axisPaint.setStrokeWidth(5f);

        textPaint = new Paint();
        textPaint.setColor(Color.BLACK);
        textPaint.setTextSize(30f);
        textPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setCourses(List<UserCourse> courses) {
        this.courses = courses;
        invalidate(); // Redraw
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (courses == null || courses.isEmpty()) return;

        int width = getWidth();
        int height = getHeight();
        int padding = 50;

        // Draw Axes
        canvas.drawLine(padding, padding, padding, height - padding, axisPaint); // Y Axis
        canvas.drawLine(padding, height - padding, width - padding, height - padding, axisPaint); // X Axis

        // Draw Bars
        int numBars = courses.size();
        int availableWidth = width - (2 * padding);
        int barWidth = availableWidth / (numBars * 2); // Space between bars
        int startX = padding + barWidth / 2;

        for (int i = 0; i < numBars; i++) {
            UserCourse course = courses.get(i);
            int progress = course.getProgress(); // 0 to 100

            // Calculate bar height based on progress
            // Max height is (height - 2*padding)
            float barHeight = (progress / 100f) * (height - 2 * padding);
            
            float left = startX + (i * 2 * barWidth);
            float top = (height - padding) - barHeight;
            float right = left + barWidth;
            float bottom = height - padding;

            // Draw Bar
            canvas.drawRect(left, top, right, bottom, barPaint);

            // Draw Text (Progress %)
            canvas.drawText(progress + "%", (left + right) / 2, top - 10, textPaint);
        }
    }
}
