package com.example.bookingapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.bookingapplication.models.User;
import com.example.bookingapplication.network.ApiService;

public class EmployeeLoginPage extends AppCompatActivity {

    // Replace with your assigned student_id (e.g., student_123)
    private static final String STUDENT_ID = "student_123";

    private ApiService apiService;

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

        // Initialize ApiService
        apiService = new ApiService(this);

        // Find UI controls
        EditText employeeLastname = findViewById(R.id.EmployeeLastname);
        EditText employeeEmail = findViewById(R.id.EmployeeEmail);
        EditText employeePassword = findViewById(R.id.EmployeePassword);
        Button loginButton = findViewById(R.id.EmployeeLoginButtonToHomepage);

        loginButton.setOnClickListener(v -> {
            String lastnameInput = employeeLastname.getText().toString().trim();
            String emailInput = employeeEmail.getText().toString().trim();
            String passwordInput = employeePassword.getText().toString().trim();

            // Validate that fields are not empty
            if (lastnameInput.isEmpty() || emailInput.isEmpty() || passwordInput.isEmpty()) {
                Toast.makeText(EmployeeLoginPage.this, "Please enter your lastname, email, and password", Toast.LENGTH_SHORT).show();
                return;
            }

            loginButton.setEnabled(false);

            // Call Read Specific User endpoint: /read_user/{student_id}/{user_id}
            apiService.readUser(STUDENT_ID, lastnameInput, new ApiService.ApiCallback<User>() {
                @Override
                public void onSuccess(User user) {
                    loginButton.setEnabled(true);

                    if (user == null) {
                        Toast.makeText(EmployeeLoginPage.this, "User not found", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Compare API user record with input values
                    boolean isEmailValid = emailInput.equalsIgnoreCase(user.getEmail());
                    boolean isPasswordValid = passwordInput.equals(user.getPassword());

                    if (isEmailValid && isPasswordValid) {
                        Toast.makeText(EmployeeLoginPage.this, "Login Successful!", Toast.LENGTH_SHORT).show();

                        // Navigate to EmployeeHomepage
                        Intent intent = new Intent(EmployeeLoginPage.this, EmployeeHomepage.class);
                        startActivity(intent);
                    } else {
                        Toast.makeText(EmployeeLoginPage.this, "Invalid email or password", Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onError(String errorMessage) {
                    loginButton.setEnabled(true);
                    Toast.makeText(EmployeeLoginPage.this, "Login Failed: " + errorMessage, Toast.LENGTH_LONG).show();
                }
            });
        });
    }
}
