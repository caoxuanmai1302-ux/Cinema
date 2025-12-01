package com.example.cinema.model;

import com.google.gson.annotations.SerializedName;

public final class AdminModels {

    // ==== REQUEST: POST /admin/showtimes ====
    // Đặt static để có thể gọi: new AdminModels.ShowtimeAdminCreate(...)
    public static class ShowtimeAdminCreate {
        @SerializedName("movieId")      public int movieId;
        @SerializedName("auditoriumId") public int auditoriumId;
        // Format chuỗi theo backend, ví dụ: "yyyy-MM-dd HH:mm"
        @SerializedName("startAt")      public String startAt;
        @SerializedName("price")        public long price;

        public ShowtimeAdminCreate() {}
        public ShowtimeAdminCreate(int movieId, int auditoriumId, String startAt, long price) {
            this.movieId = movieId;
            this.auditoriumId = auditoriumId;
            this.startAt = startAt;
            this.price = price;
        }
    }

    // ==== RESPONSE DTO ====
    public static class ShowtimeAdminDTO {
        @SerializedName("id")           public long id;
        @SerializedName("movieId")      public int movieId;
        @SerializedName("auditoriumId") public int auditoriumId;
        @SerializedName("title")        public String title;
        // Nếu backend trả ISO date string, để String cho chắc; muốn Date thì đổi kiểu + set Gson date adapter
        @SerializedName("startAt")      public String startAt;
        @SerializedName("room")         public String room;
        @SerializedName("price")        public long price;
        @SerializedName("locked")       public boolean locked;

        public ShowtimeAdminDTO() {}
    }
}
