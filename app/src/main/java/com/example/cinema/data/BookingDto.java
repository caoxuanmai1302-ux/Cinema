package com.example.cinema.data;

import java.util.Date;

public class BookingDto {
    public long id;
    public long userId;
    public long showtimeId;
    public String seatCodesCsv;
    public double totalPrice;
    public String status;
    public String paymentRef;
    public Date createdAt;
    public String title;  // From join
    public Date startAt;  // From join
}