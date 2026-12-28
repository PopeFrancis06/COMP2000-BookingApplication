package com.example.bookingapplication;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.bookingapplication.db.DatabaseHelper;
import com.example.bookingapplication.models.Booking;
import com.example.bookingapplication.models.User;
import com.example.bookingapplication.models.UserPendingProfileUpdate;
import com.example.bookingapplication.network.ApiService;

import java.util.ArrayList;
import java.util.List;

public class ManagerPendingFragment extends Fragment {

    private static final String STUDENT_ID = "booking_system_login";

    private DatabaseHelper dbHelper;
    private ApiService apiService;
    private ListView listViewPending;
    private TextView textNoPending;

    private static class PendingItem {
        enum Type { BOOKING, PROFILE_UPDATE }
        Type type;
        Booking booking;
        UserPendingProfileUpdate profileUpdate;
        String displayText;

        PendingItem(Booking booking, String displayText) {
            this.type = Type.BOOKING;
            this.booking = booking;
            this.displayText = displayText;
        }

        PendingItem(UserPendingProfileUpdate profileUpdate, String displayText) {
            this.type = Type.PROFILE_UPDATE;
            this.profileUpdate = profileUpdate;
            this.displayText = displayText;
        }
    }

    private List<PendingItem> pendingItemList;

    public ManagerPendingFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_manager_pending, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new DatabaseHelper(requireContext());
        apiService = new ApiService(requireContext());
        listViewPending = view.findViewById(R.id.listViewPendingBookings);
        textNoPending = view.findViewById(R.id.textNoPendingBookings);

        loadPendingItems();

        listViewPending.setOnItemClickListener((parent, v, position, id) -> {
            if (pendingItemList != null && position < pendingItemList.size()) {
                PendingItem item = pendingItemList.get(position);
                if (item.type == PendingItem.Type.BOOKING) {
                    showBookingReviewDialog(item.booking);
                } else if (item.type == PendingItem.Type.PROFILE_UPDATE) {
                    showProfileUpdateReviewDialog(item.profileUpdate);
                }
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        loadPendingItems();
    }

    private void loadPendingItems() {
        pendingItemList = new ArrayList<>();
        List<String> displayStrings = new ArrayList<>();

        // Load Pending Bookings & Cancellations
        List<Booking> pendingBookings = dbHelper.getPendingBookings();
        if (pendingBookings != null) {
            for (Booking b : pendingBookings) {
                String reqType = "CANCEL_REQUESTED".equalsIgnoreCase(b.getStatus()) ? "[CANCELLATION REQUEST]" : "[NEW BOOKING REQUEST]";
                String text = reqType + "\nUser: " + b.getUsername() + " (" + b.getUserType() + ")\nRoom: " + b.getRoomName() + "\nDate: " + b.getDate() + " (" + b.getStartTime() + " - " + b.getEndTime() + ")";
                pendingItemList.add(new PendingItem(b, text));
                displayStrings.add(text);
            }
        }

        // Load Pending Profile Updates
        List<UserPendingProfileUpdate> pendingUpdates = dbHelper.getPendingProfileUpdates();
        if (pendingUpdates != null) {
            for (UserPendingProfileUpdate u : pendingUpdates) {
                String text = "[PROFILE UPDATE REQUEST]\nUser: " + u.getUsername() + "\nNew Name: " + u.getNewFirstname() + " " + u.getNewLastname() + "\nNew Email: " + u.getNewEmail() + "\nNew Contact: " + u.getNewContact();
                pendingItemList.add(new PendingItem(u, text));
                displayStrings.add(text);
            }
        }

        if (pendingItemList.isEmpty()) {
            listViewPending.setVisibility(View.GONE);
            textNoPending.setVisibility(View.VISIBLE);
        } else {
            listViewPending.setVisibility(View.VISIBLE);
            textNoPending.setVisibility(View.GONE);

            ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, displayStrings);
            listViewPending.setAdapter(adapter);
        }
    }

    private void showBookingReviewDialog(Booking booking) {
        boolean isCancelReq = "CANCEL_REQUESTED".equalsIgnoreCase(booking.getStatus());

        String title = isCancelReq ? "Review Cancellation Request" : "Review New Booking Request";
        String positiveText = isCancelReq ? "Approve Cancellation" : "Approve Booking";
        String negativeText = isCancelReq ? "Deny Cancellation" : "Deny Booking";

        new AlertDialog.Builder(requireContext())
                .setTitle(title)
                .setMessage("Requested by: " + booking.getUsername() + "\nRoom: " + booking.getRoomName() + "\nDate: " + booking.getDate())
                .setPositiveButton(positiveText, (dialog, which) -> {
                    String newStatus = isCancelReq ? "CANCELLED" : "APPROVED";
                    dbHelper.updateBookingStatus(booking.getId(), newStatus);
                    Toast.makeText(requireContext(), isCancelReq ? "Cancellation Approved" : "Booking Approved", Toast.LENGTH_SHORT).show();
                    loadPendingItems();
                })
                .setNegativeButton(negativeText, (dialog, which) -> {
                    String newStatus = isCancelReq ? "APPROVED" : "REJECTED";
                    dbHelper.updateBookingStatus(booking.getId(), newStatus);
                    Toast.makeText(requireContext(), isCancelReq ? "Cancellation Denied (Booking Remains Active)" : "Booking Denied", Toast.LENGTH_SHORT).show();
                    loadPendingItems();
                })
                .setNeutralButton("Cancel", null)
                .show();
    }

    private void showProfileUpdateReviewDialog(UserPendingProfileUpdate update) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Review Profile Update Request")
                .setMessage("User: " + update.getUsername()
                        + "\nFirst Name: " + update.getNewFirstname()
                        + "\nLast Name: " + update.getNewLastname()
                        + "\nEmail: " + update.getNewEmail()
                        + "\nContact: " + update.getNewContact())
                .setPositiveButton("Approve Update", (dialog, which) -> {
                    // Update user profile on REST API server
                    User updatedUser = new User(update.getUsername(), "", update.getNewFirstname(), update.getNewLastname(), update.getNewEmail(), update.getNewContact(), "employee");

                    apiService.updateUser(STUDENT_ID, update.getUsername(), updatedUser, new ApiService.ApiCallback<String>() {
                        @Override
                        public void onSuccess(String result) {
                            if (isAdded()) {
                                dbHelper.approveProfileUpdate(update.getId());
                                Toast.makeText(requireContext(), "Profile Update Approved & Saved to API!", Toast.LENGTH_SHORT).show();
                                loadPendingItems();
                            }
                        }

                        @Override
                        public void onError(String errorMessage) {
                            if (isAdded()) {
                                // Still approve locally if API call has issue
                                dbHelper.approveProfileUpdate(update.getId());
                                Toast.makeText(requireContext(), "Profile Approved locally (API Notice: " + errorMessage + ")", Toast.LENGTH_LONG).show();
                                loadPendingItems();
                            }
                        }
                    });
                })
                .setNegativeButton("Deny Update", (dialog, which) -> {
                    dbHelper.rejectProfileUpdate(update.getId());
                    Toast.makeText(requireContext(), "Profile Update Denied", Toast.LENGTH_SHORT).show();
                    loadPendingItems();
                })
                .setNeutralButton("Cancel", null)
                .show();
    }
}
