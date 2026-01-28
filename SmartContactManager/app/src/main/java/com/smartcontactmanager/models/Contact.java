package com.smartcontactmanager.models;

public class Contact {
    public int id;
    public String name;
    public String phone;
    public String email;
    public boolean isFavorite;

    public Contact(int id, String name, String phone, String email, boolean isFavorite) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.isFavorite = isFavorite;
    }
}
