package com.example.cinema.data;

public class BookingDto {
    public long id;
    public String title;
    public String startAt;      // ISO
    public String seatCodesCsv; // "A1,B2,B3"
    public String status;       // PENDING/PAID/CANCELED
    public double totalPrice;
}
