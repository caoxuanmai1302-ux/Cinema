package com.example.cinema.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class Movie {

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


    @SerializedName("genres")
    public List<Genre> genres;

    @SerializedName("runtime")
    public int runtime;

    @SerializedName("original_language")
    public String originalLanguage;

    @SerializedName("production_countries")
    public List<Country> productionCountries;

    public String posterUrlW500() {
        if (posterPath == null || posterPath.isEmpty()) return null;
        return "https://image.tmdb.org/t/p/w500" + posterPath;
    }

    public static class Genre {
        public int id;
        public String name;
    }

    public static class Country {
        @SerializedName("iso_3166_1")
        public String code;

        public String name;
    }
}
