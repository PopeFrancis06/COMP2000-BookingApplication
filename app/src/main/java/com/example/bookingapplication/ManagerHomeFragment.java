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

public class ManagerHomeFragment extends Fragment {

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

        Button meetingButton = view.findViewById(R.id.meetingButtonManager);
        Button seminarButton = view.findViewById(R.id.seminarButtonManager);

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
    }
}
