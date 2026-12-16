package com.example.bookingapplication;

import android.os.Bundle;
import android.content.Intent;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class EmployeeLoginPage extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_employee_login_page);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.EmployeeLoginPage), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button employeeLoginButtonToHomepage = findViewById(R.id.EmployeeLoginButtonToHomepage);
        employeeLoginButtonToHomepage.setOnClickListener(v -> {
            Intent intent = new Intent(EmployeeLoginPage.this, EmployeeHomepage.class);
            startActivity(intent);
        });
    }
}