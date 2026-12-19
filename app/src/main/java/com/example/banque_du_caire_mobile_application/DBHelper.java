package com.example.banque_du_caire_mobile_application;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import androidx.annotation.Nullable;

public class DBHelper extends SQLiteOpenHelper {
    private static final String TAG = "DBHelper";
    private static final String DATABASE_NAME = "CairoBank.DB";
    private static final int DATABASE_VERSION = 1;
    private static final double INITIAL_BALANCE = 10000.00;
    
    // Table names
    private static final String TABLE_USERS = "Users";
    private static final String TABLE_TRANSACTIONS = "Transactions";
    
    // Column names for Users table
    private static final String COLUMN_USERNAME = "Username";
    private static final String COLUMN_PASSWORD = "Password";
    private static final String COLUMN_BALANCE = "Balance";
    
    // Column names for Transactions table
    private static final String COLUMN_ID = "ID";
    private static final String COLUMN_TRANSACTION_USERNAME = "Username";
    private static final String COLUMN_AMOUNT = "Amount";
    private static final String COLUMN_REASON = "Reason";
    private static final String COLUMN_DATE = "Date";
    
    // Default users
    private static final String DEFAULT_USER_1 = "Mohamed";
    private static final int DEFAULT_PASSWORD_1 = 1357;
    private static final String DEFAULT_USER_2 = "Ashraf";
    private static final int DEFAULT_PASSWORD_2 = 1234;
    
