package com.example.useralert;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.telephony.SmsManager;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

public class HomeActivity extends AppCompatActivity {

    FusedLocationProviderClient locationClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        Button sosBtn = findViewById(R.id.btnSOS);
        Button settingsBtn = findViewById(R.id.btnSettings);
        Button connectsBtn = findViewById(R.id.btnConects);

        locationClient = LocationServices.getFusedLocationProviderClient(this);

        sosBtn.setOnClickListener(v -> {
            vibrateDevice();
            sendSOS();
        });

        settingsBtn.setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class))
        );

        connectsBtn.setOnClickListener(v ->
                startActivity(new Intent(this, AppSettingsActivity.class))
        );
    }
    // vibrate code
    private void vibrateDevice() {
        SharedPreferences sp = getSharedPreferences("app_settings", MODE_PRIVATE);
        if (!sp.getBoolean("vibration_enabled", true)) return;

        Vibrator vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        if (vibrator != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(1500, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                vibrator.vibrate(1500);
            }
        }
    }

    void sendSOS() {
        SharedPreferences settingsSp = getSharedPreferences("app_settings", MODE_PRIVATE);
        boolean callEnabled = settingsSp.getBoolean("call_enabled", true);
        boolean smsEnabled = settingsSp.getBoolean("sms_enabled", true);
        boolean locationEnabled = settingsSp.getBoolean("location_enabled", true);

        if (!callEnabled && !smsEnabled) {
            Toast.makeText(this, "Actions disabled in Settings", Toast.LENGTH_SHORT).show();
            return;
        }

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED ||
                ActivityCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                        != PackageManager.PERMISSION_GRANTED ||
                ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
                        != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.SEND_SMS,
                            Manifest.permission.CALL_PHONE
                    }, 100);
            return;
        }

        if (smsEnabled && locationEnabled) {
            locationClient.getLastLocation().addOnSuccessListener(location -> {
                String message = "I am in danger! Help Me";
                if (location != null) {
                    message += "\nMy location:\nhttps://maps.google.com/?q="
                            + location.getLatitude() + ","
                            + location.getLongitude();
                } else {
                    message += "\nLocation not available.";
                }
                executeSOS(callEnabled, smsEnabled, message);
            });
        } else {
            String message = "I am in danger! help me"; // sms send msg...
            executeSOS(callEnabled, smsEnabled, message);
        }
    }

    private void executeSOS(boolean callEnabled, boolean smsEnabled, String message) {
        if (smsEnabled) {
            SharedPreferences sp = getSharedPreferences("emergency_data", MODE_PRIVATE);
            sendSMS(sp.getString("num1", ""), message);
            sendSMS(sp.getString("num2", ""), message);
            sendSMS(sp.getString("num3", ""), message);
        }

        if (callEnabled) {
            callPolice();
        }

        Toast.makeText(this, "SOS Actions Triggered", Toast.LENGTH_SHORT).show();
    }

    void sendSMS(String number, String fullMessage) {
        if (number == null || number.isEmpty()) return;

        try {
            SmsManager.getDefault().sendTextMessage(
                    number,
                    null,
                    fullMessage,
                    null,
                    null
            );
        } catch (Exception e) {
            Toast.makeText(this, "Failed to send SMS to " + number, Toast.LENGTH_SHORT).show();
        }
    }

    void callPolice() {
        Intent intent = new Intent(Intent.ACTION_CALL);
        intent.setData(Uri.parse("tel:***")); // Update with actual emergency number
        startActivity(intent);
    }
}