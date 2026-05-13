package com.example.useralert;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class AppSettingsActivity extends AppCompatActivity {

    CheckBox checkVibration, checkCall, checkSMS, checkLocation, checkBackground;
    Button btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_app_settings);

        checkVibration = findViewById(R.id.checkVibration);
        checkCall = findViewById(R.id.checkCall);
        checkSMS = findViewById(R.id.checkSMS);
        checkLocation = findViewById(R.id.checkLocation);
        checkBackground = findViewById(R.id.checkBackground);
        btnLogout = findViewById(R.id.btnLogout);

        SharedPreferences sp = getSharedPreferences("app_settings", MODE_PRIVATE);
        
        // Load saved states
        checkVibration.setChecked(sp.getBoolean("vibration_enabled", true));
        checkCall.setChecked(sp.getBoolean("call_enabled", true));
        checkSMS.setChecked(sp.getBoolean("sms_enabled", true));
        checkLocation.setChecked(sp.getBoolean("location_enabled", true));
        checkBackground.setChecked(sp.getBoolean("background_enabled", false));

        // Save states on change
        checkVibration.setOnCheckedChangeListener((v, isChecked) -> sp.edit().putBoolean("vibration_enabled", isChecked).apply());
        checkCall.setOnCheckedChangeListener((v, isChecked) -> sp.edit().putBoolean("call_enabled", isChecked).apply());
        checkSMS.setOnCheckedChangeListener((v, isChecked) -> sp.edit().putBoolean("sms_enabled", isChecked).apply());
        checkLocation.setOnCheckedChangeListener((v, isChecked) -> sp.edit().putBoolean("location_enabled", isChecked).apply());
        
        checkBackground.setOnCheckedChangeListener((v, isChecked) -> {
            sp.edit().putBoolean("background_enabled", isChecked).apply();
            Intent serviceIntent = new Intent(this, SOSService.class);
            if (isChecked) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    startForegroundService(serviceIntent);
                } else {
                    startService(serviceIntent);
                }
            } else {
                stopService(serviceIntent);
            }
        });

        btnLogout.setOnClickListener(v -> {
            // Sign out from Firebase
            FirebaseAuth.getInstance().signOut();

            // Clear SharedPreferences login status
            SharedPreferences loginSp = getSharedPreferences("login", MODE_PRIVATE);
            loginSp.edit().putBoolean("logged", false).apply();
            
            // Stop background service if it's running
            stopService(new Intent(this, SOSService.class));

            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(AppSettingsActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}