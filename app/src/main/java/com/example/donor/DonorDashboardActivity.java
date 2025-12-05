package com.example.donor; // Make sure this matches your package name

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.util.Log; // Make sure this is imported

import androidx.appcompat.app.AppCompatActivity;

public class DonorDashboardActivity extends AppCompatActivity {

    private static final String DASHBOARD_TAG = "DonorDashboardActivity"; // Tag for logging

    private Button btnMakeDonation, btnViewBasket, btnViewDonationHistory;
    private TextView tvDashboardTitle;
    private int currentUserId = -1;
    // private String currentUserName = "";

    public static final String USER_PREFS_NAME = "user_prefs";
    public static final String KEY_USER_ID = "USER_ID";
    // public static final String KEY_USER_NAME = "USER_NAME";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donor_dashboard);
        Log.d(DASHBOARD_TAG, "onCreate: Activity starting.");

        // --- Step 1: Retrieve logged-in user's ID from Intent ---
        currentUserId = getIntent().getIntExtra("userId", -1);
        Log.d(DASHBOARD_TAG, "onCreate: userId from Intent: " + currentUserId);

        if (currentUserId == -1) {
            // If not found in Intent, try to get it from SharedPreferences
            SharedPreferences prefs = getSharedPreferences(USER_PREFS_NAME, MODE_PRIVATE);
            currentUserId = prefs.getInt(KEY_USER_ID, -1);
            Log.d(DASHBOARD_TAG, "onCreate: userId from SharedPreferences after Intent check: " + currentUserId);
        }

        if (currentUserId == -1) {
            // If still not found, then there's an issue. Redirect to Login.
            Log.e(DASHBOARD_TAG, "onCreate: CRITICAL - currentUserId is -1. Redirecting to LoginActivity.");
            Toast.makeText(this, "Error: User not identified. Please login again.", Toast.LENGTH_LONG).show();
            Intent loginIntent = new Intent(DonorDashboardActivity.this, LoginActivity.class);
            loginIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(loginIntent);
            finish(); // Close the dashboard
            return;
        } else {
            // --- Step 2: Save/Update user ID in SharedPreferences ---
            SharedPreferences prefs = getSharedPreferences(USER_PREFS_NAME, MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            editor.putInt(KEY_USER_ID, currentUserId);
            editor.apply();
            Log.d(DASHBOARD_TAG, "onCreate: Final currentUserId: " + currentUserId + " (saved to SharedPreferences)");
        }

        // Initialize views
        tvDashboardTitle = findViewById(R.id.tvDashboardTitle);
        btnMakeDonation = findViewById(R.id.btnMakeDonation);
        btnViewBasket = findViewById(R.id.btnViewBasket); // Check this ID in XML
        btnViewDonationHistory = findViewById(R.id.btnViewDonationHistory);

        // Log if views are not found
        if (tvDashboardTitle == null) {
            Log.w(DASHBOARD_TAG, "onCreate: tvDashboardTitle is NULL. Check R.id.tvDashboardTitle in XML.");
        } else {
            tvDashboardTitle.setText("Donor Dashboard");
        }

        if (btnMakeDonation == null) {
            Log.e(DASHBOARD_TAG, "onCreate: btnMakeDonation is NULL. Check R.id.btnMakeDonation in XML.");
        } else {
            btnMakeDonation.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(DASHBOARD_TAG, "onClick for btnMakeDonation: TRIGGERED. currentUserId: " + currentUserId);
                    Intent intent = new Intent(DonorDashboardActivity.this, CategoryActivity.class);
                    intent.putExtra("userId", currentUserId);
                    startActivity(intent);
                }
            });
        }

        if (btnViewBasket == null) {
            Log.e(DASHBOARD_TAG, "onCreate: CRITICAL - btnViewBasket is NULL. Check R.id.btnViewBasket in activity_donor_dashboard.xml");
        } else {
            Log.d(DASHBOARD_TAG, "onCreate: btnViewBasket was found. Setting OnClickListener.");
            btnViewBasket.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(DASHBOARD_TAG, "onClick for btnViewBasket: TRIGGERED. currentUserId: " + currentUserId); // Key log
                    Intent intent = new Intent(DonorDashboardActivity.this, DonationHistoryActivity.class);
                    intent.putExtra("userId", currentUserId);
                    intent.putExtra("FILTER_TYPE", "BASKET");
                    startActivity(intent);
                }
            });
        }

        if (btnViewDonationHistory == null) {
            Log.e(DASHBOARD_TAG, "onCreate: btnViewDonationHistory is NULL. Check R.id.btnViewDonationHistory in XML.");
        } else {
            btnViewDonationHistory.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(DASHBOARD_TAG, "onClick for btnViewDonationHistory: TRIGGERED. currentUserId: " + currentUserId);
                    Intent intent = new Intent(DonorDashboardActivity.this, DonationHistoryActivity.class);
                    intent.putExtra("userId", currentUserId);
                    intent.putExtra("FILTER_TYPE", "HISTORY");
                    startActivity(intent);
                }
            });
        }
    }
}