    public DBHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        initializeDefaultUsers();
    }

    private void initializeDefaultUsers() {
        try {
            // Check if users exist
            if (getUsers(DEFAULT_USER_1).getCount() == 0) {
                addUsers(DEFAULT_USER_1, DEFAULT_PASSWORD_1, INITIAL_BALANCE);
                Log.d(TAG, "Added default user: " + DEFAULT_USER_1);
            }
            
            if (getUsers(DEFAULT_USER_2).getCount() == 0) {
                addUsers(DEFAULT_USER_2, DEFAULT_PASSWORD_2, INITIAL_BALANCE);
                Log.d(TAG, "Added default user: " + DEFAULT_USER_2);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error initializing default users", e);
        }
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        Log.d(TAG, "onCreate: Creating database tables");
        
        // Create Users table
        String createUsersTable = "CREATE TABLE " + TABLE_USERS + "("
                + COLUMN_USERNAME + " TEXT PRIMARY KEY, "
                + COLUMN_PASSWORD + " INTEGER, "
                + COLUMN_BALANCE + " DOUBLE DEFAULT 0.0"
                + ")";
        
        // Create Transactions table with foreign key
        String createTransactionsTable = "CREATE TABLE " + TABLE_TRANSACTIONS + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_TRANSACTION_USERNAME + " TEXT, "
                + COLUMN_AMOUNT + " DOUBLE, "
                + COLUMN_REASON + " TEXT, "
                + COLUMN_DATE + " TEXT, "
                + "FOREIGN KEY(" + COLUMN_TRANSACTION_USERNAME + ") REFERENCES " 
                + TABLE_USERS + "(" + COLUMN_USERNAME + ") ON DELETE CASCADE"
                + ")";
        
        try {
            db.execSQL(createUsersTable);
            db.execSQL(createTransactionsTable);
            Log.d(TAG, "onCreate: Database tables created successfully");
        } catch (Exception e) {
            Log.e(TAG, "onCreate: Error creating database tables", e);
            throw e;
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.d(TAG, "onUpgrade: Upgrading database from version " + oldVersion + " to " + newVersion);
        try {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRANSACTIONS);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
        } catch (Exception e) {
            Log.e(TAG, "onUpgrade: Error upgrading database", e);
            throw e;
        }
    }

    public boolean addUsers(String username, Integer password, double balance) {
        Log.d(TAG, "addUsers: Adding new user - Username: " + username + ", Balance: " + balance);
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, username);
        values.put(COLUMN_PASSWORD, password);
        values.put(COLUMN_BALANCE, balance);

        try {
            long result = db.insert(TABLE_USERS, null, values);
            boolean success = result != -1;
            Log.d(TAG, "addUsers: User addition " + (success ? "successful" : "failed"));
            return success;
        } catch (Exception e) {
            Log.e(TAG, "addUsers: Error adding user", e);
            return false;
        }
    }

    public boolean userExists(String username) {
        Log.d(TAG, "userExists: Checking if user exists - " + username);
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT " + COLUMN_USERNAME + " FROM " + TABLE_USERS + 
                    " WHERE " + COLUMN_USERNAME + " = ?", new String[]{username});
            boolean exists = cursor != null && cursor.moveToFirst();
            Log.d(TAG, "userExists: User " + username + (exists ? " exists" : " does not exist"));
            return exists;
        } catch (Exception e) {
            Log.e(TAG, "userExists: Error checking user existence", e);
            return false;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    public boolean updateUserBalance(String username, double newBalance) {
        Log.d(TAG, "updateUserBalance: Updating balance for " + username + " to " + newBalance);
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_BALANCE, newBalance);

        try {
            int result = db.update(TABLE_USERS, values, COLUMN_USERNAME + " = ?", new String[]{username});
            boolean success = result > 0;
            Log.d(TAG, "updateUserBalance: Balance update " + (success ? "successful" : "failed"));
            return success;
        } catch (Exception e) {
            Log.e(TAG, "updateUserBalance: Error updating balance", e);
            return false;
        }
    }

    public boolean addTransaction(String username, String reason, double amount, String date) {
        Log.d(TAG, "addTransaction: Adding transaction - User: " + username + ", Amount: " + amount + ", Reason: " + reason);
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TRANSACTION_USERNAME, username);
        values.put(COLUMN_REASON, reason);
        values.put(COLUMN_AMOUNT, amount);
        values.put(COLUMN_DATE, date);

        try {
            long result = db.insert(TABLE_TRANSACTIONS, null, values);
            boolean success = result != -1;
            Log.d(TAG, "addTransaction: Transaction addition " + (success ? "successful" : "failed"));
            return success;
        } catch (Exception e) {
            Log.e(TAG, "addTransaction: Error adding transaction", e);
            return false;
        }
    }

    public Cursor getUsers(String username) {
        Log.d(TAG, "getUsers: Getting user data for " + username);
        SQLiteDatabase db = getReadableDatabase();
        try {
            return db.rawQuery("SELECT * FROM " + TABLE_USERS + " WHERE " + COLUMN_USERNAME + " = ?", 
                    new String[]{username});
        } catch (Exception e) {
            Log.e(TAG, "getUsers: Error getting user data", e);
            return null;
        }
    }

    public Cursor getTransactions(String username) {
        Log.d(TAG, "getTransactions: Getting transactions for " + username);
        SQLiteDatabase db = getReadableDatabase();
        try {
            return db.rawQuery("SELECT " + COLUMN_DATE + ", " + COLUMN_REASON + ", " + 
                    COLUMN_AMOUNT + " FROM " + TABLE_TRANSACTIONS + " WHERE " + 
                    COLUMN_TRANSACTION_USERNAME + " = ? ORDER BY " + COLUMN_DATE + " DESC", 
                    new String[]{username});
        } catch (Exception e) {
            Log.e(TAG, "getTransactions: Error getting transactions", e);
            return null;
        }
    }

    public boolean checkUser(String username, String password) {
        Log.d(TAG, "checkUser: Checking credentials for username: " + username);
        
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = null;
        try {
            // First check if user exists
            if (!userExists(username)) {
                Log.d(TAG, "checkUser: User does not exist: " + username);
                return false;
            }
            
            // Get user's stored password
            cursor = db.rawQuery("SELECT " + COLUMN_PASSWORD + " FROM " + TABLE_USERS + 
                    " WHERE " + COLUMN_USERNAME + " = ?", new String[]{username});
            
            if (cursor == null || !cursor.moveToFirst()) {
                Log.d(TAG, "checkUser: User not found: " + username);
                return false;
            }
            
            @SuppressLint("Range")
            int storedPassword = cursor.getInt(cursor.getColumnIndex(COLUMN_PASSWORD));
            Log.d(TAG, "checkUser: Stored password: " + storedPassword);
            
            // Convert input password to integer
            int inputPassword;
            try {
                inputPassword = Integer.parseInt(password);
                Log.d(TAG, "checkUser: Input password: " + inputPassword);
            } catch (NumberFormatException e) {
                Log.e(TAG, "checkUser: Password is not a valid integer: " + password);
                return false;
            }
            
            // Compare passwords
            boolean match = (storedPassword == inputPassword);
            Log.d(TAG, "checkUser: Password match: " + match);
            
            return match;
        } catch (Exception e) {
            Log.e(TAG, "checkUser: Error checking user credentials", e);
            return false;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    public double getBalance(String username) {
        Log.d(TAG, "getBalance: Getting balance for " + username);
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT " + COLUMN_BALANCE + " FROM " + TABLE_USERS + 
                    " WHERE " + COLUMN_USERNAME + " = ?", new String[]{username});
            if (cursor != null && cursor.moveToFirst()) {
                @SuppressLint("Range")
                double balance = cursor.getDouble(cursor.getColumnIndex(COLUMN_BALANCE));
                Log.d(TAG, "getBalance: Current balance: " + balance);
                return balance;
            }
            Log.d(TAG, "getBalance: No balance found for user");
            return 0.0;
        } catch (Exception e) {
            Log.e(TAG, "getBalance: Error getting balance", e);
            return 0.0;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    public boolean updateBalance(String username, double newBalance) {
        return updateUserBalance(username, newBalance);
    }
}
