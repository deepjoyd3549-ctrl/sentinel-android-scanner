package com.project.sentinel;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class DashboardActivity extends AppCompatActivity {

    private Button logoutBtn, scanBtn, intelBtn;

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        mAuth = FirebaseAuth.getInstance();
        logoutBtn = findViewById(R.id.logoutBtn);
        com.google.android.material.card.MaterialCardView scanBtn = findViewById(R.id.scanBtn);
        com.google.android.material.card.MaterialCardView intelBtn = findViewById(R.id.intelBtn);


        // LOGOUT LOGIC
        logoutBtn.setOnClickListener(v -> {
            mAuth.signOut(); // Ends the Firebase session
            Intent intent = new Intent(DashboardActivity.this, MainActivity.class);
            startActivity(intent);
            finish(); // Closes the dashboard
        });

        // Scanner Logic
        scanBtn.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, ScanActivity.class);
            startActivity(intent);
        });

        //Rote to Threat Intel
        intelBtn.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, IntelActivity.class);
            startActivity(intent);
        });

    }
}
