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
import com.example.bookingapplication.network.ApiService;
import com.example.bookingapplication.utils.UserSession;

public class ManagerDetailsFragment extends Fragment {

    private static final String STUDENT_ID = "booking_system_login";

    private DatabaseHelper dbHelper;
    private UserSession userSession;
    private ApiService apiService;

    private TextView textUsernameDisplay;
    private EditText editFirstname;
    private EditText editLastname;
    private EditText editEmail;
    private EditText editContact;
    private Button btnSaveProfile;

    public ManagerDetailsFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_manager_details, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new DatabaseHelper(requireContext());
        userSession = new UserSession(requireContext());
        apiService = new ApiService(requireContext());

        textUsernameDisplay = view.findViewById(R.id.textUsernameDisplayManager);
        editFirstname = view.findViewById(R.id.editManagerFirstname);
        editLastname = view.findViewById(R.id.editManagerLastname);
        editEmail = view.findViewById(R.id.editManagerEmail);
        editContact = view.findViewById(R.id.editManagerContact);
        btnSaveProfile = view.findViewById(R.id.btnSaveManagerProfile);

        loadUserProfileFromApi();

        btnSaveProfile.setOnClickListener(v -> saveProfileChangesToApi());
    }

    private void loadUserProfileFromApi() {
        String username = userSession.getUsername();
        textUsernameDisplay.setText("Username: " + username);

        // Read user from REST API endpoint /read_user/STUDENT_ID/{username}
        apiService.readUser(STUDENT_ID, username, new ApiService.ApiCallback<User>() {
            @Override
            public void onSuccess(User user) {
                if (user != null && isAdded()) {
                    editFirstname.setText(user.getFirstname());
                    editLastname.setText(user.getLastname());
                    editEmail.setText(user.getEmail());
                    editContact.setText(user.getContact());

                    dbHelper.insertOrUpdateUser(user);
                }
            }

            @Override
            public void onError(String errorMessage) {
                if (isAdded()) {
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

    private void saveProfileChangesToApi() {
        String username = userSession.getUsername();
        String firstname = editFirstname.getText().toString().trim();
        String lastname = editLastname.getText().toString().trim();
        String email = editEmail.getText().toString().trim();
        String contact = editContact.getText().toString().trim();

        if (TextUtils.isEmpty(firstname) || TextUtils.isEmpty(lastname) || TextUtils.isEmpty(email)) {
            Toast.makeText(requireContext(), "Please fill in all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        btnSaveProfile.setEnabled(false);

        User updatedUser = new User(username, "", firstname, lastname, email, contact, "manager");

        // Push update to REST API endpoint /update_user/STUDENT_ID/{username}
        apiService.updateUser(STUDENT_ID, username, updatedUser, new ApiService.ApiCallback<String>() {
            @Override
            public void onSuccess(String result) {
                if (isAdded()) {
                    btnSaveProfile.setEnabled(true);
                    dbHelper.insertOrUpdateUser(updatedUser);
                    Toast.makeText(requireContext(), "Manager profile updated via API!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(String errorMessage) {
                if (isAdded()) {
                    btnSaveProfile.setEnabled(true);
                    Toast.makeText(requireContext(), "API Update Failed: " + errorMessage, Toast.LENGTH_LONG).show();
                }
            }
        });
    }
}
