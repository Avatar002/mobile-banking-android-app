package com.example.banque_du_caire_mobile_application;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ElectricityActivity extends AppCompatActivity {
    private static final String TAG = "ElectricityActivity";
    
    private TextInputLayout accountNumberLayout;
    private TextInputLayout amountLayout;
    private MaterialAutoCompleteTextView providerSpinner;
    private TextInputEditText accountNumberInput;
    private TextInputEditText amountInput;
    private Button buttonPay;
    private DBHelper dbHelper;
    private String currentUsername;
    private double currentBalance;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate: Starting ElectricityActivity");
        
        try {
            setContentView(R.layout.activity_electricity);
            Log.d(TAG, "onCreate: Layout inflated successfully");
        } catch (Exception e) {
            Log.e(TAG, "onCreate: Error inflating layout", e);
            Toast.makeText(this, "Error loading electricity screen", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        try {
            // Initialize database
            dbHelper = new DBHelper(this);
            
            // Get current username and balance from intent
            currentUsername = getIntent().getStringExtra("USERNAME");
            currentBalance = getIntent().getDoubleExtra("BALANCE", 0.0);
            
            if (currentUsername == null || currentUsername.isEmpty()) {
                Log.e(TAG, "onCreate: No username received!");
                Toast.makeText(this, "Error: User session not found", Toast.LENGTH_LONG).show();
                finish();
                return;
            }

            // Initialize views
            accountNumberLayout = findViewById(R.id.accountNumberLayout);
            amountLayout = findViewById(R.id.amountLayout);
            providerSpinner = findViewById(R.id.providerSpinner);
            accountNumberInput = findViewById(R.id.accountNumberInput);
            amountInput = findViewById(R.id.amountInput);
            buttonPay = findViewById(R.id.buttonPay);

            // Setup service provider dropdown
            String[] providers = {"Cairo Electricity", "Giza Electricity", "Qalyubia Electricity"};
            ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, 
                android.R.layout.simple_dropdown_item_1line, providers) {
                @Override
                public View getView(int position, View convertView, ViewGroup parent) {
                    View view = super.getView(position, convertView, parent);
                    TextView text = (TextView) view;
                    text.setTextColor(getResources().getColor(android.R.color.holo_orange_dark));
                    text.setTextSize(20);
                    text.setPadding(16, 0, 16, 0);
                    return view;
                }

                @Override
                public View getDropDownView(int position, View convertView, ViewGroup parent) {
                    View view = super.getDropDownView(position, convertView, parent);
                    TextView text = (TextView) view;
                    text.setTextColor(getResources().getColor(android.R.color.holo_orange_dark));
                    text.setTextSize(20);
                    text.setPadding(16, 16, 16, 16);
                    return view;
                }
            };
            providerSpinner.setAdapter(adapter);
            providerSpinner.setOnItemClickListener((parent, view, position, id) -> {
                String selectedProvider = adapter.getItem(position);
                providerSpinner.setText(selectedProvider, false);
            });

            // Check if all views are found
            if (providerSpinner == null || accountNumberInput == null || amountInput == null || 
                buttonPay == null || accountNumberLayout == null || amountLayout == null) {
                String errorMsg = "Error initializing views: ";
                if (providerSpinner == null) errorMsg += "providerSpinner ";
                if (accountNumberInput == null) errorMsg += "accountNumberInput ";
                if (amountInput == null) errorMsg += "amountInput ";
                if (buttonPay == null) errorMsg += "buttonPay ";
                if (accountNumberLayout == null) errorMsg += "accountNumberLayout ";
                if (amountLayout == null) errorMsg += "amountLayout ";
                Log.e(TAG, "onCreate: " + errorMsg);
                Toast.makeText(this, "Error initializing electricity screen", Toast.LENGTH_LONG).show();
                finish();
                return;
            }

            // Set click listener for pay button
            buttonPay.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "onClick: Pay button clicked");
                    performPayment();
                }
            });

            Log.d(TAG, "onCreate: ElectricityActivity setup completed successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate", e);
            Toast.makeText(this, "Error initializing electricity screen", Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void performPayment() {
        try {
            // Get input values
            String provider = providerSpinner.getText().toString();
            String accountNumber = accountNumberInput.getText().toString().trim();
            String amountStr = amountInput.getText().toString().trim();

            // Validate provider selection
            if (TextUtils.isEmpty(provider)) {
                Toast.makeText(this, "Please select a service provider", Toast.LENGTH_SHORT).show();
                return;
            }

            // Validate service number
            if (TextUtils.isEmpty(accountNumber)) {
                accountNumberLayout.setError("Service number is required");
                return;
            }

            // Validate service number format (numbers only)
            if (!accountNumber.matches("\\d+")) {
                accountNumberLayout.setError("Service number must contain only numbers");
                return;
            }

            // Validate amount
            if (TextUtils.isEmpty(amountStr)) {
                amountLayout.setError("Amount is required");
                return;
            }

            // Validate amount format (numbers only)
            if (!amountStr.matches("\\d+(\\.\\d+)?")) {
                amountLayout.setError("Amount must contain only numbers");
                return;
            }

            // Parse and validate amount
            double amount;
            try {
                amount = Double.parseDouble(amountStr);
            } catch (NumberFormatException e) {
                amountLayout.setError("Invalid amount format");
                return;
            }

            // Validate minimum amount (10 EGP)
            if (amount < 10) {
                amountLayout.setError("Minimum amount is 10 EGP");
                return;
            }

            // Get current balance from database
            currentBalance = dbHelper.getBalance(currentUsername);
            Log.d(TAG, "performPayment: Current balance: " + currentBalance);

            // Validate against current balance
            if (amount > currentBalance) {
                amountLayout.setError("Amount exceeds current balance");
                return;
            }

            // Clear any previous errors
            accountNumberLayout.setError(null);
            amountLayout.setError(null);

            // Update balance in database
            double newBalance = currentBalance - amount;
            boolean balanceUpdated = dbHelper.updateUserBalance(currentUsername, newBalance);
            
            if (!balanceUpdated) {
                Log.e(TAG, "performPayment: Failed to update balance");
                Toast.makeText(this, "Error updating balance", Toast.LENGTH_SHORT).show();
                return;
            }

            // Add transaction
            String currentDate = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    .format(new Date());
            boolean transactionAdded = dbHelper.addTransaction(
                currentUsername,
                "Electricity Bill - " + provider + " - " + accountNumber,
                -amount,
                currentDate
            );

            if (!transactionAdded) {
                // Rollback balance update if transaction fails
                Log.e(TAG, "performPayment: Failed to add transaction, rolling back balance");
                dbHelper.updateUserBalance(currentUsername, currentBalance);
                Toast.makeText(this, "Error recording transaction", Toast.LENGTH_SHORT).show();
                return;
            }

            // Show success message
            Toast.makeText(this, "Payment successful for " + provider + "!", Toast.LENGTH_SHORT).show();
            
            // Play success sound
            SoundManager.playTransactionSound(this);

            // Return to home page with updated balance
            Intent resultIntent = new Intent();
            resultIntent.putExtra("NEW_BALANCE", newBalance);
            setResult(RESULT_OK, resultIntent);
            finish();

        } catch (Exception e) {
            Log.e(TAG, "performPayment: Error processing payment", e);
            Toast.makeText(this, "Error processing payment", Toast.LENGTH_LONG).show();
        }
    }
} 