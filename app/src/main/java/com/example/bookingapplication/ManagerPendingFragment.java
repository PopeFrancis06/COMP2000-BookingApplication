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

import java.util.ArrayList;
import java.util.List;

public class ManagerPendingFragment extends Fragment {

    private DatabaseHelper dbHelper;
    private ListView listViewPending;
    private TextView textNoPending;
    private List<Booking> pendingBookings;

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
        listViewPending = view.findViewById(R.id.listViewPendingBookings);
        textNoPending = view.findViewById(R.id.textNoPendingBookings);

        loadPendingBookings();

        listViewPending.setOnItemClickListener((parent, v, position, id) -> {
            if (pendingBookings != null && position < pendingBookings.size()) {
                Booking selected = pendingBookings.get(position);
                showReviewDialog(selected);
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        loadPendingBookings();
    }

    private void loadPendingBookings() {
        pendingBookings = dbHelper.getPendingBookings();

        if (pendingBookings == null || pendingBookings.isEmpty()) {
            listViewPending.setVisibility(View.GONE);
            textNoPending.setVisibility(View.VISIBLE);
        } else {
            listViewPending.setVisibility(View.VISIBLE);
            textNoPending.setVisibility(View.GONE);

            List<String> displayList = new ArrayList<>();
            for (Booking b : pendingBookings) {
                String reqType = "CANCEL_REQUESTED".equalsIgnoreCase(b.getStatus()) ? "[CANCELLATION REQUEST]" : "[NEW BOOKING REQUEST]";
                displayList.add(reqType + "\nUser: " + b.getUsername() + " (" + b.getUserType() + ")\nRoom: " + b.getRoomName() + "\nDate: " + b.getDate() + " (" + b.getStartTime() + " - " + b.getEndTime() + ")");
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, displayList);
            listViewPending.setAdapter(adapter);
        }
    }

    private void showReviewDialog(Booking booking) {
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
                    loadPendingBookings();
                })
                .setNegativeButton(negativeText, (dialog, which) -> {
                    String newStatus = isCancelReq ? "APPROVED" : "REJECTED";
                    dbHelper.updateBookingStatus(booking.getId(), newStatus);
                    Toast.makeText(requireContext(), isCancelReq ? "Cancellation Denied (Booking Remains Active)" : "Booking Denied", Toast.LENGTH_SHORT).show();
                    loadPendingBookings();
                })
                .setNeutralButton("Cancel", null)
                .show();
    }
}
