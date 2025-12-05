package com.example.donor;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class StaffLoginActivity extends AppCompatActivity {

    private EditText etStaffEmail, etStaffPassword;
    private Button btnStaffLogin;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_staff_login);

        etStaffEmail = findViewById(R.id.etStaffEmail);         // Must exist in XML!
        etStaffPassword = findViewById(R.id.etStaffPassword);   // Must exist in XML!
        btnStaffLogin = findViewById(R.id.btnStaffLogin);       // Must exist in XML!
        dbHelper = new DBHelper(this);

        addTestStaffAccount();

        btnStaffLogin.setOnClickListener(v -> loginStaff());
    }

    private void addTestStaffAccount() {
        int staffId = dbHelper.getStaffId("Ragu@gmail.com", "Ragu@123");
        if (staffId == -1) {
            dbHelper.addStaff("Test Staff", "Ragu@gmail.com", "Ragu@123");
        }
    }

    private void loginStaff() {
        String email = etStaffEmail.getText().toString().trim();
        String password = etStaffPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter both email and password", Toast.LENGTH_SHORT).show();
            return;
        }

        int staffId = dbHelper.getStaffId(email, password);

        if (staffId != -1) {
            Toast.makeText(this, "Staff login successful!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(StaffLoginActivity.this, StaffDashboardActivity.class);
            intent.putExtra("staffId", staffId);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Invalid credentials. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }
}
