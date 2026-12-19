package com.example.banque_du_caire_mobile_application;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.annotation.Nullable;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {
    private static final String TAG = "HomeActivity";
    private ImageView imageViewTransactions;
    private TextView textViewUserName;
    private TextView textViewBalance;
    private CardView cardTransfer;
    private CardView cardInternet;
    private CardView cardWater;
    private CardView cardElectricity;
    private CardView cardGas;
    private DBHelper dbHelper;
    private String currentUsername;
    private double currentBalance;
    private static final int TRANSFER_REQUEST_CODE = 1;
    private static final int SERVICE_REQUEST_CODE = 2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate: Starting HomeActivity");
        
        setContentView(R.layout.activity_home);
        Log.d(TAG, "onCreate: Layout inflated");

        try {
            // Initialize database
            dbHelper = new DBHelper(this);

            // Get username and balance from intent
            currentUsername = getIntent().getStringExtra("USERNAME");
            currentBalance = getIntent().getDoubleExtra("BALANCE", 0.0);

            if (currentUsername == null || currentUsername.isEmpty()) {
                Toast.makeText(this, "Error: User session not found", Toast.LENGTH_LONG).show();
                finish();
                return;
            }

            // Initialize views
            imageViewTransactions = findViewById(R.id.imageViewTransactions);
            textViewUserName = findViewById(R.id.textViewUserName);
            textViewBalance = findViewById(R.id.textViewBalance);
            cardTransfer = findViewById(R.id.cardTransfer);
            cardInternet = findViewById(R.id.cardInternet);
            cardWater = findViewById(R.id.cardWater);
            cardElectricity = findViewById(R.id.cardElectricity);
            cardGas = findViewById(R.id.cardGas);

            if (imageViewTransactions == null) {
                Log.e(TAG, "onCreate: Transactions button not found!");
                return;
            }
            Log.d(TAG, "onCreate: Transactions button found");

            // Set username
            textViewUserName.setText(currentUsername);

            // Update balance display
            updateBalanceDisplay();

            // Set click listener for transactions button
            imageViewTransactions.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "onClick: Transactions button clicked");
                    openTransactions();
                }
            });

            // Set click listener for transfer button
            cardTransfer.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "onClick: Transfer button clicked");
                    Intent intent = new Intent(HomeActivity.this, TransferActivity.class);
                    intent.putExtra("USERNAME", currentUsername);
                    intent.putExtra("BALANCE", currentBalance);
                    startActivityForResult(intent, TRANSFER_REQUEST_CODE);
                }
            });

            // Set click listener for internet button
            cardInternet.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "onClick: Internet button clicked");
                    Intent intent = new Intent(HomeActivity.this, InternetActivity.class);
                    intent.putExtra("USERNAME", currentUsername);
                    intent.putExtra("BALANCE", currentBalance);
                    startActivityForResult(intent, SERVICE_REQUEST_CODE);
                }
            });
            
            // Set click listener for water button
            cardWater.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "onClick: Water button clicked");
                    Intent intent = new Intent(HomeActivity.this, WaterActivity.class);
                    intent.putExtra("USERNAME", currentUsername);
                    intent.putExtra("BALANCE", currentBalance);
                    startActivityForResult(intent, SERVICE_REQUEST_CODE);
                }
            });
            
            // Set click listener for electricity button
            cardElectricity.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "onClick: Electricity button clicked");
                    Intent intent = new Intent(HomeActivity.this, ElectricityActivity.class);
                    intent.putExtra("USERNAME", currentUsername);
                    intent.putExtra("BALANCE", currentBalance);
                    startActivityForResult(intent, SERVICE_REQUEST_CODE);
                }
            });
            
            // Set click listener for gas button
            cardGas.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "onClick: Gas button clicked");
                    Intent intent = new Intent(HomeActivity.this, GasActivity.class);
                    intent.putExtra("USERNAME", currentUsername);
                    intent.putExtra("BALANCE", currentBalance);
                    startActivityForResult(intent, SERVICE_REQUEST_CODE);
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "onCreate: Error initializing views", e);
        }
    }

    private void updateBalanceDisplay() {
        try {
            // Get latest balance from database
            currentBalance = dbHelper.getBalance(currentUsername);
            textViewBalance.setText(String.format(Locale.getDefault(), "%.2f EGP", currentBalance));
            Log.d(TAG, "updateBalanceDisplay: Balance updated to " + currentBalance);
        } catch (Exception e) {
            Log.e(TAG, "updateBalanceDisplay: Error updating balance display", e);
            Toast.makeText(this, "Error updating balance", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Update balance display when returning to this activity
        updateBalanceDisplay();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null) {
            if (requestCode == TRANSFER_REQUEST_CODE || requestCode == SERVICE_REQUEST_CODE) {
                // Update balance from result
                currentBalance = data.getDoubleExtra("NEW_BALANCE", currentBalance);
                updateBalanceDisplay();
                Log.d(TAG, "onActivityResult: Balance updated from activity result to " + currentBalance);
            }
        }
    }

    public double getCurrentBalance() {
        return currentBalance;
    }

    public void updateBalance(double amount) {
        try {
            // Update the balance in memory
            currentBalance += amount;
            
            // Update the balance in the database
            boolean success = dbHelper.updateUserBalance(currentUsername, currentBalance);
            if (!success) {
                Log.e(TAG, "Failed to update balance in database");
                Toast.makeText(this, "Error updating balance", Toast.LENGTH_SHORT).show();
                return;
            }
            
            // Update the display
            updateBalanceDisplay();
        } catch (Exception e) {
            Log.e(TAG, "Error updating balance", e);
            Toast.makeText(this, "Error updating balance", Toast.LENGTH_SHORT).show();
        }
    }

    private void openTransactions() {
        Intent intent = new Intent(this, TransactionActivity.class);
        intent.putExtra("username", currentUsername);
        startActivity(intent);
    }
} 