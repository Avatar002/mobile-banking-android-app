package com.example.banque_du_caire_mobile_application;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import java.util.concurrent.Executor;
import java.util.Date;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class LoginActivity extends AppCompatActivity {
    private static final String TAG = "LoginActivity";
    private static final String PREFS_NAME = "LoginPrefs";
    private static final String KEY_LAST_USERNAME = "last_username";
    private static final String KEY_IS_FIRST_LOGIN = "is_first_login";
    private static final String KEY_LAST_PASSWORD = "last_password";
    
    private EditText editTextUsername;
    private EditText editTextPassword;
    private Button buttonLogin;
    private ImageView imageViewLogo;
    private ImageView imageViewFingerprint;
    private Executor executor;
    private BiometricPrompt biometricPrompt;
    private BiometricPrompt.PromptInfo promptInfo;
    private SharedPreferences sharedPreferences;
    private BiometricManager biometricManager;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate: Starting LoginActivity");
        
            setContentView(R.layout.activity_login);
        Log.d(TAG, "onCreate: Layout inflated");

        try {
            // Initialize database
            dbHelper = new DBHelper(this);

            // Initialize views
            editTextUsername = findViewById(R.id.editTextUsername);
            editTextPassword = findViewById(R.id.editTextPassword);
            buttonLogin = findViewById(R.id.buttonLogin);
            imageViewLogo = findViewById(R.id.imageViewLogo);
            imageViewFingerprint = findViewById(R.id.imageViewFingerprint);

            // Validate views
            if (editTextUsername == null || editTextPassword == null || 
                buttonLogin == null || imageViewLogo == null || 
                imageViewFingerprint == null) {
                Log.e(TAG, "onCreate: One or more views not found!");
                return;
            }

            // Initialize SharedPreferences
            sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            
            // Check if user has logged in before
            boolean isFirstLogin = sharedPreferences.getBoolean(KEY_IS_FIRST_LOGIN, true);
            
            if (!isFirstLogin) {
                // Pre-fill username for returning users
                    String lastUsername = sharedPreferences.getString(KEY_LAST_USERNAME, "");
                    if (!lastUsername.isEmpty()) {
                        editTextUsername.setText(lastUsername);
                    }
                Log.d(TAG, "Subsequent login - username pre-filled");
            }

            // Initialize BiometricManager
            biometricManager = BiometricManager.from(this);
            
            // Setup login button click listener
            buttonLogin.setOnClickListener(v -> performLogin());

            // Setup fingerprint button click listener
            imageViewFingerprint.setOnClickListener(v -> authenticateWithBiometrics());

            // Setup biometric authentication
            executor = ContextCompat.getMainExecutor(this);
            biometricPrompt = new BiometricPrompt(this, executor, 
                new BiometricPrompt.AuthenticationCallback() {
                    @Override
                    public void onAuthenticationError(int errorCode, CharSequence errString) {
                        super.onAuthenticationError(errorCode, errString);
                        Log.e(TAG, "Authentication error: " + errString);
                        // Only show error if it's not a user cancellation
                        if (errorCode != BiometricPrompt.ERROR_USER_CANCELED && 
                            errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON) {
                            runOnUiThread(() -> {
                                Toast.makeText(LoginActivity.this, "Authentication Error: " + errString, 
                                    Toast.LENGTH_SHORT).show();
                            });
                        }
                    }

                    @Override
                    public void onAuthenticationSucceeded(
                            BiometricPrompt.AuthenticationResult result) {
                        super.onAuthenticationSucceeded(result);
                        Log.d(TAG, "Authentication succeeded");
                        runOnUiThread(() -> {
                            // Get stored credentials
                            String username = sharedPreferences.getString(KEY_LAST_USERNAME, "");
                            String password = sharedPreferences.getString(KEY_LAST_PASSWORD, "");
                            
                            if (username.isEmpty() || password.isEmpty()) {
                                Toast.makeText(LoginActivity.this, "No saved credentials found. Please login with username and password first.", 
                                    Toast.LENGTH_LONG).show();
                                return;
                            }
                            
                            // Auto-fill credentials
                            editTextUsername.setText(username);
                            editTextPassword.setText(password);
                            
                            // Perform login with stored credentials
                            performLogin();
                        });
                    }

                    @Override
                    public void onAuthenticationFailed() {
                        super.onAuthenticationFailed();
                        Log.e(TAG, "Authentication failed");
                        runOnUiThread(() -> {
                            Toast.makeText(LoginActivity.this, "Authentication Failed", 
                                Toast.LENGTH_SHORT).show();
                        });
                    }
                });

            promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("Biometric Authentication")
                .setSubtitle("Log in using your biometric credential")
                .setNegativeButtonText("Cancel")
                .build();

            Log.d(TAG, "onCreate: LoginActivity initialized successfully");
        } catch (Exception e) {
            Log.e(TAG, "onCreate: Error initializing views", e);
            Toast.makeText(this, "Error initializing login page", Toast.LENGTH_LONG).show();
        }
    }

    private void authenticateWithBiometrics() {
        // Check if biometric authentication is available
        int canAuthenticate = biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG);
        
        if (canAuthenticate == BiometricManager.BIOMETRIC_SUCCESS) {
            Log.d(TAG, "Biometric authentication is available");
            
            // Check if we have stored credentials
            String lastUsername = sharedPreferences.getString(KEY_LAST_USERNAME, "");
            if (lastUsername.isEmpty()) {
                Toast.makeText(this, "Please login with username and password first", Toast.LENGTH_LONG).show();
                return;
            }
            
            // Show biometric prompt
            biometricPrompt.authenticate(promptInfo);
        } else {
            Log.e(TAG, "Biometric authentication is not available: " + canAuthenticate);
            Toast.makeText(this, "Biometric authentication is not available on this device", Toast.LENGTH_LONG).show();
        }
    }

    private void performLogin() {
        try {
            // Get input values
                    String username = editTextUsername.getText().toString().trim();
                    String password = editTextPassword.getText().toString().trim();

            // Validate inputs
            if (TextUtils.isEmpty(username)) {
                editTextUsername.setError("Username is required");
                return;
            }
            if (TextUtils.isEmpty(password)) {
                editTextPassword.setError("Password is required");
                return;
            }

            Log.d(TAG, "performLogin: Checking credentials for username: " + username);

            // Check if user exists
            if (!dbHelper.userExists(username)) {
                Log.d(TAG, "performLogin: User does not exist: " + username);
                Toast.makeText(this, "Invalid username or password", Toast.LENGTH_SHORT).show();
                return;
            }

            // Check credentials
            if (dbHelper.checkUser(username, password)) {
                Log.d(TAG, "performLogin: Credentials valid, adding login bonus");
                
                // Get current balance
                double currentBalance = dbHelper.getBalance(username);
                double newBalance = currentBalance + 1000.0;
                
                // Update balance in database
                boolean balanceUpdated = dbHelper.updateUserBalance(username, newBalance);
                
                if (!balanceUpdated) {
                    Log.e(TAG, "performLogin: Failed to update balance");
                    Toast.makeText(this, "Error updating balance", Toast.LENGTH_SHORT).show();
                        return;
                    }

                Log.d(TAG, "performLogin: Balance updated successfully");

                // Add login bonus transaction
                String currentDate = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                        .format(new Date());
                boolean transactionAdded = dbHelper.addTransaction(
                    username,
                    "Login Bonus",
                    1000.0,
                    currentDate
                );

                if (!transactionAdded) {
                    // Rollback balance update if transaction fails
                    Log.e(TAG, "performLogin: Failed to add transaction, rolling back balance");
                    dbHelper.updateUserBalance(username, currentBalance);
                    Toast.makeText(this, "Error recording login bonus", Toast.LENGTH_SHORT).show();
                        return;
                    }

                Log.d(TAG, "performLogin: Login bonus transaction recorded");

                    // Store successful login
                    sharedPreferences.edit()
                        .putString(KEY_LAST_USERNAME, username)
                    .putString(KEY_LAST_PASSWORD, password)
                        .putBoolean(KEY_IS_FIRST_LOGIN, false)
                        .apply();

                // Show success message
                Toast.makeText(this, "Login successful! +1000 EGP bonus added", Toast.LENGTH_LONG).show();

                // Start HomeActivity with username and new balance
                Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                intent.putExtra("USERNAME", username);
                intent.putExtra("BALANCE", newBalance);
                startActivity(intent);
                finish();
            } else {
                Log.d(TAG, "performLogin: Invalid password for user: " + username);
                Toast.makeText(this, "Invalid username or password", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e(TAG, "performLogin: Error during login", e);
            Toast.makeText(this, "Error during login", Toast.LENGTH_LONG).show();
        }
    }

    private void startHomeActivity() {
        try {
            Log.d(TAG, "Starting HomeActivity");
            String username = editTextUsername.getText().toString().trim();
            
            // Get user's balance from database
            Cursor cursor = dbHelper.getUsers(username);
            double balance = 0.0;
            if (cursor != null && cursor.moveToFirst()) {
                balance = cursor.getDouble(cursor.getColumnIndex("Balance"));
            }
            if (cursor != null) {
                cursor.close();
            }

            Intent intent = new Intent(this, HomeActivity.class);
            intent.putExtra("USERNAME", username);
            intent.putExtra("BALANCE", balance);
            startActivity(intent);
            finish();
        } catch (Exception e) {
            Log.e(TAG, "Error starting HomeActivity", e);
            Toast.makeText(this, "Error starting home screen", Toast.LENGTH_SHORT).show();
        }
    }
} 