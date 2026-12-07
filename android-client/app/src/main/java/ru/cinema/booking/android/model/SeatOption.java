package ru.cinema.booking.android.model;

public class SeatOption {
    public long id;
    public int rowNumber;
    public int seatNumber;
    public boolean available;

    @Override public String toString() {
        return "Ряд " + rowNumber + ", место " + seatNumber;
    }
}
