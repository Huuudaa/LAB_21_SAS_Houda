package com.example.lab_21_sas_houda.fragments;

import android.content.Context;
import android.graphics.Color;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.LinkedList;
import java.util.Queue;

public class ActivityRecognitionFragment extends Fragment implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor accelerometer;

    private TextView rawDataView;
    private TextView activityView;

    private final float[] gravity = new float[3];
    private final Queue<Float> movementWindow = new LinkedList<>();

    private static final int WINDOW_SIZE = 30;
    private static final float ALPHA = 0.8f;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup parent,
            @Nullable Bundle savedInstanceState) {

        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 32, 32, 32);

        TextView titleView = new TextView(requireContext());
        titleView.setText("Reconnaissance d'activité");
        titleView.setTextSize(22);
        titleView.setTextColor(Color.rgb(33, 150, 243));
        titleView.setPadding(0, 0, 0, 24);

        rawDataView = new TextView(requireContext());
        rawDataView.setTextSize(14);
        rawDataView.setTextColor(Color.DKGRAY);
        rawDataView.setPadding(0, 0, 0, 24);

        activityView = new TextView(requireContext());
        activityView.setTextSize(32);
        activityView.setTextColor(Color.rgb(63, 81, 181));

        layout.addView(titleView);
        layout.addView(rawDataView);
        layout.addView(activityView);

        sensorManager = (SensorManager)
                requireActivity().getSystemService(Context.SENSOR_SERVICE);

        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);

        return layout;
    }

    @Override
    public void onResume() {
        super.onResume();

        if (accelerometer != null) {
            sensorManager.registerListener(
                    this,
                    accelerometer,
                    SensorManager.SENSOR_DELAY_GAME);
        } else {
            rawDataView.setText("Accéléromètre indisponible.");
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        float x = event.values[0];
        float y = event.values[1];
        float z = event.values[2];

        // Low-pass filter to isolate gravity
        gravity[0] = ALPHA * gravity[0] + (1 - ALPHA) * x;
        gravity[1] = ALPHA * gravity[1] + (1 - ALPHA) * y;
        gravity[2] = ALPHA * gravity[2] + (1 - ALPHA) * z;

        // Remove gravity component
        float linearX = x - gravity[0];
        float linearY = y - gravity[1];
        float linearZ = z - gravity[2];

        float movement = (float) Math.sqrt(
                linearX * linearX + linearY * linearY + linearZ * linearZ);

        addMovementValue(movement);

        String activity = classifyActivity(x, y, z);
        String emoji = getActivityEmoji(activity);

        rawDataView.setText(
                String.format("X : %.3f\nY : %.3f\nZ : %.3f\n\nMouvement linéaire : %.3f",
                        x, y, z, movement));

        activityView.setText(emoji + " " + activity);
    }

    private void addMovementValue(float movement) {
        if (movementWindow.size() >= WINDOW_SIZE) {
            movementWindow.poll();
        }
        movementWindow.add(movement);
    }

    private String classifyActivity(float x, float y, float z) {

        if (movementWindow.size() < WINDOW_SIZE) {
            return "Calibration...";
        }

        float mean = 0f;
        float max = 0f;

        for (float value : movementWindow) {
            mean += value;
            max = Math.max(max, value);
        }

        mean = mean / movementWindow.size();

        float variance = 0f;

        for (float value : movementWindow) {
            variance += (value - mean) * (value - mean);
        }

        variance = variance / movementWindow.size();

        float standardDeviation = (float) Math.sqrt(variance);

        if (max > 10f) {
            return "Saut";
        }

        if (standardDeviation > 1.2f) {
            return "Marche";
        }

        if (Math.abs(z) > 8f) {
            return "Stable / téléphone à plat";
        }

        if (Math.abs(y) > 7f || Math.abs(x) > 7f) {
            return "Assis ou debout";
        }

        return "Position stable";
    }

    private String getActivityEmoji(String activity) {
        switch (activity) {
            case "Saut":                    return "🤸";
            case "Marche":                  return "🚶";
            case "Stable / téléphone à plat": return "📱";
            case "Assis ou debout":         return "🧍";
            case "Calibration...":          return "⏳";
            default:                        return "🔵";
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }
}
