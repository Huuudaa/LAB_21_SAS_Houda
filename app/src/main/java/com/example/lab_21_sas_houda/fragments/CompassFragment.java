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

public class CompassFragment extends Fragment implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor accelerometer;
    private Sensor magnetometer;

    private TextView directionView;
    private TextView degreesView;

    private final float[] gravityValues = new float[3];
    private final float[] magneticValues = new float[3];

    private boolean hasGravity = false;
    private boolean hasMagnetic = false;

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
        titleView.setText("🧭 Boussole Numérique");
        titleView.setTextSize(24);
        titleView.setTextColor(Color.rgb(33, 150, 243));
        titleView.setPadding(0, 0, 0, 32);

        degreesView = new TextView(requireContext());
        degreesView.setTextSize(18);
        degreesView.setPadding(0, 8, 0, 8);

        directionView = new TextView(requireContext());
        directionView.setTextSize(48);
        directionView.setTextColor(Color.rgb(63, 81, 181));
        directionView.setPadding(0, 16, 0, 0);

        layout.addView(titleView);
        layout.addView(degreesView);
        layout.addView(directionView);

        sensorManager = (SensorManager)
                requireActivity().getSystemService(Context.SENSOR_SERVICE);

        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);

        return layout;
    }

    @Override
    public void onResume() {
        super.onResume();

        if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI);
        }

        if (magnetometer != null) {
            sensorManager.registerListener(this, magnetometer, SensorManager.SENSOR_DELAY_UI);
        }

        if (accelerometer == null || magnetometer == null) {
            degreesView.setText("Boussole indisponible : capteur manquant.");
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {

        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            System.arraycopy(event.values, 0, gravityValues, 0, 3);
            hasGravity = true;
        }

        if (event.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
            System.arraycopy(event.values, 0, magneticValues, 0, 3);
            hasMagnetic = true;
        }

        if (hasGravity && hasMagnetic) {
            float[] rotationMatrix = new float[9];
            float[] orientation = new float[3];

            boolean success = SensorManager.getRotationMatrix(
                    rotationMatrix,
                    null,
                    gravityValues,
                    magneticValues);

            if (success) {
                SensorManager.getOrientation(rotationMatrix, orientation);

                float azimuthRadians = orientation[0];
                float azimuthDegrees = (float) Math.toDegrees(azimuthRadians);

                if (azimuthDegrees < 0) {
                    azimuthDegrees += 360;
                }

                String dirName = getDirectionName(azimuthDegrees);

                degreesView.setText(String.format("Direction : %.1f°", azimuthDegrees));
                directionView.setText(getDirectionEmoji(dirName) + " " + dirName);
            }
        }
    }

    private String getDirectionName(float degree) {
        if (degree >= 337.5 || degree < 22.5) return "Nord";
        else if (degree < 67.5)  return "Nord-Est";
        else if (degree < 112.5) return "Est";
        else if (degree < 157.5) return "Sud-Est";
        else if (degree < 202.5) return "Sud";
        else if (degree < 247.5) return "Sud-Ouest";
        else if (degree < 292.5) return "Ouest";
        else return "Nord-Ouest";
    }

    private String getDirectionEmoji(String direction) {
        switch (direction) {
            case "Nord":      return "⬆️";
            case "Nord-Est":  return "↗️";
            case "Est":       return "➡️";
            case "Sud-Est":   return "↘️";
            case "Sud":       return "⬇️";
            case "Sud-Ouest": return "↙️";
            case "Ouest":     return "⬅️";
            case "Nord-Ouest":return "↖️";
            default:          return "🧭";
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }
}
