package com.example.banque_du_caire_mobile_application;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Initial activity that sets up the database and launches the login screen.
 */
public class DatabaseInitializer extends AppCompatActivity {
    private static final String TAG = "DatabaseInitializer";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate: Starting DatabaseInitializer");

        try {
            // Initialize database with default users
            DBHelper dbHelper = new DBHelper(this);
            Log.d(TAG, "onCreate: Database initialized");

            // Start LoginActivity
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
        } catch (Exception e) {
            Log.e(TAG, "onCreate: Error initializing application", e);
        }
    }
} 