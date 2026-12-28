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

public class ManagerLoginPage extends AppCompatActivity {

    //Defines the database by stated API endpoint documentation giving the name STUDENT_ID
    private static final String STUDENT_ID = "booking_system_login";

    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_manager_login_page);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.ManagerLoginPage), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize ApiService
        apiService = new ApiService(this);

        // Find UI controls
        EditText managerUsername = findViewById(R.id.ManagerUsername);
        EditText managerEmail = findViewById(R.id.ManagerEmail);
        EditText managerPassword = findViewById(R.id.ManagerPassword);
        Button loginButton = findViewById(R.id.ManagerLoginButtonToHomepage);

        loginButton.setOnClickListener(v -> {
            String usernameInput = managerUsername.getText().toString().trim();
            String emailInput = managerEmail.getText().toString().trim();
            String passwordInput = managerPassword.getText().toString().trim();

            // Validate that fields are not empty
            if (usernameInput.isEmpty() || emailInput.isEmpty() || passwordInput.isEmpty()) {
                Toast.makeText(ManagerLoginPage.this, "Please enter your username, email, and password", Toast.LENGTH_SHORT).show();
                return;
            }

            loginButton.setEnabled(false);

            // Call Read Specific User endpoint: /read_user/STUDENT_ID/{username}
            apiService.readUser(STUDENT_ID, usernameInput, new ApiService.ApiCallback<User>() {
                @Override
                public void onSuccess(User user) {
                    loginButton.setEnabled(true);

                    if (user == null) {
                        Toast.makeText(ManagerLoginPage.this, "User not found", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Compare API user record with input values
                    boolean isEmailValid = emailInput.equalsIgnoreCase(user.getEmail());
                    boolean isPasswordValid = passwordInput.equals(user.getPassword());
                    boolean isUserTypeValid = user.getUsertype() != null && user.getUsertype().equalsIgnoreCase("manager");

                    if (isEmailValid && isPasswordValid && isUserTypeValid) {
                        Toast.makeText(ManagerLoginPage.this, "Manager Login Successful!", Toast.LENGTH_SHORT).show();

                        // Save user profile & session locally
                        new DatabaseHelper(ManagerLoginPage.this).insertOrUpdateUser(user);
                        new UserSession(ManagerLoginPage.this).saveUserSession(usernameInput, "manager");

                        // Navigate to ManagerHomepage
                        Intent intent = new Intent(ManagerLoginPage.this, ManagerHomepage.class);
                        startActivity(intent);
                    } else if (!isUserTypeValid) {
                        Toast.makeText(ManagerLoginPage.this, "Access denied: Account is not a manager account", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(ManagerLoginPage.this, "Invalid email or password", Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onError(String errorMessage) {
                    loginButton.setEnabled(true);
                    Toast.makeText(ManagerLoginPage.this, "Login Failed: " + errorMessage, Toast.LENGTH_LONG).show();
                }
            });
        });
    }
}
