package com.example.testwearapp;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.wearable.Node;
import com.google.android.gms.wearable.Wearable;

import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity  {
    //watch activity

    private static final String CONTROL_START = "/wear_start";
    private static final String CONTROL_STOP = "/wear_stop";

    private TextView textViewConnection,textViewCounter;
    private Button btnStart, btnStop;

    private boolean isRecording = false;
    private String connectedNodeId = null;
    private Runnable timerRunnable;
    private long startTime = 0;
    private Handler handler = new Handler();


    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);



        textViewConnection = findViewById(R.id.textViewConnection);
        textViewCounter = findViewById(R.id.textViewCounter);
        btnStart = findViewById(R.id.btnStart);
        btnStop = findViewById(R.id.btnStop);



        btnStart.setOnClickListener(v -> startRecording());
        btnStop.setOnClickListener(v -> stopRecording());

        checkMobileConnection();
        timerRunnable = new Runnable() {
            @Override
            public void run() {
                if (isRecording) {
                    long elapsedSeconds = (System.currentTimeMillis() - startTime) / 1000;
                    textViewCounter.setText("Recording Time: " + elapsedSeconds + "s");
                    handler.postDelayed(this, 1000); // update every 1 sec
                }

            }
        };
    }
    @Override
    protected void onResume() {
        super.onResume();
        checkMobileConnection();
    }

    private void checkMobileConnection() {
        Wearable.getNodeClient(this).getConnectedNodes()
                .addOnSuccessListener(nodes -> {
                    if (!nodes.isEmpty()) {
                        connectedNodeId = nodes.get(0).getId();
                        textViewConnection.setText("Mobile Connection: Connected");
                    } else {
                        connectedNodeId = null;
                        textViewConnection.setText("Mobile Connection: Not Connected");
                    }
                });
    }

    private void startRecording() {
        if (connectedNodeId == null) {
            Toast.makeText(this, "No phone connected", Toast.LENGTH_SHORT).show();
            return;
        }



        if (isRecording) return;

        isRecording = true;
        btnStart.setEnabled(false);
        btnStop.setEnabled(true);

        textViewCounter.setText("Starting in 5s...");
        Toast.makeText(this, "Recording will start in 5 seconds", Toast.LENGTH_SHORT).show();

        // Delay the start of the service by 10 seconds
        handler.postDelayed(() -> {
            isRecording = true;
            // Notify phone to start recording
            Wearable.getMessageClient(this).sendMessage(connectedNodeId, CONTROL_START, new byte[0]);

            // Start the background service
            Intent serviceIntent = new Intent(this, WearSensorService.class);
            startService(serviceIntent);

            startTime = System.currentTimeMillis();
            handler.post(timerRunnable);

            // Start the recording screen (keeps screen on)
            Intent intent = new Intent(this, RecordingActivity.class);
            startActivity(intent);

            Toast.makeText(this, "Recording started in background", Toast.LENGTH_SHORT).show();
        }, 5000);


    }
    private void stopRecording() {
        if (!isRecording) return;

        isRecording = false;
        btnStart.setEnabled(true);
        btnStop.setEnabled(false);



        // notify phone to close CSV
        Wearable.getMessageClient(this).sendMessage(
                connectedNodeId,
                CONTROL_STOP,
                new byte[0]
        );

        Intent serviceIntent = new Intent(this, WearSensorService.class);
        stopService(serviceIntent);

        handler.removeCallbacks(timerRunnable);
        textViewCounter.setText("Recording Time: 0s");
        Toast.makeText(this, "Recording stopped", Toast.LENGTH_SHORT).show();
    }



}