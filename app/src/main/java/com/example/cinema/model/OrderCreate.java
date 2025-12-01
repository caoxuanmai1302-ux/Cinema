package com.example.cinema.model;

import java.util.List;

public class OrderCreate {
    public int movieId;
    public String showId;     // movieId_date_time
    public String showDate;
    public String showTime;
    public String room;
    public List<String> seats; // A1,B2...
    public String promoCode;   // có thể null/empty
}
