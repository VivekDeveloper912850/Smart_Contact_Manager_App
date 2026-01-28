package com.smartcontactmanager.models;

public class User {
    public String name;
    public String email;
    public String phone;
    public String gender;

    public User(String name, String email, String phone, String gender) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.gender = gender;
    }
}
