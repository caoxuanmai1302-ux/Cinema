package com.example.cinema.model;

import java.util.ArrayList;
import java.util.List;

public class Order {
    public String id; // gen từ showtime + time
    public int movieId;
    public String movieTitle;
    public String posterUrl;
    public String showDate;
    public String showTime;
    public String room;
    public String status = "PENDING"; // PENDING/PAID
    public List<OrderItem> items = new ArrayList<>();
    public int total() {
        int sum = 0;
        for (OrderItem i : items) sum += i.price;
        return sum;
    }
}
