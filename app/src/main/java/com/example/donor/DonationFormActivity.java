package com.example.donor;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DonationFormActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1001;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 2001;

    private EditText etContactNumber, etDescription, etAddress;
    private Button btnMinus, btnPlus, btnPickImage, btnUploadPicture, btnAddToBasket, btnBack, btnShareLocation;
    private ImageView ivPreview;
    private TextView txtQuantity, tvDonationTitle, tvLocationResult;

    private Uri pendingImageUri = null;
    private String uploadedImageUriStr = null;
    private int quantity = 1;

    private DBHelper db;
    private int userId;
    private String category, subcategory;

    private LocationManager locationManager;
    private double latitude = 0.0, longitude = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donation_form);

        db = new DBHelper(this);

        userId = getIntent().getIntExtra("userId", -1);
        category = getIntent().getStringExtra("category");
        subcategory = getIntent().getStringExtra("subcategory");

        if (userId == -1) {
            Toast.makeText(this, "User ID missing. Cannot proceed.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        tvDonationTitle = findViewById(R.id.tvDonationTitle);
        etDescription = findViewById(R.id.etDescription);
        etContactNumber = findViewById(R.id.etContactNumber);
        etAddress = findViewById(R.id.etAddress);
        btnMinus = findViewById(R.id.btnMinus);
        btnPlus = findViewById(R.id.btnPlus);
        txtQuantity = findViewById(R.id.txtQuantity);
        btnPickImage = findViewById(R.id.btnPickImage);
        ivPreview = findViewById(R.id.ivPreview);
        btnUploadPicture = findViewById(R.id.btnUploadPicture);
        btnAddToBasket = findViewById(R.id.btnAddToBasket);
        btnBack = findViewById(R.id.btnBack);
        btnShareLocation = findViewById(R.id.btnShareLocation);
        tvLocationResult = findViewById(R.id.tvLocationResult);

        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);

        if (category != null && !category.isEmpty()) {
            tvDonationTitle.setText(category + " Donation");
        } else {
            tvDonationTitle.setText("General Donation Form");
        }

        txtQuantity.setText(String.valueOf(quantity));
        setupButtonListeners();
    }

    private void requestLocationPermission() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
        } else {
            getLocation();
        }
    }

    private void getLocation() {
        try {
            locationManager.requestSingleUpdate(LocationManager.GPS_PROVIDER, locationListener, null);
        } catch (SecurityException e) {
            e.printStackTrace();
            Toast.makeText(this, "Location error", Toast.LENGTH_SHORT).show();
        }
    }

    private final LocationListener locationListener = new LocationListener() {
        @Override
        public void onLocationChanged(@NonNull Location location) {
            latitude = location.getLatitude();
            longitude = location.getLongitude();
            String mapUrl = "https://www.google.com/maps/search/?api=1&query=" + latitude + "," + longitude;
            tvLocationResult.setText("Location: " + latitude + ", " + longitude + "\nShareable Map: " + mapUrl);
        }
    };

    private void setupButtonListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnMinus.setOnClickListener(v -> {
            if (quantity > 1) {
                quantity--;
                txtQuantity.setText(String.valueOf(quantity));
            }
        });

        btnPlus.setOnClickListener(v -> {
            quantity++;
            txtQuantity.setText(String.valueOf(quantity));
        });

        btnPickImage.setOnClickListener(v -> {
            Intent pickIntent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            pickIntent.addCategory(Intent.CATEGORY_OPENABLE);
            pickIntent.setType("image/*");
            startActivityForResult(pickIntent, PICK_IMAGE_REQUEST);
        });

        btnUploadPicture.setOnClickListener(v -> {
            if (pendingImageUri != null) {
                uploadedImageUriStr = pendingImageUri.toString();
                Toast.makeText(this, "Image selected for upload", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Please pick an image first", Toast.LENGTH_SHORT).show();
            }
        });

        btnShareLocation.setOnClickListener(v -> requestLocationPermission());

        btnAddToBasket.setOnClickListener(v -> {
            String contact = etContactNumber.getText().toString().trim();
            String description = etDescription.getText().toString().trim();
            String address = etAddress.getText().toString().trim();

            if (contact.isEmpty()) {
                etContactNumber.setError("Contact number required");
                Toast.makeText(this, "Please enter contact number", Toast.LENGTH_SHORT).show();
                return;
            }
            if (description.isEmpty()) {
                etDescription.setError("Description cannot be empty");
                Toast.makeText(this, "Please enter a description", Toast.LENGTH_SHORT).show();
                return;
            }
            if (uploadedImageUriStr == null) {
                Toast.makeText(this, "Please pick and upload an image first", Toast.LENGTH_SHORT).show();
                return;
            }
            if (latitude == 0.0 && longitude == 0.0) {
                Toast.makeText(this, "Please share your location first!", Toast.LENGTH_SHORT).show();
                return;
            }

            String initialStatus = "Pending Approval";
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            String currentTimestamp = sdf.format(new Date());

            long id = db.addDonation(
                    userId, category, subcategory, quantity, description, uploadedImageUriStr,
                    initialStatus, currentTimestamp, contact, address, latitude, longitude
            );

            if (id > 0) {
                Toast.makeText(this, "Donation added successfully!", Toast.LENGTH_SHORT).show();
                resetForm();
            } else {
                Toast.makeText(this, "Failed to add donation. Please try again.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            pendingImageUri = data.getData();

            // Corrected: ensure at least one proper flag is passed
            final int takeFlags = data.getFlags() &
                    (Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            if (takeFlags != 0) {
                getContentResolver().takePersistableUriPermission(pendingImageUri, takeFlags);
            }

            try {
                ivPreview.setImageURI(pendingImageUri);
                ivPreview.setVisibility(View.VISIBLE);
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Error loading image preview", Toast.LENGTH_SHORT).show();
                pendingImageUri = null;
                uploadedImageUriStr = null;
                ivPreview.setVisibility(View.GONE);
            }
        }
    }

    private void resetForm() {
        etDescription.setText("");
        etContactNumber.setText("");
        etAddress.setText("");
        if (ivPreview != null) {
            ivPreview.setImageDrawable(null);
            ivPreview.setVisibility(View.GONE);
        }
        pendingImageUri = null;
        uploadedImageUriStr = null;
        quantity = 1;
        txtQuantity.setText(String.valueOf(quantity));
        tvLocationResult.setText("");
        latitude = 0.0;
        longitude = 0.0;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getLocation();
            } else {
                Toast.makeText(this, "Location permission is needed to share location.", Toast.LENGTH_LONG).show();
            }
        }
    }
}
