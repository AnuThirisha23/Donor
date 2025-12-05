package com.example.donor;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class StaffDonationDetailActivity extends AppCompatActivity {
    private static final String TAG = "StaffDonDetail";
    private DBHelper dbHelper;
    private int donationId;
    private DonationItem donation;

    private TextView tvDetailDescription, tvDetailQuantity, tvDetailDonorInfo,
            tvDetailCurrentStatus, tvDetailContact, tvDetailLocation, tvDetailAddress;
    private ImageView ivDetailDonorImage;
    private Button btnAcceptDonation, btnRejectDonation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_staff_donation_detail);

        dbHelper = new DBHelper(this);

        // Get donation ID
        donationId = getIntent().getIntExtra("DONATION_ID", -1);

        // Initialize UI components
        tvDetailDescription = findViewById(R.id.tvDetailDescription);
        tvDetailQuantity = findViewById(R.id.tvDetailQuantity);
        tvDetailDonorInfo = findViewById(R.id.tvDetailDonorInfo);
        tvDetailCurrentStatus = findViewById(R.id.tvDetailCurrentStatus);
        tvDetailContact = findViewById(R.id.tvDetailContact);
        tvDetailAddress = findViewById(R.id.tvDetailAddress);
        tvDetailLocation = findViewById(R.id.tvDetailLocation);
        ivDetailDonorImage = findViewById(R.id.ivDetailDonorImage);
        btnAcceptDonation = findViewById(R.id.btnAcceptDonation);
        btnRejectDonation = findViewById(R.id.btnRejectDonation);

        // Validate donation ID
        if (donationId <= 0) {
            Toast.makeText(this, "Invalid donation ID: " + donationId, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Load donation details
        loadDonation();

        // Button listeners
        if (btnAcceptDonation != null)
            btnAcceptDonation.setOnClickListener(v -> handleStatusChange("Accepted"));
        if (btnRejectDonation != null)
            btnRejectDonation.setOnClickListener(v -> handleStatusChange("Rejected"));
    }

    private void loadDonation() {
        donation = null;
        for (DonationItem item : dbHelper.getAllDonations()) {
            if (item.getId() == donationId) {
                donation = item;
                break;
            }
        }

        if (donation == null) {
            Toast.makeText(this, "Donation not found for ID: " + donationId, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Populate UI
        tvDetailDescription.setText("Item: " + safeStr(donation.getDescription()));
        tvDetailQuantity.setText("Quantity: " + donation.getQuantity());
        tvDetailDonorInfo.setText("From User ID: " + donation.getUserId());
        tvDetailCurrentStatus.setText("Status: " + safeStr(donation.getStatus()));
        tvDetailContact.setText("Contact: " + safeStr(donation.getContact()));
        tvDetailAddress.setText("Address: " + safeStr(donation.getAddress()));

        // Load image safely
        try {
            String uriString = donation.getImageUri();
            if (uriString != null && !uriString.isEmpty()) {
                Uri imgUri = Uri.parse(uriString);
                ivDetailDonorImage.setImageURI(imgUri);
                ivDetailDonorImage.setVisibility(View.VISIBLE);
            } else {
                ivDetailDonorImage.setVisibility(View.GONE);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Cannot access attached image.", Toast.LENGTH_SHORT).show();
            ivDetailDonorImage.setVisibility(View.GONE);
            Log.e(TAG, "Image load error", e);
        }

        // Set up location click
        tvDetailLocation.setText("View Shared Location");
        tvDetailLocation.setVisibility(View.VISIBLE);
        tvDetailLocation.setOnClickListener(v -> {
            String url = donation.getGoogleMapsUrl();
            if (url != null && !url.isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                try {
                    startActivity(Intent.createChooser(intent, "Open donation location"));
                } catch (Exception e) {
                    Toast.makeText(this, "Cannot open location", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Map intent failed", e);
                }
            } else {
                Toast.makeText(this, "No location shared by user", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void handleStatusChange(String newStatus) {
        boolean updated = dbHelper.updateDonationStatus(donationId, newStatus);
        if (updated) {
            Toast.makeText(this, "Status updated to: " + newStatus, Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to update status", Toast.LENGTH_SHORT).show();
        }
    }

    private String safeStr(String s) {
        return s != null ? s : "";
    }
}
