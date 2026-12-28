package com.example.bookingapplication.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.bookingapplication.models.Booking;
import com.example.bookingapplication.models.Room;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "booking_app.db";
    private static final int DATABASE_VERSION = 2;

    // Rooms Table
    public static final String TABLE_ROOMS = "rooms";
    public static final String COLUMN_ROOM_ID = "id";
    public static final String COLUMN_ROOM_NAME = "name";
    public static final String COLUMN_ROOM_TYPE = "type"; // "MEETING" or "SEMINAR"
    public static final String COLUMN_ROOM_CAPACITY = "capacity";
    public static final String COLUMN_ROOM_LOCATION = "location";

    // Bookings Table
    public static final String TABLE_BOOKINGS = "bookings";
    public static final String COLUMN_BOOKING_ID = "id";
    public static final String COLUMN_BOOKING_ROOM_ID = "room_id";
    public static final String COLUMN_BOOKING_ROOM_NAME = "room_name";
    public static final String COLUMN_BOOKING_USERNAME = "username";
    public static final String COLUMN_BOOKING_USER_TYPE = "user_type";
    public static final String COLUMN_BOOKING_DATE = "date";
    public static final String COLUMN_BOOKING_START_TIME = "start_time";
    public static final String COLUMN_BOOKING_END_TIME = "end_time";
    public static final String COLUMN_BOOKING_STATUS = "status";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_ROOMS_TABLE = "CREATE TABLE " + TABLE_ROOMS + " ("
                + COLUMN_ROOM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_ROOM_NAME + " TEXT, "
                + COLUMN_ROOM_TYPE + " TEXT, "
                + COLUMN_ROOM_CAPACITY + " INTEGER, "
                + COLUMN_ROOM_LOCATION + " TEXT)";

        String CREATE_BOOKINGS_TABLE = "CREATE TABLE " + TABLE_BOOKINGS + " ("
                + COLUMN_BOOKING_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_BOOKING_ROOM_ID + " INTEGER, "
                + COLUMN_BOOKING_ROOM_NAME + " TEXT, "
                + COLUMN_BOOKING_USERNAME + " TEXT, "
                + COLUMN_BOOKING_USER_TYPE + " TEXT, "
                + COLUMN_BOOKING_DATE + " TEXT, "
                + COLUMN_BOOKING_START_TIME + " TEXT, "
                + COLUMN_BOOKING_END_TIME + " TEXT, "
                + COLUMN_BOOKING_STATUS + " TEXT)";

        db.execSQL(CREATE_ROOMS_TABLE);
        db.execSQL(CREATE_BOOKINGS_TABLE);

        seedInitialRooms(db);
    }

    private void seedInitialRooms(SQLiteDatabase db) {
        // Seed 5 Meeting Rooms (A to E)
        insertRoomSeed(db, "Meeting Room A", "MEETING", 6, "Floor 1");
        insertRoomSeed(db, "Meeting Room B", "MEETING", 10, "Floor 1");
        insertRoomSeed(db, "Meeting Room C", "MEETING", 12, "Floor 2");
        insertRoomSeed(db, "Meeting Room D", "MEETING", 16, "Floor 2");
        insertRoomSeed(db, "Meeting Room E", "MEETING", 20, "Floor 3");

        // Seed 2 Seminar Rooms (A and B)
        insertRoomSeed(db, "Seminar Room A", "SEMINAR", 50, "Floor 1");
        insertRoomSeed(db, "Seminar Room B", "SEMINAR", 100, "Floor 2");
    }

    private void insertRoomSeed(SQLiteDatabase db, String name, String type, int capacity, String location) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_ROOM_NAME, name);
        values.put(COLUMN_ROOM_TYPE, type);
        values.put(COLUMN_ROOM_CAPACITY, capacity);
        values.put(COLUMN_ROOM_LOCATION, location);
        db.insert(TABLE_ROOMS, null, values);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ROOMS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKINGS);
        onCreate(db);
    }

    // Get Rooms by Type ("MEETING" or "SEMINAR")
    public List<Room> getRoomsByType(String type) {
        List<Room> roomList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_ROOMS, null,
                COLUMN_ROOM_TYPE + "=?", new String[]{type},
                null, null, COLUMN_ROOM_NAME + " ASC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ROOM_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROOM_NAME));
                String roomType = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROOM_TYPE));
                int capacity = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ROOM_CAPACITY));
                String location = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROOM_LOCATION));

                roomList.add(new Room(id, name, roomType, capacity, location));
            } while (cursor.moveToNext());
            cursor.close();
        }

        return roomList;
    }

    // Insert a new Booking
    public long insertBooking(Booking booking) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_BOOKING_ROOM_ID, booking.getRoomId());
        values.put(COLUMN_BOOKING_ROOM_NAME, booking.getRoomName());
        values.put(COLUMN_BOOKING_USERNAME, booking.getUsername());
        values.put(COLUMN_BOOKING_USER_TYPE, booking.getUserType());
        values.put(COLUMN_BOOKING_DATE, booking.getDate());
        values.put(COLUMN_BOOKING_START_TIME, booking.getStartTime());
        values.put(COLUMN_BOOKING_END_TIME, booking.getEndTime());
        values.put(COLUMN_BOOKING_STATUS, booking.getStatus());

        return db.insert(TABLE_BOOKINGS, null, values);
    }

    // Get Bookings for specific user
    public List<Booking> getBookingsByUsername(String username) {
        List<Booking> bookingList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_BOOKINGS, null,
                COLUMN_BOOKING_USERNAME + "=?", new String[]{username},
                null, null, COLUMN_BOOKING_ID + " DESC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                bookingList.add(parseBookingFromCursor(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }

        return bookingList;
    }

    // Get Pending Bookings (both new requests and cancellation requests for Manager review)
    public List<Booking> getPendingBookings() {
        List<Booking> bookingList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_BOOKINGS, null,
                COLUMN_BOOKING_STATUS + " IN (?, ?)", new String[]{"PENDING", "CANCEL_REQUESTED"},
                null, null, COLUMN_BOOKING_ID + " DESC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                bookingList.add(parseBookingFromCursor(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }

        return bookingList;
    }

    // Get All Approved/Confirmed Bookings (for Manager Home)
    public List<Booking> getApprovedBookings() {
        List<Booking> bookingList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_BOOKINGS, null,
                COLUMN_BOOKING_STATUS + "=?", new String[]{"APPROVED"},
                null, null, COLUMN_BOOKING_ID + " DESC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                bookingList.add(parseBookingFromCursor(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }

        return bookingList;
    }

    // Get Approved/Confirmed Bookings for a specific user (for Employee Home)
    public List<Booking> getApprovedBookingsByUsername(String username) {
        List<Booking> bookingList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_BOOKINGS, null,
                COLUMN_BOOKING_USERNAME + "=? AND " + COLUMN_BOOKING_STATUS + "=?",
                new String[]{username, "APPROVED"},
                null, null, COLUMN_BOOKING_ID + " DESC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                bookingList.add(parseBookingFromCursor(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }

        return bookingList;
    }

    // Update status of booking (e.g. APPROVED or REJECTED)
    public boolean updateBookingStatus(int bookingId, String newStatus) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_BOOKING_STATUS, newStatus);

        int rows = db.update(TABLE_BOOKINGS, values, COLUMN_BOOKING_ID + "=?", new String[]{String.valueOf(bookingId)});
        return rows > 0;
    }

    private Booking parseBookingFromCursor(Cursor cursor) {
        int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BOOKING_ID));
        int roomId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BOOKING_ROOM_ID));
        String roomName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOKING_ROOM_NAME));
        String username = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOKING_USERNAME));
        String userType = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOKING_USER_TYPE));
        String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOKING_DATE));
        String startTime = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOKING_START_TIME));
        String endTime = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOKING_END_TIME));
        String status = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOKING_STATUS));

        return new Booking(id, roomId, roomName, username, userType, date, startTime, endTime, status);
    }
}
