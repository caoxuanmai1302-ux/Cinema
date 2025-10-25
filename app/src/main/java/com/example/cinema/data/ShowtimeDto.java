package com.example.cinema.data;

import java.util.Date;

public class ShowtimeDto {
    public long id;
    public long movieId;
    public long auditoriumId;
    public Date startAt;
    public double price;
    public boolean locked;
    public String movieTitle;
    public String auditoriumName;
}