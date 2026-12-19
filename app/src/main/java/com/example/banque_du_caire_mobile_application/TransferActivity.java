package com.example.banque_du_caire_mobile_application;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TransferActivity extends AppCompatActivity {
    private static final String TAG = "TransferActivity";
    private TextInputLayout accountNameLayout;
    private TextInputLayout amountLayout;
    private TextInputLayout reasonLayout;
    private TextInputEditText accountNameInput;
    private TextInputEditText amountInput;
    private TextInputEditText reasonInput;
    private Button buttonTransfer;
    private ImageView imageViewLogo;
    private DBHelper dbHelper;
    private String currentUsername;
    private double currentBalance;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate: Starting TransferActivity");
        
        setContentView(R.layout.activity_transfer);
        Log.d(TAG, "onCreate: Layout inflated");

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
            accountNameLayout = findViewById(R.id.accountNameLayout);
            amountLayout = findViewById(R.id.amountLayout);
            reasonLayout = findViewById(R.id.reasonLayout);
            accountNameInput = findViewById(R.id.accountNameInput);
            amountInput = findViewById(R.id.amountInput);
            reasonInput = findViewById(R.id.reasonInput);
            buttonTransfer = findViewById(R.id.buttonLogin);
            imageViewLogo = findViewById(R.id.imageViewLogo);

            // Validate views
            if (accountNameLayout == null || amountLayout == null || 
                reasonLayout == null || accountNameInput == null || 
                amountInput == null || reasonInput == null || 
                buttonTransfer == null || imageViewLogo == null) {
                Log.e(TAG, "onCreate: One or more views not found!");
                return;
            }

            // Setup transfer button click listener
            buttonTransfer.setOnClickListener(v -> {
                if (validateInputs()) {
                    performTransfer();
                }
            });

            Log.d(TAG, "onCreate: TransferActivity initialized successfully");
        } catch (Exception e) {
            Log.e(TAG, "onCreate: Error initializing views", e);
            Toast.makeText(this, "Error initializing transfer page", Toast.LENGTH_LONG).show();
        }
    }

    private boolean validateInputs() {
        boolean isValid = true;

        // Reset error states
        accountNameLayout.setError(null);
        amountLayout.setError(null);
        reasonLayout.setError(null);

        // Validate account name
        String accountName = accountNameInput.getText().toString().trim();
        if (accountName.isEmpty()) {
            accountNameLayout.setError("Account name is required");
            isValid = false;
        } else {
            // Check if recipient exists in database
            Cursor recipientCursor = dbHelper.getUsers(accountName);
            if (recipientCursor == null || recipientCursor.getCount() == 0) {
                accountNameLayout.setError("Recipient account does not exist");
                isValid = false;
            } else {
                recipientCursor.close();
            }

            // Check if user is trying to transfer to themselves
            if (accountName.equals(currentUsername)) {
                accountNameLayout.setError("Cannot transfer money to yourself");
                isValid = false;
            }
        }

        // Validate amount
        String amountStr = amountInput.getText().toString().trim();
        if (amountStr.isEmpty()) {
            amountLayout.setError("Amount is required");
            isValid = false;
        } else {
            double amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                amountLayout.setError("Amount must be greater than 0");
                isValid = false;
            } else if (amount > currentBalance) {
                amountLayout.setError("Insufficient balance");
                isValid = false;
            }
        }

        // Validate reason
        String reason = reasonInput.getText().toString().trim();
        if (reason.isEmpty()) {
            reasonLayout.setError("Reason is required");
            isValid = false;
        }

        return isValid;
    }

    private void performTransfer() {
        try {
            // Get input values
            String account = accountNameInput.getText().toString().trim();
            String amountStr = amountInput.getText().toString().trim();
            String reason = reasonInput.getText().toString().trim();

            // Reset error states
            accountNameLayout.setError(null);
            amountLayout.setError(null);
            reasonLayout.setError(null);

            // Validate inputs
            if (TextUtils.isEmpty(account)) {
                accountNameLayout.setError("Account number is required");
                return;
            }
            if (TextUtils.isEmpty(amountStr)) {
                amountLayout.setError("Amount is required");
                return;
            }
            if (TextUtils.isEmpty(reason)) {
                reasonLayout.setError("Reason is required");
                return;
            }

            // Parse amount
            double amount;
            try {
                amount = Double.parseDouble(amountStr);
            } catch (NumberFormatException e) {
                amountLayout.setError("Invalid amount format");
                return;
            }

            if (amount <= 0) {
                amountLayout.setError("Amount must be greater than 0");
                return;
            }

            // Check if user has sufficient balance
            if (amount > currentBalance) {
                amountLayout.setError("Insufficient balance");
                return;
            }

            // Get current date
            String currentDate = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    .format(new Date());

            Log.d(TAG, "performTransfer: Processing transfer - Amount: " + amount + ", To: " + account);

            // Update sender's balance in database
            double newBalance = currentBalance - amount;
            boolean balanceUpdated = dbHelper.updateUserBalance(currentUsername, newBalance);
            
            if (!balanceUpdated) {
                Log.e(TAG, "performTransfer: Failed to update sender's balance");
                Toast.makeText(this, "Failed to update balance", Toast.LENGTH_SHORT).show();
                return;
            }

            Log.d(TAG, "performTransfer: Sender's balance updated successfully");

            // Add transaction to sender's account
            boolean transactionAdded = dbHelper.addTransaction(
                currentUsername,
                "Transfer to " + account + ": " + reason,
                -amount, // Negative amount for outgoing transfer
                currentDate
            );

            if (!transactionAdded) {
                // Rollback balance update if transaction fails
                Log.e(TAG, "performTransfer: Failed to add transaction, rolling back balance");
                dbHelper.updateUserBalance(currentUsername, currentBalance);
                Toast.makeText(this, "Failed to record transaction", Toast.LENGTH_SHORT).show();
                return;
            }

            Log.d(TAG, "performTransfer: Transaction recorded successfully");

            // Update receiver's balance if the account exists
            Cursor receiverCursor = dbHelper.getUsers(account);
            if (receiverCursor != null && receiverCursor.moveToFirst()) {
                double receiverBalance = receiverCursor.getDouble(receiverCursor.getColumnIndex("Balance"));
                double newReceiverBalance = receiverBalance + amount;
                
                boolean receiverUpdated = dbHelper.updateUserBalance(account, newReceiverBalance);
                if (receiverUpdated) {
                    // Add transaction to receiver's account
                    dbHelper.addTransaction(
                        account,
                        "Transfer from " + currentUsername + ": " + reason,
                        amount, // Positive amount for incoming transfer
                        currentDate
                    );
                }
                receiverCursor.close();
            }

            // Update current balance
            currentBalance = newBalance;

            // Show success message
            Toast.makeText(this, "Transfer successful", Toast.LENGTH_SHORT).show();
            
            // Play success sound
            SoundManager.playTransactionSound(this);

            // Return to home page with updated balance
            Intent resultIntent = new Intent();
            resultIntent.putExtra("NEW_BALANCE", currentBalance);
            setResult(RESULT_OK, resultIntent);
            finish();

        } catch (Exception e) {
            Log.e(TAG, "performTransfer: Error processing transfer", e);
            Toast.makeText(this, "Error processing transfer", Toast.LENGTH_LONG).show();
        }
    }
} 