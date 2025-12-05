package com.example.donor;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class StaffDashboardActivity extends AppCompatActivity {
    private static final String TAG = "StaffDashboardActivity";
    private RecyclerView rvAllDonations;
    private DonationAdapter itemsAdapter;
    private DBHelper dbHelper;
    private List<DonationItem> allDonations = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_staff_dashboard);

        rvAllDonations = findViewById(R.id.rvAllDonations);
        dbHelper = new DBHelper(this);

        setupRecyclerView();
        loadAllDonations();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAllDonations();
    }

    private void setupRecyclerView() {
        rvAllDonations.setLayoutManager(new LinearLayoutManager(this));
        itemsAdapter = new DonationAdapter(this, allDonations, null);
        rvAllDonations.setAdapter(itemsAdapter);

        itemsAdapter.setOnItemClickListener(item -> {
            int id = item.getId();
            Log.d(TAG, "Dashboard item click; passing ID: " + id);
            Toast.makeText(this, "Opening donation ID: " + id, Toast.LENGTH_SHORT).show();
            if (id > 0) {
                Intent intent = new Intent(this, StaffDonationDetailActivity.class);
                intent.putExtra("DONATION_ID", id);
                startActivity(intent);
            } else {
                Log.e(TAG, "Invalid donation ID: " + id);
                Toast.makeText(this, "Invalid donation (ID=" + id + ")", Toast.LENGTH_SHORT).show();
            }
        });

        itemsAdapter.setOnItemLongClickListener(item -> showDeleteConfirmationDialog(item));
    }

    private void showDeleteConfirmationDialog(DonationItem item) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Donation")
                .setMessage("Are you sure you want to delete this donation?\n\nItem: " + item.getDescription())
                .setPositiveButton("Delete", (dialog, which) -> deleteDonation(item))
                .setNegativeButton("Cancel", null)
                .show();
    }


    private void deleteDonation(DonationItem item) {
        boolean deleted = dbHelper.deleteDonation(item.getId());
        if (deleted) {
            allDonations.remove(item);
            itemsAdapter.updateData(allDonations);
            Toast.makeText(this, "Donation deleted successfully.", Toast.LENGTH_SHORT).show();
            Log.d(TAG, "Donation deleted: ID=" + item.getId());
        } else {
            Toast.makeText(this, "Failed to delete donation.", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "Error deleting donation: ID=" + item.getId());
        }
    }

    private void loadAllDonations() {
        List<DonationItem> fetchedItems = dbHelper.getAllDonations();
        allDonations.clear();
        if (fetchedItems != null) {
            allDonations.addAll(fetchedItems);
        }
        if (itemsAdapter != null) {
            itemsAdapter.updateData(allDonations);
        }
        Log.d(TAG, "Loaded " + allDonations.size() + " donations. IDs: " + printDonationIds(allDonations));
    }

    private String printDonationIds(List<DonationItem> items) {
        StringBuilder sb = new StringBuilder();
        for (DonationItem item : items) {
            sb.append(item.getId()).append(" ");
        }
        return sb.toString().trim();
    }
}
