package com.example.cinema.model;

public class Showtime {
    public String id;        // ví dụ: "MOV123_2025-10-30_19:00"
    public int movieId;
    public String cinema = "Cinema A";
    public String room = "Phòng 1";
    public String date = "2025-10-30";
    public String time = "19:00";
    public int rows = 10;    // A..J
    public int cols = 10;    // 10 ghế / hàng
    public int vipRows = 2;  // 2 hàng đầu là VIP
}
