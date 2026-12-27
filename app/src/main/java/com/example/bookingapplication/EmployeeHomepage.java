package com.example.bookingapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class EmployeeHomepage extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_employee_homepage);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.employee_homepage), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        // Load initial home fragment on launch
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.employee_fragment_container, new EmployeeHomeFragment())
                    .commit();
        }

        BottomNavigationView bottomNavigationView = findViewById(R.id.employee_bottom_navigation);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            Fragment selectedFragment = null;

            if (itemId == R.id.nav_home) {
                selectedFragment = new EmployeeHomeFragment();
            } else if (itemId == R.id.nav_bookings) {
                selectedFragment = new EmployeeBookingsFragment();
            } else if (itemId == R.id.nav_details) {
                selectedFragment = new EmployeeDetailsFragment();
            } else if (itemId == R.id.nav_logout) {
                Toast.makeText(EmployeeHomepage.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(EmployeeHomepage.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
                return true;
            }

            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.employee_fragment_container, selectedFragment)
                        .commit();
                return true;
            }
            return false;
        });
    }
}
