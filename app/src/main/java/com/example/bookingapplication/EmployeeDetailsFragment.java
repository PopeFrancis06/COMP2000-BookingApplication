package com.example.bookingapplication;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.bookingapplication.db.DatabaseHelper;
import com.example.bookingapplication.models.User;
import com.example.bookingapplication.models.UserPendingProfileUpdate;
import com.example.bookingapplication.network.ApiService;
import com.example.bookingapplication.utils.UserSession;

public class EmployeeDetailsFragment extends Fragment {

    private static final String STUDENT_ID = "booking_system_login";

    private DatabaseHelper dbHelper;
    private UserSession userSession;
    private ApiService apiService;

    private TextView textUsernameDisplay;
    private EditText editFirstname;
    private EditText editLastname;
    private EditText editEmail;
    private EditText editContact;
    private Button btnRequestProfileUpdate;

    public EmployeeDetailsFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_employee_details, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new DatabaseHelper(requireContext());
        userSession = new UserSession(requireContext());
        apiService = new ApiService(requireContext());

        textUsernameDisplay = view.findViewById(R.id.textUsernameDisplay);
        editFirstname = view.findViewById(R.id.editEmployeeFirstname);
        editLastname = view.findViewById(R.id.editEmployeeLastname);
        editEmail = view.findViewById(R.id.editEmployeeEmail);
        editContact = view.findViewById(R.id.editEmployeeContact);
        btnRequestProfileUpdate = view.findViewById(R.id.btnRequestProfileUpdate);

        loadUserProfileFromApi();

        btnRequestProfileUpdate.setOnClickListener(v -> submitProfileUpdateRequest());
    }

    private void loadUserProfileFromApi() {
        String username = userSession.getUsername();
        textUsernameDisplay.setText("Username: " + username);

        // Fetch user from REST API endpoint /read_user/STUDENT_ID/{username}
        apiService.readUser(STUDENT_ID, username, new ApiService.ApiCallback<User>() {
            @Override
            public void onSuccess(User user) {
                if (user != null && isAdded()) {
                    editFirstname.setText(user.getFirstname());
                    editLastname.setText(user.getLastname());
                    editEmail.setText(user.getEmail());
                    editContact.setText(user.getContact());

                    // Also cache locally in SQLite
                    dbHelper.insertOrUpdateUser(user);
                }
            }

            @Override
            public void onError(String errorMessage) {
                if (isAdded()) {
                    // Fallback to local SQLite if offline/error
                    User user = dbHelper.getUserByUsername(username);
                    if (user != null) {
                        editFirstname.setText(user.getFirstname());
                        editLastname.setText(user.getLastname());
                        editEmail.setText(user.getEmail());
                        editContact.setText(user.getContact());
                    }
                }
            }
        });
    }

    private void submitProfileUpdateRequest() {
        String username = userSession.getUsername();
        String firstname = editFirstname.getText().toString().trim();
        String lastname = editLastname.getText().toString().trim();
        String email = editEmail.getText().toString().trim();
        String contact = editContact.getText().toString().trim();

        if (TextUtils.isEmpty(firstname) || TextUtils.isEmpty(lastname) || TextUtils.isEmpty(email)) {
            Toast.makeText(requireContext(), "Please fill in all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        UserPendingProfileUpdate update = new UserPendingProfileUpdate(
                username, firstname, lastname, email, contact, "PENDING"
        );

        long result = dbHelper.insertPendingProfileUpdate(update);
        if (result != -1) {
            Toast.makeText(requireContext(), "Profile update request sent to manager for approval!", Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(requireContext(), "Failed to submit profile update request", Toast.LENGTH_SHORT).show();
        }
    }
}
