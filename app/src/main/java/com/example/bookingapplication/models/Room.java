package com.example.bookingapplication.models;

public class Room {
    private int id;
    private String name;
    private String type; // "MEETING" or "SEMINAR"
    private int capacity;
    private String location;

    public Room() {}

    public Room(int id, String name, String type, int capacity, String location) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.capacity = capacity;
        this.location = location;
    }

    public Room(String name, String type, int capacity, String location) {
        this.name = name;
        this.type = type;
        this.capacity = capacity;
        this.location = location;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    @Override
    public String toString() {
        return name + " (" + location + " - Cap: " + capacity + ")";
    }
}
