package com.example.cinema.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cinema.R;
import com.example.cinema.api.TmdbClient;
import com.example.cinema.api.TmdbService;
import com.example.cinema.model.tmdb.Movie;
import com.example.cinema.model.tmdb.MovieResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {

    private MoviesAdapter ad;
    private ProgressBar progress;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inf.inflate(R.layout.fragment_home, container, false);

        RecyclerView rv = v.findViewById(R.id.rvMovies);
        progress = v.findViewById(R.id.progress);

        rv.setLayoutManager(new GridLayoutManager(getContext(), 2));
        ad = new MoviesAdapter(movie -> {
            if (movie == null || movie.id <= 0) {
                Toast.makeText(getContext(), "Phim không hợp lệ", Toast.LENGTH_SHORT).show();
                return;
            }
            Bundle args = new Bundle();
            args.putInt("movieId", movie.id);
            Navigation.findNavController(v).navigate(R.id.action_home_to_detail, args);
        });
        rv.setAdapter(ad);

        loadNowPlaying();
        return v;
    }

    private void loadNowPlaying() {
        if (!isAdded()) return;
        progress.setVisibility(View.VISIBLE);

        // Quan trọng: TmdbClient.get(requireContext()) để có API key từ local.properties
        TmdbService api = TmdbClient.get(requireContext()).create(TmdbService.class);

        api.nowPlaying(1, "vi-VN").enqueue(new Callback<MovieResponse>() {
            @Override
            public void onResponse(@NonNull Call<MovieResponse> call, @NonNull Response<MovieResponse> res) {
                if (!isAdded()) return;
                progress.setVisibility(View.GONE);

                if (res.isSuccessful() && res.body() != null) {
                    List<Movie> list = res.body().results != null ? res.body().results : new ArrayList<>();
                    ad.submit(list);
                    if (list.isEmpty()) {
                        Toast.makeText(getContext(), "Chưa có phim đang chiếu.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(getContext(), "TMDB lỗi " + res.code(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<MovieResponse> call, @NonNull Throwable t) {
                if (!isAdded()) return;
                progress.setVisibility(View.GONE);
                Toast.makeText(getContext(), t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
