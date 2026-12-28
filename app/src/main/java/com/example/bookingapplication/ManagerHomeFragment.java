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

import java.util.ArrayList;
import java.util.List;

public class ManagerHomeFragment extends Fragment {

    private DatabaseHelper dbHelper;
    private ListView listViewConfirmed;
    private TextView textEmptyConfirmed;
    private List<Booking> approvedList;

    public ManagerHomeFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_manager_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new DatabaseHelper(requireContext());

        Button meetingButton = view.findViewById(R.id.meetingButtonManager);
        Button seminarButton = view.findViewById(R.id.seminarButtonManager);
        listViewConfirmed = view.findViewById(R.id.listViewConfirmedBookingsManager);
        textEmptyConfirmed = view.findViewById(R.id.textEmptyConfirmedManager);

        if (meetingButton != null) {
            meetingButton.setOnClickListener(v -> {
                Intent intent = new Intent(requireContext(), ManagerMeetingBooking.class);
                startActivity(intent);
            });
        }

        if (seminarButton != null) {
            seminarButton.setOnClickListener(v -> {
                Intent intent = new Intent(requireContext(), ManagerSeminarBooking.class);
                startActivity(intent);
            });
        }

        listViewConfirmed.setOnItemClickListener((parent, v, position, id) -> {
            if (approvedList != null && position < approvedList.size()) {
                Booking selected = approvedList.get(position);
                showManagerCancelDialog(selected);
            }
        });

        loadConfirmedBookings();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadConfirmedBookings();
    }

    private void loadConfirmedBookings() {
        approvedList = dbHelper.getApprovedBookings();

        if (approvedList == null || approvedList.isEmpty()) {
            listViewConfirmed.setVisibility(View.GONE);
            textEmptyConfirmed.setVisibility(View.VISIBLE);
        } else {
            listViewConfirmed.setVisibility(View.VISIBLE);
            textEmptyConfirmed.setVisibility(View.GONE);

            List<String> displayStrings = new ArrayList<>();
            for (Booking b : approvedList) {
                displayStrings.add("Room: " + b.getRoomName() + "\nBooked by: " + b.getUsername() + " (" + b.getUserType() + ")" + "\nDate: " + b.getDate() + " (" + b.getStartTime() + " - " + b.getEndTime() + ")\nStatus: CONFIRMED");
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, displayStrings);
            listViewConfirmed.setAdapter(adapter);
        }
    }

    private void showManagerCancelDialog(Booking booking) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Manage Confirmed Booking")
                .setMessage("Room: " + booking.getRoomName() + "\nBooked by: " + booking.getUsername() + "\nDate: " + booking.getDate())
                .setPositiveButton("Cancel Booking", (dialog, which) -> {
                    dbHelper.updateBookingStatus(booking.getId(), "CANCELLED");
                    Toast.makeText(requireContext(), "Booking cancelled by Manager", Toast.LENGTH_SHORT).show();
                    loadConfirmedBookings();
                })
                .setNegativeButton("Close", null)
                .show();
    }
}
