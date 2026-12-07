package ru.cinema.booking.android.model;

import com.google.gson.annotations.SerializedName;

public class Movie {
    public long id;
    public String title;
    public int duration;
    @SerializedName("age_rating") public String ageRating;
    public String description;

    @Override public String toString() { return title; }
}
