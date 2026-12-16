package com.example.bookingapplication.models;

import org.json.JSONException;
import org.json.JSONObject;

public class User {
    private String username;
    private String password;
    private String firstname;
    private String lastname;
    private String email;
    private String contact;
    private String usertype;

    public User() {}

    public User(String username, String password, String firstname, String lastname, String email, String contact, String usertype) {
        this.username = username;
        this.password = password;
        this.firstname = firstname;
        this.lastname = lastname;
        this.email = email;
        this.contact = contact;
        this.usertype = usertype;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getFirstname() { return firstname; }
    public void setFirstname(String firstname) { this.firstname = firstname; }

    public String getLastname() { return lastname; }
    public void setLastname(String lastname) { this.lastname = lastname; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public String getUsertype() { return usertype; }
    public void setUsertype(String usertype) { this.usertype = usertype; }

    public JSONObject toJsonObject() throws JSONException {
        JSONObject json = new JSONObject();
        json.put("username", username);
        json.put("password", password);
        json.put("firstname", firstname);
        json.put("lastname", lastname);
        json.put("email", email);
        json.put("contact", contact);
        json.put("usertype", usertype);
        return json;
    }

    public static User fromJsonObject(JSONObject json) throws JSONException {
        User user = new User();
        user.setUsername(json.optString("username", ""));
        user.setPassword(json.optString("password", ""));
        user.setFirstname(json.optString("firstname", ""));
        user.setLastname(json.optString("lastname", ""));
        user.setEmail(json.optString("email", ""));
        user.setContact(json.optString("contact", ""));
        user.setUsertype(json.optString("usertype", ""));
        return user;
    }
}
