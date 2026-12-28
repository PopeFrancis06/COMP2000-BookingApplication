package com.example.bookingapplication;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.bookingapplication.db.DatabaseHelper;
import com.example.bookingapplication.models.Booking;
import com.example.bookingapplication.utils.UserSession;

import java.util.ArrayList;
import java.util.List;

public class EmployeeHomeFragment extends Fragment {

    private DatabaseHelper dbHelper;
    private UserSession userSession;
    private ListView listViewConfirmed;
    private TextView textEmptyConfirmed;
    private List<Booking> approvedList;

    public EmployeeHomeFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_employee_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new DatabaseHelper(requireContext());
        userSession = new UserSession(requireContext());

        Button meetingButton = view.findViewById(R.id.meetingButtonEmployee);
        Button seminarButton = view.findViewById(R.id.seminarButtonEmployee);
        listViewConfirmed = view.findViewById(R.id.listViewConfirmedBookingsEmployee);
        textEmptyConfirmed = view.findViewById(R.id.textEmptyConfirmedEmployee);

        if (meetingButton != null) {
            meetingButton.setOnClickListener(v -> {
                Intent intent = new Intent(requireContext(), EmployeeMeetingBooking.class);
                startActivity(intent);
            });
        }

        if (seminarButton != null) {
            seminarButton.setOnClickListener(v -> {
                Intent intent = new Intent(requireContext(), EmployeeSeminarBooking.class);
                startActivity(intent);
            });
        }

        listViewConfirmed.setOnItemClickListener((parent, v, position, id) -> {
            if (approvedList != null && position < approvedList.size()) {
                Booking selected = approvedList.get(position);
                showEmployeeRequestCancelDialog(selected);
            }
        });

        loadMyConfirmedBookings();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadMyConfirmedBookings();
    }

    private void loadMyConfirmedBookings() {
        String username = userSession.getUsername();
        approvedList = dbHelper.getApprovedBookingsByUsername(username);

        if (approvedList == null || approvedList.isEmpty()) {
            listViewConfirmed.setVisibility(View.GONE);
            textEmptyConfirmed.setVisibility(View.VISIBLE);
        } else {
            listViewConfirmed.setVisibility(View.VISIBLE);
            textEmptyConfirmed.setVisibility(View.GONE);

            List<String> displayStrings = new ArrayList<>();
            for (Booking b : approvedList) {
                displayStrings.add("Room: " + b.getRoomName() + "\nDate: " + b.getDate() + " (" + b.getStartTime() + " - " + b.getEndTime() + ")\nStatus: CONFIRMED");
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, displayStrings);
            listViewConfirmed.setAdapter(adapter);
        }
    }

    private void showEmployeeRequestCancelDialog(Booking booking) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Confirmed Booking Options")
                .setMessage("Room: " + booking.getRoomName() + "\nDate: " + booking.getDate())
                .setPositiveButton("Request Cancellation", (dialog, which) -> {
                    dbHelper.updateBookingStatus(booking.getId(), "CANCEL_REQUESTED");
                    Toast.makeText(requireContext(), "Cancellation request sent to manager", Toast.LENGTH_SHORT).show();
                    loadMyConfirmedBookings();
                })
                .setNegativeButton("Close", null)
                .show();
    }
}
