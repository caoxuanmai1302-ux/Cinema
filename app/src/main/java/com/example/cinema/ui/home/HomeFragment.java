package com.example.cinema.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.cinema.MoviesAdapter;
import com.example.cinema.MoneyJava;
import com.example.cinema.R;
import com.example.cinema.core.Session;
import com.example.cinema.data.MovieDto;
import com.example.cinema.net.ApiClient;
import com.example.cinema.net.ApiService;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {
    private RecyclerView rvMovies;
    private MoviesAdapter adapter;
    private Session session;

    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_home, container, false);
        rvMovies = root.findViewById(R.id.rvMovies);
        rvMovies.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new MoviesAdapter(this::onMovieClick);
        rvMovies.setAdapter(adapter);

        session = new Session(getContext());
        loadMovies();
        return root;
    }

    private void loadMovies() {
        ApiService api = ApiClient.getClient().create(ApiService.class);
        api.getMovies("", 1, 20).enqueue(new Callback<List<MovieDto>>() {
            @Override
            public void onResponse(Call<List<MovieDto>> call, Response<List<MovieDto>> response) {
                if (response.isSuccessful()) {
                    adapter.setMovies(response.body());
                } else {
                    Toast.makeText(getContext(), "Lỗi tải phim", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<MovieDto>> call, Throwable t) {
                Toast.makeText(getContext(), "Lỗi mạng", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void onMovieClick(MovieDto movie) {
        Intent intent = new Intent(getContext(), com.example.cinema.MovieDetailActivity.class);
        intent.putExtra("movieId", movie.id);
        startActivity(intent);
    }
}