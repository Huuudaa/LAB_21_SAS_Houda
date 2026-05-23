package com.example.lab_21_sas_houda.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

public class LineChartView extends View {

    private final List<Float> values = new ArrayList<>();
    private final int maxPoints = 80;

    private final Paint axisPaint = new Paint();
    private final Paint linePaint = new Paint();
    private final Paint textPaint = new Paint();
    private final Paint fillPaint = new Paint();

    public LineChartView(Context context) {
        super(context);

        axisPaint.setColor(Color.LTGRAY);
        axisPaint.setStrokeWidth(3);
        axisPaint.setAntiAlias(true);

        linePaint.setColor(Color.rgb(33, 150, 243));
        linePaint.setStrokeWidth(5);
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setAntiAlias(true);

        fillPaint.setColor(Color.argb(40, 33, 150, 243));
        fillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setAntiAlias(true);

        textPaint.setColor(Color.DKGRAY);
        textPaint.setTextSize(30);
        textPaint.setAntiAlias(true);
    }

    public void addValue(float value) {
        if (values.size() >= maxPoints) {
            values.remove(0);
        }
        values.add(value);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();

        // Background
        canvas.drawColor(Color.argb(10, 0, 0, 0));

        // Axes
        canvas.drawLine(40, height - 40, width - 20, height - 40, axisPaint);
        canvas.drawLine(40, 20, 40, height - 40, axisPaint);

        if (values.size() < 2) {
            canvas.drawText("En attente des données...", 60, height / 2f, textPaint);
            return;
        }

        float min = Float.MAX_VALUE;
        float max = -Float.MAX_VALUE;

        for (float value : values) {
            min = Math.min(min, value);
            max = Math.max(max, value);
        }

        if (max == min) {
            max = min + 1;
        }

        // Build line path
        Path path = new Path();
        Path fillPath = new Path();

        for (int i = 0; i < values.size(); i++) {
            float x = 40 + i * ((width - 80f) / (maxPoints - 1));
            float normalizedValue = (values.get(i) - min) / (max - min);
            float y = height - 40 - normalizedValue * (height - 80);

            if (i == 0) {
                path.moveTo(x, y);
                fillPath.moveTo(x, height - 40);
                fillPath.lineTo(x, y);
            } else {
                path.lineTo(x, y);
                fillPath.lineTo(x, y);
            }
        }

        // Close fill path
        float lastX = 40 + (values.size() - 1) * ((width - 80f) / (maxPoints - 1));
        fillPath.lineTo(lastX, height - 40);
        fillPath.close();

        canvas.drawPath(fillPath, fillPaint);
        canvas.drawPath(path, linePaint);

        // Min/Max label
        textPaint.setColor(Color.rgb(33, 150, 243));
        canvas.drawText(String.format("Min: %.2f  Max: %.2f", min, max), 60, 45, textPaint);
    }
}
