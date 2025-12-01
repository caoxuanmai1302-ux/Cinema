package com.example.cinema.api;

import com.example.cinema.data.TicketDetailDto;
import com.example.cinema.data.BookingDto;
import com.example.cinema.model.AuthModels.AuthResponse;
import com.example.cinema.model.AuthModels.LoginRequest;
import com.example.cinema.model.AuthModels.RegisterRequest;
import com.example.cinema.model.CreateBookingModels.CreateBookingRequest;
import com.example.cinema.model.CreateBookingModels.CreateBookingResponse;
import com.example.cinema.model.CreateBookingModels.PayResponse;
import com.example.cinema.model.SeatDTO;
import com.example.cinema.model.ShowtimeDTO;
import com.example.cinema.model.AdminModels;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    // ===== AUTH =====
    @POST("auth/register")
    Call<AuthResponse> register(@Body RegisterRequest body);

    @POST("auth/login")
    Call<AuthResponse> login(@Body LoginRequest body);

    // ===== MOVIES / SHOWTIMES =====
    @GET("movies/{id}/showtimes")
    Call<List<ShowtimeDTO>> showtimesByMovie(@Path("id") int movieId);

    @GET("movies/tmdb/{tmdbId}/showtimes")
    Call<List<ShowtimeDTO>> showtimesByTmdb(@Path("tmdbId") int tmdbId);

    @GET("showtimes")
    Call<List<ShowtimeDTO>> listShowtimes(@Query("movieId") Integer movieId);

    @GET("showtimes/{id}/seats")
    Call<List<SeatDTO>> seats(@Path("id") long showtimeId);

    // ===== BOOKINGS =====
    @POST("bookings")
    Call<CreateBookingResponse> createBooking(@Body CreateBookingRequest body);

    @POST("bookings")
    Call<Map<String,Object>> createBooking(@Body Map<String,Object> body);

    @POST("bookings/{id}/pay")
    Call<PayResponse> pay(@Path("id") long bookingId);

    @GET("bookings/{id}")
    Call<Map<String,Object>> getBooking(@Path("id") long id);

    @GET("bookings/me")
    Call<List<BookingDto>> myBookings();

    @GET("bookings/{id}/detail")
    Call<TicketDetailDto> getTicketDetail(@Path("id") long id);

    // ===== PAYMENT (mock/real) =====
    @POST("pay/vnpay/create")
    Call<Map<String,Object>> vnpayCreate(@Body Map<String,Object> body);

    @POST("pay/momo/create")
    Call<Map<String,Object>> momoCreate(@Body Map<String,Object> body);

    // ===== ADMIN =====
    @POST("admin/movies")
    Call<Map<String, Object>> adminCreateMovie(@Body Map<String, Object> body);

    @PATCH("admin/movies/{id}")
    Call<Map<String, Object>> adminUpdateMovie(@Path("id") long id, @Body Map<String, Object> body);

    @DELETE("admin/movies/{id}")
    Call<Map<String, Object>> adminDeleteMovie(@Path("id") long id);

    @GET("admin/showtimes")
    Call<List<AdminModels.ShowtimeAdminDTO>> adminListShowtimes(@Query("movieId") Integer movieId);

    @POST("admin/showtimes")
    Call<AdminModels.ShowtimeAdminDTO> adminCreateShowtime(@Body AdminModels.ShowtimeAdminCreate body);

    @PATCH("admin/showtimes/{id}")
    Call<AdminModels.ShowtimeAdminDTO> adminUpdateShowtime(@Path("id") long id, @Body Map<String, Object> body);

    @PATCH("admin/showtimes/{id}/lock")
    Call<Map<String, Object>> adminLockShowtime(@Path("id") long id, @Query("locked") boolean locked);

    @DELETE("admin/showtimes/{id}")
    Call<Map<String, Object>> adminDeleteShowtime(@Path("id") long id);

    @POST("admin/showtimes/bulk")
    Call<Map<String, Object>> adminCreateShowtimesBulk(@Body Map<String, Object> body);
}
