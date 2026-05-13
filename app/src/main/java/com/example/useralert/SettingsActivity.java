//package com.example.womensafetyapplication;
package com.example.useralert;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    EditText n1, n2, n3, email;
    Button saveBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        n1 = findViewById(R.id.num1);
        n2 = findViewById(R.id.num2);
        n3 = findViewById(R.id.num3);
        email = findViewById(R.id.email);
        saveBtn = findViewById(R.id.btnSave);

        SharedPreferences sp = getSharedPreferences("emergency_data", MODE_PRIVATE);

        n1.setText(sp.getString("num1", ""));
        n2.setText(sp.getString("num2", ""));
        n3.setText(sp.getString("num3", ""));
        email.setText(sp.getString("email", ""));

        saveBtn.setOnClickListener(v -> {
            sp.edit()
                    .putString("num1", n1.getText().toString())
                    .putString("num2", n2.getText().toString())
                    .putString("num3", n3.getText().toString())
                    .putString("email", email.getText().toString())
                    .apply();

            Toast.makeText(this, "Saved Successfully", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
