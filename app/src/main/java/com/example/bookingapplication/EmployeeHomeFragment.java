package com.example.bookingapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class EmployeeHomeFragment extends Fragment {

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

        Button meetingButton = view.findViewById(R.id.meetingButtonEmployee);
        Button seminarButton = view.findViewById(R.id.seminarButtonEmployee);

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
    }
}
