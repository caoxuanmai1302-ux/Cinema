package com.example.cinema.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class CreateBookingModels {

    // ===== Request =====
    public static class CreateBookingRequest {
        @SerializedName("showtimeId") public long showtimeId;
        @SerializedName("seatCodes")  public List<String> seatCodes;
        @SerializedName("promoCode")  public String promoCode; // optional
    }

    // ===== Responses =====
    public static class CreateBookingResponse {
        @SerializedName("id")         public long id;
        @SerializedName("totalPrice") public double totalPrice;
        @SerializedName("status")     public String status;     // PENDING
        @SerializedName("seatCodes")  public List<String> seatCodes;
    }

    public static class PayResponse {
        @SerializedName("id")         public long id;
        @SerializedName("status")     public String status;     // PAID
        @SerializedName("totalPrice") public double totalPrice;
    }

    // GET /bookings/me
    public static class MyBookingRow {
        @SerializedName("id")           public long id;
        @SerializedName("totalPrice")   public double totalPrice;
        @SerializedName("status")       public String status;
        @SerializedName("seatCodesCsv") public String seatCodesCsv;
        @SerializedName("createdAt")    public String createdAt; // ISO
        @SerializedName("startAt")      public String startAt;   // ISO
        @SerializedName("room")         public String room;
        @SerializedName("title")        public String title;
    }
}
