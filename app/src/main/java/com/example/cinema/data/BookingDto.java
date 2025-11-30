package com.example.cinema.data;

import com.google.gson.annotations.SerializedName;

/** DTO phản hồi của GET /bookings/me */
public class BookingDto {
    @SerializedName("id")
    public long id;

    @SerializedName("status")
    public String status;          // ví dụ: PENDING / PAID / CANCELED

    @SerializedName("room")
    public String room;            // tên phòng chiếu

    @SerializedName("startAt")
    public String startAt;         // ISO string hoặc "yyyy-MM-dd HH:mm"

    @SerializedName("seatCodesCsv")
    public String seatCodesCsv;    // ví dụ: "A1,A2,A3"

    @SerializedName("totalPrice")
    public double totalPrice;      // tổng tiền
}
