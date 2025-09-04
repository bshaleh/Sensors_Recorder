package com.example.testwearapp;

import android.app.Service;
import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Environment;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class SensorDataService extends Service implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor accelerometer, gyroSensor, gravitySensor, magnetometerSensor;
    private FileWriter csvWriter, gyroWriter, gravityWriter, magnetoWriter;
    private long startEventTimestamp = 0, startGyroTimestamp = 0, startGravityTimestamp = 0, startMagnetoTimestamp = 0;
    private boolean recordAccel, recordGyro, recordGravity, recordMagneto;

    @Override
    public void onCreate() {
        super.onCreate();
        // Initialize sensors here
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        gyroSensor = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
        gravitySensor = sensorManager.getDefaultSensor(Sensor.TYPE_GRAVITY);
        magnetometerSensor = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        if (intent != null) {
            recordAccel = intent.getBooleanExtra("RECORD_ACCEL", false);
            recordGyro = intent.getBooleanExtra("RECORD_GYRO", false);
            recordGravity = intent.getBooleanExtra("RECORD_GRAVITY", false);
            recordMagneto = intent.getBooleanExtra("RECORD_MAGNETO", false);

            try {
                File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                File folder = new File(downloadsDir, "SensorMobileData");
                if (!folder.exists()) folder.mkdirs();

                String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());

                if (recordAccel) {
                    File file = new File(folder, "accel_" + timeStamp + ".csv");
                    csvWriter = new FileWriter(file);
                    csvWriter.append("Timestamp(s),Timeline(s),X,Y,Z\n");
                    sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_NORMAL);
                }
                if (recordGyro) {
                    File gyroFile = new File(folder, "gyro_" + timeStamp + ".csv");
                    gyroWriter = new FileWriter(gyroFile);
                    gyroWriter.append("Timestamp(s),Timeline(s),X,Y,Z\n");
                    sensorManager.registerListener(this, gyroSensor, SensorManager.SENSOR_DELAY_NORMAL);
                }
                if (recordGravity) {
                    File gravityFile = new File(folder, "gravity_" + timeStamp + ".csv");
                    gravityWriter = new FileWriter(gravityFile);
                    gravityWriter.append("Timestamp(s),Timeline(s),X,Y,Z\n");
                    sensorManager.registerListener(this, gravitySensor, SensorManager.SENSOR_DELAY_NORMAL);
                }
                if (recordMagneto) {
                    File magnetoFile = new File(folder, "magnetometer_" + timeStamp + ".csv");
                    magnetoWriter = new FileWriter(magnetoFile);
                    magnetoWriter.append("Timestamp(s),Timeline(s),X,Y,Z\n");
                    sensorManager.registerListener(this, magnetometerSensor, SensorManager.SENSOR_DELAY_NORMAL);
                }

                Log.d("MobileSensorService", "Recording started.");
            } catch (IOException e) {
                e.printStackTrace();
                Log.e("MobileSensorService", "Error creating files: " + e.getMessage());
                stopSelf();
            }
        }
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        sensorManager.unregisterListener(this);
        try {
            if (csvWriter != null) {
                csvWriter.flush();
                csvWriter.close();
            }
            if (gyroWriter != null) {
                gyroWriter.flush();
                gyroWriter.close();
            }
            if (gravityWriter != null) {
                gravityWriter.flush();
                gravityWriter.close();
            }
            if (magnetoWriter != null) {
                magnetoWriter.flush();
                magnetoWriter.close();
            }
            Log.d("MobileSensorService", "Recording stopped.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {

    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        long unixSeconds = System.currentTimeMillis() / 1000;
        String currentTime = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
        String line;

        if (recordAccel && event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            if (startEventTimestamp == 0) {
                startEventTimestamp = event.timestamp;
            }
            double timeline = (event.timestamp - startEventTimestamp) / 1_000_000_000.0;
            line = currentTime + "," + String.format(Locale.US, "%.3f", timeline) + "," + event.values[0] + "," + event.values[1] + "," + event.values[2];
            try {
                if (csvWriter != null) csvWriter.append(line).append("\n");
            } catch (IOException e) { e.printStackTrace(); }
        } else if (recordGyro && event.sensor.getType() == Sensor.TYPE_GYROSCOPE) {
            if (startGyroTimestamp == 0) {
                startGyroTimestamp = event.timestamp;
            }
            double timeline = (event.timestamp - startGyroTimestamp) / 1_000_000_000.0;
            line = currentTime + "," + String.format(Locale.US, "%.3f", timeline) + "," + event.values[0] + "," + event.values[1] + "," + event.values[2];
            try {
                if (gyroWriter != null) gyroWriter.append(line).append("\n");
            } catch (IOException e) { e.printStackTrace(); }
        } else if (recordGravity && event.sensor.getType() == Sensor.TYPE_GRAVITY) {
            if (startGravityTimestamp == 0) {
                startGravityTimestamp = event.timestamp;
            }
            double timeline = (event.timestamp - startGravityTimestamp) / 1_000_000_000.0;
            line = currentTime + "," + String.format(Locale.US, "%.3f", timeline) + "," + event.values[0] + "," + event.values[1] + "," + event.values[2];
            try {
                if (gravityWriter != null) gravityWriter.append(line).append("\n");
            } catch (IOException e) { e.printStackTrace(); }
        } else if (recordMagneto && event.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
            if (startMagnetoTimestamp == 0) {
                startMagnetoTimestamp = event.timestamp;
            }
            double timeline = (event.timestamp - startMagnetoTimestamp) / 1_000_000_000.0;
            line = currentTime + "," + String.format(Locale.US, "%.3f", timeline) + "," + event.values[0] + "," + event.values[1] + "," + event.values[2];
            try {
                if (magnetoWriter != null) magnetoWriter.append(line).append("\n");
            } catch (IOException e) { e.printStackTrace(); }
        }

    }
}
