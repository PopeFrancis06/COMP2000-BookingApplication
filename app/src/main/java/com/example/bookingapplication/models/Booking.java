package com.example.bookingapplication.models;

public class Booking {
    private int id;
    private int roomId;
    private String roomName;
    private String username;
    private String userType;
    private String date;
    private String startTime;
    private String endTime;
    private String status; // "PENDING", "APPROVED", "REJECTED"

    public Booking() {}

    public Booking(int id, int roomId, String roomName, String username, String userType, String date, String startTime, String endTime, String status) {
        this.id = id;
        this.roomId = roomId;
        this.roomName = roomName;
        this.username = username;
        this.userType = userType;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
    }

    public Booking(int roomId, String roomName, String username, String userType, String date, String startTime, String endTime, String status) {
        this.roomId = roomId;
        this.roomName = roomName;
        this.username = username;
        this.userType = userType;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }

    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getUserType() { return userType; }
    public void setUserType(String userType) { this.userType = userType; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }

    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
