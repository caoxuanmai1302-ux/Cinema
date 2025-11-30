package com.example.cinema;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cinema.api.ApiServerClient;
import com.example.cinema.api.ApiService;
import com.example.cinema.model.ShowtimeDTO;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Hiển thị chi tiết phim (nhận từ Intent) + danh sách suất chiếu lấy từ API showtimesByMovie
 * YÊU CẦU: ApiService đã có:
 *   @GET("showtimes/by-movie") Call<List<ShowtimeDTO>> showtimesByMovie(@Query("movieId") int movieId);
 */
public class MovieDetailActivity extends AppCompatActivity {

    private TextView tvTitle, tvGenre, tvDuration, tvDescription;
    private RecyclerView rvShowtimes;
    private ShowtimesAdapter adapter;

    private long movieId;
    private String movieTitle, movieGenre, movieDescription;
    private int durationMin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_detail);

        // ---- Bind views
        tvTitle = findViewById(R.id.tvTitle);
        tvGenre = findViewById(R.id.tvGenre);
        tvDuration = findViewById(R.id.tvDuration);
        tvDescription = findViewById(R.id.tvDescription);
        rvShowtimes = findViewById(R.id.rvShowtimes);

        // ---- Read extras (nếu thiếu sẽ để chuỗi trống/0)
        movieId = getIntent().getLongExtra("movieId", -1);
        movieTitle = getIntent().getStringExtra("title");
        movieGenre = getIntent().getStringExtra("genre");
        movieDescription = getIntent().getStringExtra("description");
        durationMin = getIntent().getIntExtra("durationMin", 0);

        // ---- Fill UI
        tvTitle.setText(movieTitle != null ? movieTitle : "");
        tvGenre.setText(movieGenre != null ? movieGenre : "");
        tvDuration.setText(durationMin > 0 ? ("Thời lượng: " + durationMin + " phút") : "");
        tvDescription.setText(movieDescription != null ? movieDescription : "");

        // ---- Recycler
        rvShowtimes.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ShowtimesAdapter(this::onShowtimeClick);
        rvShowtimes.setAdapter(adapter);

        // ---- Load showtimes
        if (movieId > 0) {
            loadShowtimes((int) movieId);
        } else {
            Toast.makeText(this, "Thiếu movieId", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadShowtimes(int id) {
        ApiService api = ApiServerClient.get(this).create(ApiService.class);
        api.showtimesByMovie(id).enqueue(new Callback<List<ShowtimeDTO>>() {
            @Override public void onResponse(Call<List<ShowtimeDTO>> call, Response<List<ShowtimeDTO>> res) {
                if (res.isSuccessful() && res.body()!=null) {
                    adapter.setData(res.body());
                } else {
                    Toast.makeText(MovieDetailActivity.this, "Lỗi tải suất chiếu ("+res.code()+")", Toast.LENGTH_SHORT).show();
                }
            }
            @Override public void onFailure(Call<List<ShowtimeDTO>> call, Throwable t) {
                Toast.makeText(MovieDetailActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void onShowtimeClick(ShowtimeDTO showtime) {
        // Mở SeatsActivity, activity này sẽ nhúng SeatsFragment và truyền Bundle
        Intent it = new Intent(this, SeatsActivity.class);
        it.putExtra("showtimeId", showtime.id);
        it.putExtra("startAt", showtime.startAt);
        it.putExtra("room", showtime.room);
        startActivity(it);
    }

    // ====== Adapter đơn giản dùng layout hệ thống để tránh thêm resource ======
    static class ShowtimesAdapter extends RecyclerView.Adapter<VH> {
        interface OnClick { void onClick(ShowtimeDTO s); }
        private final OnClick onClick;
        private final List<ShowtimeDTO> data = new ArrayList<>();

        ShowtimesAdapter(OnClick onClick) { this.onClick = onClick; }

        void setData(List<ShowtimeDTO> d){
            data.clear();
            if (d!=null) data.addAll(d);
            notifyDataSetChanged();
        }

        @Override public VH onCreateViewHolder(android.view.ViewGroup p, int viewType) {
            android.view.View v = android.view.LayoutInflater.from(p.getContext())
                    .inflate(android.R.layout.simple_list_item_2, p, false);
            return new VH(v);
        }

        @Override public void onBindViewHolder(VH h, int pos) {
            ShowtimeDTO s = data.get(pos);
            // line1: Phòng chiếu
            h.t1.setText(s.room != null ? s.room : "Suất");
            // line2: thời gian
            h.t2.setText(s.startAt != null ? s.startAt : "");
            h.itemView.setOnClickListener(v -> onClick.onClick(s));
        }

        @Override public int getItemCount() { return data.size(); }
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
