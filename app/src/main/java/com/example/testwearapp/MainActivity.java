package com.example.testwearapp;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.google.android.gms.wearable.MessageClient;
import com.google.android.gms.wearable.MessageEvent;
import com.google.android.gms.wearable.Wearable;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements MessageClient.OnMessageReceivedListener {
    //Mobile Activity
    private static final String MESSAGE_PATH = "/send_text";
    private static final int REQUEST_PERMISSION_CODE = 123;
    private TextView textViewReceived, textViewConnection, textViewCounter;
    private CheckBox checkBoxAccelerometer, checkBoxGyroscope, checkBoxGravity, checkBoxMagnetometer;
    private Button btnStart, btnStop;
    private boolean isRecording = false;
    private long startTime = 0;
    private Handler handler = new Handler();
    private Runnable timerRunnable;
    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);


        textViewConnection = findViewById(R.id.textViewConnection);
        textViewCounter = findViewById(R.id.textViewCounter);
        checkBoxAccelerometer = findViewById(R.id.checkBoxAccelerometer);
        checkBoxGyroscope = findViewById(R.id.checkBoxGyroscope);
        checkBoxGravity = findViewById(R.id.checkBoxGravity);
        checkBoxMagnetometer = findViewById(R.id.checkBoxMagnetometer);
        btnStart = findViewById(R.id.btnStart);
        btnStop = findViewById(R.id.btnStop);

        btnStart.setOnClickListener(v -> startRecording());
        btnStop.setOnClickListener(v -> stopRecording());

        btnStart.setEnabled(true);
        btnStop.setEnabled(false);

        // ask permissions for storage
        checkPermissions();
        // check connection with watch
        checkWearConnection();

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
    protected void onPause() {
        super.onPause();
        Wearable.getMessageClient(this).removeListener(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Wearable.getMessageClient(this).addListener(this);
    }

    //  WEAR MESSAGE RECEIVING ----------------------
    @Override
    public void onMessageReceived(@NonNull MessageEvent messageEvent) {
//        if (messageEvent.getPath().equals(MESSAGE_PATH)) {
//            String receivedText = new String(messageEvent.getData(), StandardCharsets.UTF_8);
//            runOnUiThread(() -> textViewReceived.setText("Received: " + receivedText));
//        }
//
//        String path = messageEvent.getPath();
//        if (path.equals(MESSAGE_PATH)) {
//            // existing text message from wear
//            String receivedText = new String(messageEvent.getData(), StandardCharsets.UTF_8);
//            runOnUiThread(() -> textViewReceived.setText("Received: " + receivedText));
//        }


    }


    //CONNECTION CHECK ----------------------
    private void checkWearConnection() {
        Wearable.getNodeClient(this).getConnectedNodes()
                .addOnSuccessListener(nodes -> {
                    if (!nodes.isEmpty()) {
                        textViewConnection.setText("Watch Connection: Connected");
                    } else {
                        textViewConnection.setText("Watch Connection: Not Connected");
                    }
                });
    }

    //  RECORDING ----------------------
    private void startRecording() {
        if (!checkBoxAccelerometer.isChecked() && !checkBoxGyroscope.isChecked() && !checkBoxGravity.isChecked() && !checkBoxMagnetometer.isChecked()) {
            Toast.makeText(this, "Enable at least One Sensor first!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (isRecording) return;

        btnStart.setEnabled(false);
        btnStop.setEnabled(true);
        textViewCounter.setText("Starting in 5s...");
        Toast.makeText(this, "Recording will start in 5 seconds", Toast.LENGTH_SHORT).show();

        handler.postDelayed(() -> {
            isRecording = true;
            Intent serviceIntent = new Intent(this, SensorDataService.class);
            serviceIntent.putExtra("RECORD_ACCEL", checkBoxAccelerometer.isChecked());
            serviceIntent.putExtra("RECORD_GYRO", checkBoxGyroscope.isChecked());
            serviceIntent.putExtra("RECORD_GRAVITY", checkBoxGravity.isChecked());
            serviceIntent.putExtra("RECORD_MAGNETO", checkBoxMagnetometer.isChecked());
            startService(serviceIntent);

            startTime = System.currentTimeMillis();
            handler.post(timerRunnable);
            Toast.makeText(this, "Recording started in background.", Toast.LENGTH_LONG).show();
        }, 5000);

    }

    private void stopRecording() {
        if (!isRecording) return;

        isRecording = false;
        btnStart.setEnabled(true);
        btnStop.setEnabled(false);
        handler.removeCallbacks(timerRunnable);
        textViewCounter.setText("Recording Time: 0s");

        Intent serviceIntent = new Intent(this, SensorDataService.class);
        stopService(serviceIntent);

        Toast.makeText(this, "Recording stopped. File saved.", Toast.LENGTH_LONG).show();


    }


    // PERMISSIONS ----------------------
    private void checkPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                    REQUEST_PERMISSION_CODE);
        }
    }
}