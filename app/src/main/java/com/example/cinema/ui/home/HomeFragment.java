package com.example.cinema.ui.home;

import android.os.Bundle;
import android.view.*;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.annotation.*;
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
    private MoviesAdapter ad; private ProgressBar progress;

    @Nullable @Override public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup c, @Nullable Bundle b) {
        View v = inf.inflate(R.layout.fragment_home, c, false);
        RecyclerView rv = v.findViewById(R.id.rvMovies);
        progress = v.findViewById(R.id.progress);
        rv.setLayoutManager(new GridLayoutManager(getContext(), 2));
        ad = new MoviesAdapter(m -> {
            Bundle args = new Bundle();
            args.putInt("movieId", m.id);
            Navigation.findNavController(v).navigate(R.id.action_home_to_detail, args);
        });
        rv.setAdapter(ad);
        load();
        return v;
    }

    private void load(){
        progress.setVisibility(View.VISIBLE);
        TmdbService api = TmdbClient.get().create(TmdbService.class);
        api.nowPlaying(1, "vi-VN").enqueue(new Callback<MovieResponse>() {
            @Override public void onResponse(Call<MovieResponse> call, Response<MovieResponse> res) {
                if (!isAdded()) return;
                progress.setVisibility(View.GONE);
                if (res.isSuccessful() && res.body()!=null) {
                    List<Movie> list = res.body().results!=null?res.body().results:new ArrayList<>();
                    ad.submit(list);
                } else Toast.makeText(getContext(),"TMDB lỗi "+res.code(),Toast.LENGTH_LONG).show();
            }
            @Override public void onFailure(Call<MovieResponse> call, Throwable t) {
                if (!isAdded()) return;
                progress.setVisibility(View.GONE);
                Toast.makeText(getContext(), t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
