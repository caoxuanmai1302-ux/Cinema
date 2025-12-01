package com.example.cinema;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import com.example.cinema.model.tmdb.MovieDetail;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.cinema.api.ApiServerClient;
import com.example.cinema.api.ApiService;
import com.example.cinema.api.TmdbClient;
import com.example.cinema.api.TmdbService;
import com.example.cinema.model.ShowtimeDTO;
import com.example.cinema.model.tmdb.Movie;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MovieDetailActivity extends AppCompatActivity {

    private TextView tvTitle, tvGenre, tvDuration, tvDescription;
    private TextView tvScore, tvCountry, tvLanguage, tvYear;
    private ImageView imgPoster;
    private RecyclerView rvShowtimes;

    private ShowtimesAdapter adapter;

    private long movieId;
    private int tmdbId;
    private String movieTitle, movieGenre, movieDescription;
    private int durationMin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_detail);

        tvTitle = findViewById(R.id.tvTitle);
        tvGenre = findViewById(R.id.tvGenre);
        tvDuration = findViewById(R.id.tvDuration);
        tvDescription = findViewById(R.id.tvDescription);
        tvScore = findViewById(R.id.tvScore);
        tvCountry = findViewById(R.id.tvCountry);
        tvLanguage = findViewById(R.id.tvLanguage);
        tvYear = findViewById(R.id.tvYear);
        imgPoster = findViewById(R.id.imgPoster);

        rvShowtimes = findViewById(R.id.rvShowtimes);
        rvShowtimes.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ShowtimesAdapter(this::onShowtimeClick);
        rvShowtimes.setAdapter(adapter);

        movieId = getIntent().getLongExtra("movieId", -1);
        tmdbId = getIntent().getIntExtra("tmdbId", -1);
        movieTitle = getIntent().getStringExtra("title");
        movieGenre = getIntent().getStringExtra("genre");
        movieDescription = getIntent().getStringExtra("description");
        durationMin = getIntent().getIntExtra("durationMin", 0);

        tvTitle.setText(movieTitle != null ? movieTitle : "");
        tvGenre.setText(movieGenre != null ? movieGenre : "");
        tvDuration.setText(durationMin > 0 ? ("Thời lượng: " + durationMin + " phút") : "");
        tvDescription.setText(movieDescription != null ? movieDescription : "");

        if (movieId > 0) {
            loadShowtimes((int) movieId);
        }

        if (tmdbId > 0) {
            loadTmdbDetail(tmdbId);
        }
    }

    private void loadTmdbDetail(int id) {
        TmdbService api = TmdbClient.get(this).create(TmdbService.class);

        api.movieDetail(id).enqueue(new Callback<MovieDetail>() {

            @Override
            public void onResponse(Call<MovieDetail> call, Response<MovieDetail> res) {
                if (!res.isSuccessful() || res.body() == null) return;

                MovieDetail m = res.body();

                if (m.posterPath != null) {
                    Glide.with(MovieDetailActivity.this)
                            .load("https://image.tmdb.org/t/p/w500" + m.posterPath)
                            .into(imgPoster);
                }

                if (m.genres != null && !m.genres.isEmpty()) {
                    tvGenre.setText("Thể loại: " + m.genres.get(0).name);
                }

                if (m.runtime > 0) {
                    tvDuration.setText("Thời lượng: " + m.runtime + " phút");
                }

                if (m.overview != null) {
                    tvDescription.setText(m.overview);
                }

                tvScore.setText("Điểm TMDB: " + m.voteAverage);

                if (m.productionCountries != null && !m.productionCountries.isEmpty()) {
                    tvCountry.setText("Quốc gia: " + m.productionCountries.get(0).name);
                }

                tvLanguage.setText("Ngôn ngữ: " + m.originalLanguage);

                if (m.releaseDate != null && m.releaseDate.length() >= 4) {
                    tvYear.setText("Năm: " + m.releaseDate.substring(0, 4));
                }
            }

            @Override
            public void onFailure(Call<MovieDetail> call, Throwable t) {
                Toast.makeText(MovieDetailActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadShowtimes(int id) {
        ApiService api = ApiServerClient.get(this).create(ApiService.class);
        api.showtimesByMovie(id).enqueue(new Callback<List<ShowtimeDTO>>() {
            @Override
            public void onResponse(Call<List<ShowtimeDTO>> call, Response<List<ShowtimeDTO>> res) {
                if (res.isSuccessful() && res.body() != null) {
                    adapter.setData(res.body());
                }
            }

            @Override
            public void onFailure(Call<List<ShowtimeDTO>> call, Throwable t) {
                Toast.makeText(MovieDetailActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void onShowtimeClick(ShowtimeDTO showtime) {
        Intent it = new Intent(this, SeatsActivity.class);
        it.putExtra("showtimeId", showtime.id);
        it.putExtra("startAt", showtime.startAt);
        it.putExtra("room", showtime.room);
        startActivity(it);
    }

    static class ShowtimesAdapter extends RecyclerView.Adapter<VH> {
        interface OnClick { void onClick(ShowtimeDTO s); }
        private final OnClick onClick;
        private final List<ShowtimeDTO> data = new ArrayList<>();

        ShowtimesAdapter(OnClick onClick) { this.onClick = onClick; }

        void setData(List<ShowtimeDTO> d) {
            data.clear();
            if (d != null) data.addAll(d);
            notifyDataSetChanged();
        }

        @Override
        public VH onCreateViewHolder(android.view.ViewGroup p, int viewType) {
            android.view.View v = android.view.LayoutInflater.from(p.getContext())
                    .inflate(android.R.layout.simple_list_item_2, p, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(VH h, int pos) {
            ShowtimeDTO s = data.get(pos);
            h.t1.setText(s.room != null ? s.room : "Suất");
            h.t2.setText(s.startAt != null ? s.startAt : "");
            h.itemView.setOnClickListener(v -> onClick.onClick(s));
        }

        @Override
        public int getItemCount() { return data.size(); }
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView t1, t2;
        VH(android.view.View v) {
            super(v);
            t1 = v.findViewById(android.R.id.text1);
            t2 = v.findViewById(android.R.id.text2);
        }
    }
}
