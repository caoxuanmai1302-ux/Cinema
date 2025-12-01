package com.example.cinema.data;

import android.content.Context;
import androidx.annotation.NonNull;

import com.example.cinema.api.TmdbClient;
import com.example.cinema.api.TmdbService;
import com.example.cinema.model.tmdb.Movie;
import com.example.cinema.model.tmdb.MovieDetail;
import com.example.cinema.model.tmdb.MovieResponse;

import java.util.List;
import java.util.function.BiConsumer;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Repository {
    private final TmdbService tmdb;

    public Repository(@NonNull Context ctx) {
        this.tmdb = TmdbClient.get(ctx).create(TmdbService.class);
    }

    public void loadNowPlaying(int page, BiConsumer<List<Movie>, Throwable> cb) {
        tmdb.nowPlaying(page, "vi-VN").enqueue(new Callback<MovieResponse>() {
            @Override public void onResponse(Call<MovieResponse> call, Response<MovieResponse> res) {
                if (res.isSuccessful() && res.body() != null) {
                    cb.accept(res.body().results, null);
                } else {
                    cb.accept(null, new RuntimeException("HTTP " + res.code()));
                }
            }
            @Override public void onFailure(Call<MovieResponse> call, Throwable t) {
                cb.accept(null, t);
            }
        });
    }

    public void loadMovieDetail(int id, BiConsumer<MovieDetail, Throwable> cb) {
        tmdb.movieDetail(id, "vi-VN").enqueue(new Callback<MovieDetail>() {
            @Override public void onResponse(Call<MovieDetail> call, Response<MovieDetail> res) {
                if (res.isSuccessful() && res.body() != null) {
                    cb.accept(res.body(), null);
                } else {
                    cb.accept(null, new RuntimeException("HTTP " + res.code()));
                }
            }
            @Override public void onFailure(Call<MovieDetail> call, Throwable t) {
                cb.accept(null, t);
            }
        });
    }
}
