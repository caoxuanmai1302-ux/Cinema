package com.example.cinema.net;

import com.example.cinema.data.*;
import retrofit2.Call;
import retrofit2.http.*;
import java.util.List;

public interface ApiService {
    @POST("auth/register")
    Call<GenericResp> register(@Body RegisterReq req);

    @POST("auth/login")
    Call<LoginResp> login(@Body LoginReq req);

    @GET("movies")
    Call<List<MovieDto>> getMovies(@Query("q") String query, @Query("page") int page, @Query("size") int size);

    @GET("movies/{id}")
    Call<MovieDetailResp> getMovieDetail(@Path("id") long id);

    @GET("showtimes/{id}")
    Call<ShowtimeDto> getShowtimeDetail(@Path("id") long showtimeId);

    @GET("showtimes/{id}/seats")
    Call<SeatsResp> getSeats(@Path("id") long showtimeId);

    @POST("bookings")
    Call<BookingCreated> createBooking(@Header("Authorization") String token, @Body BookingCreate req);

    @POST("bookings/{id}/pay")
    Call<GenericResp> payBooking(@Header("Authorization") String token, @Path("id") long bookingId);

    @GET("bookings/me")
    Call<List<BookingDto>> getMyBookings(@Header("Authorization") String token);

    // Admin
    @POST("admin/movies")
    Call<GenericResp> addMovie(@Header("Authorization") String token, @Body MovieDto movie);

    @POST("admin/showtimes")
    Call<GenericResp> addShowtime(@Header("Authorization") String token, @Body ShowtimeDto showtime);

    @POST("admin/showtimes/{id}/lock")
    Call<GenericResp> lockShowtime(@Header("Authorization") String token, @Path("id") long showtimeId, @Body LockReq req);
}

class LockReq {
    public boolean locked;
}