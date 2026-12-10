package com.example.bookingapplication;

public class User {

    private String usernameAPI;
    private String passwordAPI;
    private String emailAPI;
    private String firstnameAPI;
    private String lastnameAPI;
    private String contactAPI;
    private String usertypeAPI;

    public User(String usernameAPI,
                String passwordAPI,
                String emailAPI,
                String firstnameAPI,
                String lastnameAPI,
                String contactAPI,
                String usertypeAPI) {
        this.usernameAPI = usernameAPI;
        this.passwordAPI = passwordAPI;
        this.emailAPI = emailAPI;
        this.firstnameAPI = firstnameAPI;
        this.lastnameAPI = lastnameAPI;
        this.contactAPI = contactAPI;
        this.usertypeAPI = usertypeAPI;

    }

    public String getUsernameAPI(){
        return usernameAPI;
    }

    public String getPasswordAPI(){
        return passwordAPI;
    }

    public String getEmailAPI(){
        return emailAPI;
    }

    public String getFirstnameAPI(){
        return firstnameAPI;
    }

    public String getLastnameAPI(){
        return lastnameAPI;
    }

    public String getContactAPI(){
        return contactAPI;
    }

    public String getUsertypeAPI(){
        return usertypeAPI;
    }
}
