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

import com.example.bookingapplication.db.DatabaseHelper;
import com.example.bookingapplication.models.User;
import com.example.bookingapplication.network.ApiService;
import com.example.bookingapplication.utils.UserSession;

public class EmployeeLoginPage extends AppCompatActivity {


    private static final String STUDENT_ID = "booking_system_login";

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
        EditText employeeUsername = findViewById(R.id.EmployeeUsername);
        EditText employeeEmail = findViewById(R.id.EmployeeEmail);
        EditText employeePassword = findViewById(R.id.EmployeePassword);
        Button loginButton = findViewById(R.id.EmployeeLoginButtonToHomepage);

        loginButton.setOnClickListener(v -> {
            String usernameInput = employeeUsername.getText().toString().trim();
            String emailInput = employeeEmail.getText().toString().trim();
            String passwordInput = employeePassword.getText().toString().trim();

            // Validate that fields are not empty
            if (usernameInput.isEmpty() || emailInput.isEmpty() || passwordInput.isEmpty()) {
                Toast.makeText(EmployeeLoginPage.this, "Please enter your username, email, and password", Toast.LENGTH_SHORT).show();
                return;
            }

            loginButton.setEnabled(false);

            // Call Read Specific User endpoint: /read_user/STUDENT_ID/{username}
            apiService.readUser(STUDENT_ID, usernameInput, new ApiService.ApiCallback<User>() {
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
                    boolean isUserTypeValid = user.getUsertype() != null && user.getUsertype().equalsIgnoreCase("employee");

                    if (isEmailValid && isPasswordValid && isUserTypeValid) {
                        Toast.makeText(EmployeeLoginPage.this, "Employee Login Successful!", Toast.LENGTH_SHORT).show();

                        // Save user profile & session locally
                        new DatabaseHelper(EmployeeLoginPage.this).insertOrUpdateUser(user);
                        new UserSession(EmployeeLoginPage.this).saveUserSession(usernameInput, "employee");

                        // Navigate to EmployeeHomepage
                        Intent intent = new Intent(EmployeeLoginPage.this, EmployeeHomepage.class);
                        startActivity(intent);
                    } else if (!isUserTypeValid) {
                        Toast.makeText(EmployeeLoginPage.this, "Access denied: Account is not an employee account", Toast.LENGTH_LONG).show();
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
