package com.example.cinema.api;

import com.example.cinema.model.tmdb.Movie;
import com.example.cinema.model.tmdb.MovieResponse;
import com.example.cinema.model.tmdb.MovieDetail;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface TmdbService {
    @GET("movie/now_playing")
    Call<MovieResponse> nowPlaying(@Query("page") int page, @Query("language") String language);

    @GET("movie/now_playing")
    Call<MovieResponse> nowPlaying(@Query("page") int page);

    @GET("movie/{id}")
    Call<MovieDetail> movieDetail(@Path("id") int id, @Query("language") String language);

    @GET("movie/{id}")
    Call<MovieDetail> movieDetail(@Path("id") int id);
}
