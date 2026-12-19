package com.example.banque_du_caire_mobile_application;

import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Activity for displaying the user's transaction history and records.
 */
public class TransactionActivity extends AppCompatActivity {
    private static final String TAG = "TransactionActivity";
    private static final String DATE_FORMAT = "dd MMM yyyy";
    
    private RecyclerView recyclerViewTransactions;
    private ImageView imageViewLogo;
    private TransactionAdapter transactionAdapter;
    private DBHelper dbHelper;
    private String currentUsername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate: Starting TransactionActivity");
        
        setContentView(R.layout.activity_transactions);
        Log.d(TAG, "onCreate: Layout inflated");

        try {
            initializeDatabase();
            initializeViews();
            setupRecyclerView();
            loadTransactionsFromDatabase();
        } catch (Exception e) {
            Log.e(TAG, "onCreate: Error initializing activity", e);
            Toast.makeText(this, "Error loading transactions", Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void initializeDatabase() {
        dbHelper = new DBHelper(this);
        currentUsername = getIntent().getStringExtra("username");
        if (currentUsername == null || currentUsername.isEmpty()) {
            Log.e(TAG, "initializeDatabase: No username received!");
            Toast.makeText(this, "Error: User session not found", Toast.LENGTH_LONG).show();
            throw new IllegalStateException("No username provided");
        }
    }

    private void initializeViews() {
        recyclerViewTransactions = findViewById(R.id.recyclerViewTransactions);
        imageViewLogo = findViewById(R.id.imageViewLogo);

        if (recyclerViewTransactions == null) {
            Log.e(TAG, "initializeViews: RecyclerView not found!");
            throw new IllegalStateException("RecyclerView not found in layout");
        }
        Log.d(TAG, "initializeViews: RecyclerView found");

        if (imageViewLogo == null) {
            Log.e(TAG, "initializeViews: Logo not found!");
            throw new IllegalStateException("Logo not found in layout");
        }
        Log.d(TAG, "initializeViews: Logo found");
    }

    private void setupRecyclerView() {
        recyclerViewTransactions.setHasFixedSize(true);
        recyclerViewTransactions.setLayoutManager(new LinearLayoutManager(this));
        transactionAdapter = new TransactionAdapter(new ArrayList<>());
        recyclerViewTransactions.setAdapter(transactionAdapter);
        Log.d(TAG, "setupRecyclerView: Adapter initialized");
    }

    /**
     * Loads transactions from the database for the current user.
     * Updates the RecyclerView adapter with the loaded transactions.
     */
    private void loadTransactionsFromDatabase() {
        try {
            Log.d(TAG, "loadTransactionsFromDatabase: Loading transactions for user: " + currentUsername);
            
            Cursor cursor = dbHelper.getTransactions(currentUsername);
            List<TransactionRecord> transactionList = new ArrayList<>();

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    try {
                        int dateColumnIndex = cursor.getColumnIndex("Date");
                        int reasonColumnIndex = cursor.getColumnIndex("Reason");
                        int amountColumnIndex = cursor.getColumnIndex("Amount");

                        if (dateColumnIndex == -1 || reasonColumnIndex == -1 || amountColumnIndex == -1) {
                            Log.e(TAG, "loadTransactionsFromDatabase: Missing required columns");
                            continue;
                        }

                        String date = cursor.getString(dateColumnIndex);
                        String reason = cursor.getString(reasonColumnIndex);
                        double amount = cursor.getDouble(amountColumnIndex);
                        
                        Log.d(TAG, "loadTransactionsFromDatabase: Found transaction - Date: " + date + 
                              ", Reason: " + reason + ", Amount: " + amount);
                        
                        transactionList.add(new TransactionRecord(date, reason, amount));
                    } catch (Exception e) {
                        Log.e(TAG, "loadTransactionsFromDatabase: Error reading transaction", e);
                    }
                } while (cursor.moveToNext());
                cursor.close();
            } else {
                Log.d(TAG, "loadTransactionsFromDatabase: No transactions found for user: " + currentUsername);
            }

            sortTransactionsByDate(transactionList);
            updateTransactionList(transactionList);

        } catch (Exception e) {
            Log.e(TAG, "loadTransactionsFromDatabase: Error loading transactions", e);
            Toast.makeText(this, "Error loading transactions", Toast.LENGTH_SHORT).show();
        }
    }

    private void sortTransactionsByDate(List<TransactionRecord> transactions) {
        Collections.sort(transactions, (t1, t2) -> {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT, Locale.getDefault());
                Date date1 = sdf.parse(t1.getDate());
                Date date2 = sdf.parse(t2.getDate());
                return date2.compareTo(date1); // Descending order
            } catch (ParseException e) {
                Log.e(TAG, "sortTransactionsByDate: Error parsing date", e);
                return 0;
            }
        });
    }

    private void updateTransactionList(List<TransactionRecord> transactions) {
        Log.d(TAG, "updateTransactionList: Updating with " + transactions.size() + " transactions");
        transactionAdapter.updateTransactions(transactions);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
} 