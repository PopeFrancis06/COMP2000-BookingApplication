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
import com.example.bookingapplication.utils.UserSession;

import java.util.ArrayList;
import java.util.List;

public class EmployeeBookingsFragment extends Fragment {

    private DatabaseHelper dbHelper;
    private UserSession userSession;
    private ListView listViewBookings;
    private TextView textEmptyBookings;
    private List<Booking> userBookings;

    public EmployeeBookingsFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_employee_bookings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new DatabaseHelper(requireContext());
        userSession = new UserSession(requireContext());

        listViewBookings = view.findViewById(R.id.listViewEmployeeBookings);
        textEmptyBookings = view.findViewById(R.id.textEmptyBookings);

        listViewBookings.setOnItemClickListener((parent, v, position, id) -> {
            if (userBookings != null && position < userBookings.size()) {
                Booking selected = userBookings.get(position);
                if ("APPROVED".equalsIgnoreCase(selected.getStatus())) {
                    showRequestCancelDialog(selected);
                }
            }
        });

        loadUserBookings();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadUserBookings();
    }

    private void loadUserBookings() {
        String username = userSession.getUsername();
        userBookings = dbHelper.getBookingsByUsername(username);

        if (userBookings == null || userBookings.isEmpty()) {
            listViewBookings.setVisibility(View.GONE);
            textEmptyBookings.setVisibility(View.VISIBLE);
        } else {
            listViewBookings.setVisibility(View.VISIBLE);
            textEmptyBookings.setVisibility(View.GONE);

            List<String> bookingStrings = new ArrayList<>();
            for (Booking b : userBookings) {
                bookingStrings.add(b.getRoomName() + "\nDate: " + b.getDate() + " (" + b.getStartTime() + " - " + b.getEndTime() + ")\nStatus: " + b.getStatus());
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, bookingStrings);
            listViewBookings.setAdapter(adapter);
        }
    }

    private void showRequestCancelDialog(Booking booking) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Booking Options")
                .setMessage("Room: " + booking.getRoomName() + "\nDate: " + booking.getDate())
                .setPositiveButton("Request Cancellation", (dialog, which) -> {
                    dbHelper.updateBookingStatus(booking.getId(), "CANCEL_REQUESTED");
                    Toast.makeText(requireContext(), "Cancellation request sent to manager", Toast.LENGTH_SHORT).show();
                    loadUserBookings();
                })
                .setNegativeButton("Close", null)
                .show();
    }
}
