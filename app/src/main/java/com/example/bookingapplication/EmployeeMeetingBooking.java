package com.example.bookingapplication;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.bookingapplication.db.DatabaseHelper;
import com.example.bookingapplication.models.Booking;
import com.example.bookingapplication.models.Room;
import com.example.bookingapplication.utils.UserSession;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class EmployeeMeetingBooking extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private UserSession userSession;

    private Spinner spinnerRooms;
    private Button btnSelectDate;
    private Button btnStartTime;
    private Button btnEndTime;
    private Button btnConfirmBooking;

    private List<Room> availableRooms;
    private String selectedDate = "";
    private String selectedStartTime = "09:00";
    private String selectedEndTime = "10:00";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_employee_meeting_booking);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        dbHelper = new DatabaseHelper(this);
        userSession = new UserSession(this);

        spinnerRooms = findViewById(R.id.spinnerRooms);
        btnSelectDate = findViewById(R.id.btnSelectDate);
        btnStartTime = findViewById(R.id.btnStartTime);
        btnEndTime = findViewById(R.id.btnEndTime);
        btnConfirmBooking = findViewById(R.id.btnConfirmBooking);

        setupRoomSpinner();
        setupDateTimePickers();
        setupConfirmButton();
    }

    private void setupRoomSpinner() {
        availableRooms = dbHelper.getRoomsByType("MEETING");
        if (availableRooms.isEmpty()) {
            Toast.makeText(this, "No meeting rooms available in database", Toast.LENGTH_SHORT).show();
            return;
        }

        ArrayAdapter<Room> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, availableRooms);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRooms.setAdapter(adapter);
    }

    private void setupDateTimePickers() {
        // Set default date to today
        Calendar cal = Calendar.getInstance();
        selectedDate = String.format(Locale.getDefault(), "%04d-%02d-%02d",
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH));
        btnSelectDate.setText("Date: " + selectedDate);

        btnSelectDate.setOnClickListener(v -> {
            int year = cal.get(Calendar.YEAR);
            int month = cal.get(Calendar.MONTH);
            int day = cal.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePicker = new DatePickerDialog(this, (view, year1, month1, dayOfMonth) -> {
                selectedDate = String.format(Locale.getDefault(), "%04d-%02d-%02d", year1, month1 + 1, dayOfMonth);
                btnSelectDate.setText("Date: " + selectedDate);
            }, year, month, day);

            datePicker.show();
        });

        btnStartTime.setOnClickListener(v -> {
            TimePickerDialog timePicker = new TimePickerDialog(this, (view, hourOfDay, minute) -> {
                selectedStartTime = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute);
                btnStartTime.setText("Start: " + selectedStartTime);
            }, 9, 0, true);
            timePicker.show();
        });

        btnEndTime.setOnClickListener(v -> {
            TimePickerDialog timePicker = new TimePickerDialog(this, (view, hourOfDay, minute) -> {
                selectedEndTime = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute);
                btnEndTime.setText("End: " + selectedEndTime);
            }, 10, 0, true);
            timePicker.show();
        });
    }

    private void setupConfirmButton() {
        btnConfirmBooking.setOnClickListener(v -> {
            if (spinnerRooms.getSelectedItem() == null) {
                Toast.makeText(this, "Please select a room", Toast.LENGTH_SHORT).show();
                return;
            }

            Room selectedRoom = (Room) spinnerRooms.getSelectedItem();
            String username = userSession.getUsername();

            Booking booking = new Booking(
                    selectedRoom.getId(),
                    selectedRoom.getName(),
                    username,
                    "employee",
                    selectedDate,
                    selectedStartTime,
                    selectedEndTime,
                    "PENDING"
            );

            long result = dbHelper.insertBooking(booking);
            if (result != -1) {
                Toast.makeText(this, "Meeting room booking request submitted!", Toast.LENGTH_LONG).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to submit booking", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
