package com.example.lab_21_sas_houda.fragments;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

public class StepCounterFragment extends Fragment implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor stepCounterSensor;
    private TextView stepsView;
    private TextView sessionView;

    private float initialSteps = -1;

    private final ActivityResultLauncher<String> permissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    isGranted -> {
                        if (isGranted) {
                            startSensor();
                        } else {
                            stepsView.setText("Permission refusée.\nVeuillez autoriser la reconnaissance d'activité dans les paramètres.");
                        }
                    });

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
        titleView.setText("Compteur de Pas");
        titleView.setTextSize(24);
        titleView.setTextColor(Color.rgb(33, 150, 243));
        titleView.setPadding(0, 0, 0, 32);

        stepsView = new TextView(requireContext());
        stepsView.setTextSize(20);
        stepsView.setPadding(0, 8, 0, 8);

        sessionView = new TextView(requireContext());
        sessionView.setTextSize(36);
        sessionView.setTextColor(Color.rgb(76, 175, 80));
        sessionView.setPadding(0, 16, 0, 0);

        layout.addView(titleView);
        layout.addView(stepsView);
        layout.addView(sessionView);

        sensorManager = (SensorManager)
                requireActivity().getSystemService(Context.SENSOR_SERVICE);

        stepCounterSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);

        return layout;
    }

    @Override
    public void onResume() {
        super.onResume();

        if (stepCounterSensor == null) {
            stepsView.setText("Capteur de pas indisponible sur ce dispositif.");
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                && ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACTIVITY_RECOGNITION)
                != PackageManager.PERMISSION_GRANTED) {

            permissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION);
        } else {
            startSensor();
        }
    }

    private void startSensor() {
        sensorManager.registerListener(
                this,
                stepCounterSensor,
                SensorManager.SENSOR_DELAY_NORMAL);
        stepsView.setText("Capteur actif — marchez pour compter les pas...");
    }

    @Override
    public void onPause() {
        super.onPause();
        // Unregister to preserve battery
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        float totalStepsSinceBoot = event.values[0];

        if (initialSteps < 0) {
            initialSteps = totalStepsSinceBoot;
        }

        int sessionSteps = (int) (totalStepsSinceBoot - initialSteps);

        stepsView.setText(
                "Pas depuis le dernier redémarrage : " + (int) totalStepsSinceBoot);
        sessionView.setText("🚶 Pas de la session : " + sessionSteps);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }
}
