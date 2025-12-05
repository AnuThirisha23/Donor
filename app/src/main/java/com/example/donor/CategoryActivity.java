package com.example.donor;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class CategoryActivity extends AppCompatActivity {
    Button btnClothes, btnFood, btnToys, btnMisc;
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category);

        userId = getIntent().getIntExtra("userId", -1);

        btnClothes = findViewById(R.id.btnClothes);
        btnFood = findViewById(R.id.btnFood);
        btnToys = findViewById(R.id.btnToys);
        btnMisc = findViewById(R.id.btnMisc);

        btnClothes.setOnClickListener(v -> openForm("Clothes", "General"));
        btnFood.setOnClickListener(v -> openForm("Food", "General"));
        btnToys.setOnClickListener(v -> openForm("Toys", "General"));
        btnMisc.setOnClickListener(v -> openForm("Misc", "General"));
    }

    private void openForm(String category, String subcategory) {
        Intent i = new Intent(this, DonationFormActivity.class);
        i.putExtra("userId", userId);
        i.putExtra("category", category);
        i.putExtra("subcategory", subcategory);
        startActivity(i);
    }
}
