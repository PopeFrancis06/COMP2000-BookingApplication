package com.example.bookingapplication.models;

public class UserPendingProfileUpdate {
    private int id;
    private String username;
    private String newFirstname;
    private String newLastname;
    private String newEmail;
    private String newContact;
    private String status;

    public UserPendingProfileUpdate() {}

    public UserPendingProfileUpdate(int id, String username, String newFirstname, String newLastname, String newEmail, String newContact, String status) {
        this.id = id;
        this.username = username;
        this.newFirstname = newFirstname;
        this.newLastname = newLastname;
        this.newEmail = newEmail;
        this.newContact = newContact;
        this.status = status;
    }

    public UserPendingProfileUpdate(String username, String newFirstname, String newLastname, String newEmail, String newContact, String status) {
        this.username = username;
        this.newFirstname = newFirstname;
        this.newLastname = newLastname;
        this.newEmail = newEmail;
        this.newContact = newContact;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getNewFirstname() { return newFirstname; }
    public void setNewFirstname(String newFirstname) { this.newFirstname = newFirstname; }

    public String getNewLastname() { return newLastname; }
    public void setNewLastname(String newLastname) { this.newLastname = newLastname; }

    public String getNewEmail() { return newEmail; }
    public void setNewEmail(String newEmail) { this.newEmail = newEmail; }

    public String getNewContact() { return newContact; }
    public void setNewContact(String newContact) { this.newContact = newContact; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
