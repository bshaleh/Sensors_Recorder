package com.example.testwearapp;

import android.os.Environment;
import android.util.Log;

import androidx.annotation.NonNull;

import com.google.android.gms.wearable.MessageEvent;
import com.google.android.gms.wearable.WearableListenerService;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class WearDataListenerService extends WearableListenerService {
    private static final String SENSOR_PATH_ACCEL = "/wear_accel_data";
    private static final String SENSOR_PATH_GYRO = "/wear_gyro_data";
    private static final String SENSOR_PATH_GRAVITY = "/wear_gravity_data";
    private static final String SENSOR_PATH_MAGNETOMETER = "/wear_magnetometer_data";
    private static final String CONTROL_START = "/wear_start";
    private static final String CONTROL_STOP = "/wear_stop";
    private FileWriter accelCsvWriter;
    private FileWriter gyroCsvWriter;
    private FileWriter gravityCsvWriter;
    private FileWriter magnetoCsvWriter;
    private long startAccelTimestamp = 0;
    private long startGyroTimestamp = 0;
    private long startGravityTimestamp = 0;
    private long startMagnetoTimestamp = 0;

    @Override
    public void onMessageReceived(@NonNull MessageEvent messageEvent) {
        String path = messageEvent.getPath();

        if (path.equals(CONTROL_START)) {
            createNewWatchCsv();
        } else if (path.equals(SENSOR_PATH_ACCEL)) {
            String line = new String(messageEvent.getData());
            appendToWatchCsv(line,"accel");
        } else if (path.equals(SENSOR_PATH_GYRO)) { // New condition
            String line = new String(messageEvent.getData());
            appendToWatchCsv(line, "gyro");
        }else if (path.equals(SENSOR_PATH_GRAVITY)) { // New condition
            String line = new String(messageEvent.getData());
            appendToWatchCsv(line, "gravity");
        } else if (path.equals(SENSOR_PATH_MAGNETOMETER)) { // New condition
            String line = new String(messageEvent.getData());
            appendToWatchCsv(line, "magnetometer");
        }else if (path.equals(CONTROL_STOP)) {
            closeWatchCsv();
        }
    }

    long now = System.currentTimeMillis();
    long timestampSeconds = now / 1000;  // absolute timestamp (seconds)
    double timeline = (timestampSeconds - startAccelTimestamp) / 1000.0; // relative in seconds
    private void createNewWatchCsv() {
        startAccelTimestamp = System.currentTimeMillis();
        startGyroTimestamp = System.currentTimeMillis();
        startGravityTimestamp = System.currentTimeMillis();
        startMagnetoTimestamp = System.currentTimeMillis();
        try {
            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            File folder = new File(downloadsDir, "SensorDataWatch");
            if (!folder.exists()) folder.mkdirs();

            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());

            File accelFile  = new File(folder, "watch_accel_" + timeStamp + ".csv");
            accelCsvWriter = new FileWriter(accelFile);
            accelCsvWriter.append("Timestamp(s),Timeline(s),X,Y,Z\n");

            File gyroFile = new File(folder, "watch_gyro_" + timeStamp + ".csv");
            gyroCsvWriter = new FileWriter(gyroFile);
            gyroCsvWriter.append("Timestamp(s),Timeline(s),X,Y,Z\n");

            File gravityFile = new File(folder, "watch_gravity_" + timeStamp + ".csv");
            gravityCsvWriter = new FileWriter(gravityFile);
            gravityCsvWriter.append("Timestamp(s),Timeline(s),X,Y,Z\n");

            File magnetoFile = new File(folder, "watch_magneto_" + timeStamp + ".csv"); // New file
            magnetoCsvWriter = new FileWriter(magnetoFile);
            magnetoCsvWriter.append("Timestamp(s),Timeline(s),X,Y,Z\n");


            Log.d("WearDataService", "Watch recording started: " + accelFile .getAbsolutePath());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    private void appendToWatchCsv(String line, String sensorType) {
        try {

            if ("accel".equals(sensorType) && accelCsvWriter != null) {
                accelCsvWriter.append(line).append("\n");
            } else if ("gyro".equals(sensorType) && gyroCsvWriter != null) {
                gyroCsvWriter.append(line).append("\n");
            }
            else if ("gravity".equals(sensorType) && gravityCsvWriter != null) {
                gravityCsvWriter.append(line).append("\n");
            }
            else if ("magnetometer".equals(sensorType) && magnetoCsvWriter != null) { // New condition
                magnetoCsvWriter.append(line).append("\n");
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void closeWatchCsv() {
        try {
            if (accelCsvWriter != null) {
                accelCsvWriter.flush();
                accelCsvWriter.close();
                accelCsvWriter = null;

            }
            if (gyroCsvWriter != null) {
                gyroCsvWriter.flush();
                gyroCsvWriter.close();
                gyroCsvWriter = null;
            }
            if (gravityCsvWriter != null) {
                gravityCsvWriter.flush();
                gravityCsvWriter.close();
                gravityCsvWriter = null;
            }
            if (magnetoCsvWriter != null) { // New condition
                magnetoCsvWriter.flush();
                magnetoCsvWriter.close();
                magnetoCsvWriter = null;
            }
            Log.d("WearDataService", "Watch recording stopped");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
