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

public class ManagerHomepage extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_manager_homepage);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.manager_homepage_layout), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        // Load initial home fragment on launch
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.manager_fragment_container, new ManagerHomeFragment())
                    .commit();
        }

        BottomNavigationView bottomNavigationView = findViewById(R.id.manager_bottom_navigation);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            Fragment selectedFragment = null;

            if (itemId == R.id.nav_home) {
                selectedFragment = new ManagerHomeFragment();
            } else if (itemId == R.id.nav_pending) {
                selectedFragment = new ManagerPendingFragment();
            } else if (itemId == R.id.nav_details) {
                selectedFragment = new ManagerDetailsFragment();
            } else if (itemId == R.id.nav_logout) {
                Toast.makeText(ManagerHomepage.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(ManagerHomepage.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
                return true;
            }

            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.manager_fragment_container, selectedFragment)
                        .commit();
                return true;
            }
            return false;
        });
    }
}
