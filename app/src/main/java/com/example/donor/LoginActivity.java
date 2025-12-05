package com.example.donor;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {
    EditText etEmail, etPass;
    Button btnLogin, btnGoSignup, btnForgot;
    DBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        db = new DBHelper(this);

        etEmail = findViewById(R.id.etEmail);
        etPass = findViewById(R.id.etPass);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoSignup = findViewById(R.id.btnGoSignup);
        btnForgot = findViewById(R.id.btnForgot); // Add this button in your XML

        btnGoSignup.setOnClickListener(v -> startActivity(new Intent(this, SignupActivity.class)));

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String pass = etPass.getText().toString().trim();
            int userId = db.getUserId(email, pass);

            if (userId > 0) {
                Toast.makeText(this, "Login Successful!", Toast.LENGTH_SHORT).show();
                Intent i = new Intent(LoginActivity.this, DonorDashboardActivity.class);
                i.putExtra("userId", userId);
                startActivity(i);
                finish();
            } else {
                Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show();
            }
        });

        btnForgot.setOnClickListener(v -> showForgotPasswordDialog());
    }

    private void showForgotPasswordDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Forgot Password");
        final EditText emailInput = new EditText(this);
        emailInput.setHint("Enter your registered email");
        builder.setView(emailInput);

        builder.setPositiveButton("Reset", (dialog, which) -> {
            String email = emailInput.getText().toString().trim();
            boolean reset = db.updateUserPassword(email, "newpassword123"); // Simple, or generate random password and send email
            if (reset) {
                Toast.makeText(this, "Password reset. New password is 'newpassword123'", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "Email not found", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
}
