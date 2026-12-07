package ru.cinema.booking.android.model;

public class User {
    public long id;
    public String name;
    public String login;
    public String role;

    public boolean isAdmin() { return "ADMIN".equals(role); }
}
