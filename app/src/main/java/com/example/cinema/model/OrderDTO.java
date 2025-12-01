package com.example.cinema.model;

import java.util.List;

public class OrderDTO {
    public String orderId;      // mã đơn bên server
    public int movieId;
    public String showDate;
    public String showTime;
    public String room;
    public List<String> seats;
    public int total;           // số tiền sau giảm
    public String status;       // PENDING/PAID
}
