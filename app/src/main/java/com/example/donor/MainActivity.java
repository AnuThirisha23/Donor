package com.example.donor;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;

public class MainActivity extends AppCompatActivity {

    // Declare Material Buttons
    private MaterialButton btnStaff;
    private MaterialButton btnDonor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize buttons from XML
        btnStaff = findViewById(R.id.btnStaff);
        btnDonor = findViewById(R.id.btnDonor);

        // Defensive: Only set listeners if views are present
        if (btnStaff != null) {
            btnStaff.setOnClickListener(v -> {
                // Open Staff Login Activity
                startActivity(new Intent(MainActivity.this, StaffLoginActivity.class));
            });
        } else {
            Toast.makeText(this, "Staff button missing in layout.", Toast.LENGTH_SHORT).show();
        }

        if (btnDonor != null) {
            btnDonor.setOnClickListener(v -> {
                // Open Donor Login Activity
                startActivity(new Intent(MainActivity.this, LoginActivity.class));
            });
        } else {
            Toast.makeText(this, "Donor button missing in layout.", Toast.LENGTH_SHORT).show();
        }
    }
}
