package com.example.cinema;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.cinema.data.MovieDetailResp;
import com.example.cinema.data.ShowtimeDto;
import com.example.cinema.net.ApiClient;
import com.example.cinema.net.ApiService;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MovieDetailActivity extends AppCompatActivity {
    private TextView tvTitle, tvGenre, tvDuration, tvDescription;
    private RecyclerView rvShowtimes;
    private ShowtimesAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_detail);

        long movieId = getIntent().getLongExtra("movieId", -1);
        tvTitle = findViewById(R.id.tvTitle);
        tvGenre = findViewById(R.id.tvGenre);
        tvDuration = findViewById(R.id.tvDuration);
        tvDescription = findViewById(R.id.tvDescription);
        rvShowtimes = findViewById(R.id.rvShowtimes);
        rvShowtimes.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ShowtimesAdapter(this::onShowtimeClick);
        rvShowtimes.setAdapter(adapter);

        loadMovieDetail(movieId);
    }

    private void loadMovieDetail(long movieId) {
        ApiService api = ApiClient.getClient().create(ApiService.class);
        api.getMovieDetail(movieId).enqueue(new Callback<MovieDetailResp>() {
            @Override
            public void onResponse(Call<MovieDetailResp> call, Response<MovieDetailResp> response) {
                if (response.isSuccessful()) {
                    MovieDetailResp resp = response.body();
                    tvTitle.setText(resp.movie.title);
                    tvGenre.setText(resp.movie
                            tvGenre.setText(resp.movie.genre);
                    tvDuration.setText("Thời lượng: " + resp.movie.durationMin + " phút");
                    tvDescription.setText(resp.movie.description);
                    adapter.setShowtimes(resp.showtimes);
                } else {
                    Toast.makeText(MovieDetailActivity.this, "Lỗi tải chi tiết", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<MovieDetailResp> call, Throwable t) {
                Toast.makeText(MovieDetailActivity.this, "Lỗi mạng", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void onShowtimeClick(ShowtimeDto showtime) {
        Intent intent = new Intent(this, SeatActivity.class);
        intent.putExtra("showtimeId", showtime.id);
        startActivity(intent);
    }
}
