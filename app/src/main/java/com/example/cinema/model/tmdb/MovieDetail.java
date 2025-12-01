package com.example.cinema.model.tmdb;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class MovieDetail {

    public int id;
    public String title;

    @SerializedName("overview")
    public String overview;

    @SerializedName("poster_path")
    public String posterPath;

    @SerializedName("backdrop_path")
    public String backdropPath;

    @SerializedName("vote_average")
    public float voteAverage;

    @SerializedName("release_date")
    public String releaseDate;

    @SerializedName("runtime")
    public int runtime;

    // Genres
    @SerializedName("genres")
    public List<Genre> genres;

    // Country list
    @SerializedName("production_countries")
    public List<Country> productionCountries;

    // Original language
    @SerializedName("original_language")
    public String originalLanguage;

    public static class Genre {
        public int id;
        public String name;
    }

    public static class Country {
        @SerializedName("iso_3166_1")
        public String code;
        public String name;
    }

    public String posterW500() {
        return posterPath == null ? null : "https://image.tmdb.org/t/p/w500" + posterPath;
    }
}
