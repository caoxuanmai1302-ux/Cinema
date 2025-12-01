package com.example.cinema.model;

import com.google.gson.annotations.SerializedName;

/** DTO suất chiếu dùng chung cho UI/Admin */
public class ShowtimeDTO {
    @SerializedName("id")           public long id;
    @SerializedName("movieId")      public int movieId;      // có thể 0 nếu không cần
    @SerializedName("auditoriumId") public long auditoriumId;// có thể 0 nếu không cần
    @SerializedName("startAt")      public String startAt;   // ISO: 2025-11-01T19:30:00[Z]
    @SerializedName("room")         public String room;      // "Phòng 1" (nếu server trả)
    @SerializedName("price")        public double price;     // giá vé
    @SerializedName("locked")       public boolean locked;   // ẩn với KH nếu true
}
