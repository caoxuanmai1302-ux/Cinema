package com.example.cinema.ui.detail;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.cinema.R;
import com.example.cinema.api.ApiServerClient;
import com.example.cinema.api.ApiService;
import com.example.cinema.data.Repository;
import com.example.cinema.model.ShowtimeDTO;
import com.example.cinema.model.tmdb.MovieDetail;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MovieDetailFragment extends Fragment {

    private int movieId;
    private Repository repo;
    private ProgressBar progress;
    private ShowtimesAdapter ad;
    private ImageView imgPoster;
    private TextView tvTitle, tvOverview, tvInfo;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        View v = inf.inflate(R.layout.fragment_movie_detail, container, false);

        movieId = (getArguments() != null) ? getArguments().getInt("movieId", 0) : 0;
        if (movieId <= 0) return v;

        repo = new Repository(requireContext());
        imgPoster  = v.findViewById(R.id.imgPoster);
        tvTitle    = v.findViewById(R.id.tvTitle);
        tvOverview = v.findViewById(R.id.tvOverview);
        tvInfo     = v.findViewById(R.id.tvInfo);
        progress   = v.findViewById(R.id.progress);

        RecyclerView rv = v.findViewById(R.id.rvShowtimes);
        rv.setLayoutManager(new LinearLayoutManager(getContext(), RecyclerView.HORIZONTAL, false));
        ad = new ShowtimesAdapter(s -> {
            Bundle args = new Bundle();
            args.putLong("showtimeId", s.id);
            args.putString("startAt", s.startAt);
            args.putString("room", s.room);
            Navigation.findNavController(v).navigate(R.id.action_detail_to_showtime, args);
        });
        rv.setAdapter(ad);

        progress.setVisibility(View.VISIBLE);

        repo.loadMovieDetail(movieId, (MovieDetail m, Throwable err) -> {
            if (!isAdded()) return;

            requireActivity().runOnUiThread(() -> {
                if (m != null) {

                    tvTitle.setText(nonNull(m.title));
                    tvOverview.setText(nonNull(m.overview));

                    String info = join(" • ",
                            buildGenres(m.genres),
                            buildRuntime(m.runtime),
                            buildCountry(m.productionCountries),
                            buildLanguage(m.originalLanguage),
                            buildScore(m.voteAverage),
                            buildYear(m.releaseDate)
                    );
                    tvInfo.setText(info);

                    String poster = buildPoster(m);
                    if (poster != null && !poster.isEmpty()) {
                        Glide.with(imgPoster.getContext())
                                .load(poster)
                                .placeholder(R.drawable.ic_poster_placeholder)
                                .into(imgPoster);
                    }

                } else {
                    Toast.makeText(getContext(), "Lỗi tải phim", Toast.LENGTH_LONG).show();
                }

                loadShowtimes();
            });
        });

        return v;
    }

    private void loadShowtimes() {
        ApiService api = ApiServerClient.get(requireContext()).create(ApiService.class);

        api.showtimesByTmdb(movieId).enqueue(new Callback<List<ShowtimeDTO>>() {
            @Override
            public void onResponse(Call<List<ShowtimeDTO>> call, Response<List<ShowtimeDTO>> res) {
                if (!isAdded()) return;
                progress.setVisibility(View.GONE);
                if (res.isSuccessful() && res.body() != null) {
                    ad.submit(res.body());
                }
            }

            @Override
            public void onFailure(Call<List<ShowtimeDTO>> call, Throwable t) {
                if (!isAdded()) return;
                progress.setVisibility(View.GONE);
            }
        });
    }

    private String nonNull(String s) { return s == null ? "" : s; }

    private String buildGenres(List<?> genres) {
        if (genres == null || genres.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (Object g : genres) {
            try {
                String name = (String) g.getClass().getField("name").get(g);
                if (name != null && !name.isEmpty()) {
                    if (sb.length() > 0) sb.append(", ");
                    sb.append(name);
                }
            } catch (Exception ignored) {}
        }
        return sb.append(" • ").toString();
    }

    private String buildRuntime(Integer runtime) {
        if (runtime == null || runtime <= 0) return null;
        return runtime + " phút";
    }

    private String buildCountry(List<?> countries) {
        if (countries == null || countries.isEmpty()) return null;
        try {
            Object c = countries.get(0);
            return "Quốc gia: " + (String) c.getClass().getField("name").get(c);
        } catch (Exception ignored) { return null; }
    }

    private String buildLanguage(String lang) {
        if (lang == null || lang.isEmpty()) return null;
        return "Ngôn ngữ: " + lang;
    }

    private String buildScore(Float r) {
        if (r == null) return null;
        return "⭐ " + r + "/10";
    }

    private String buildYear(String release) {
        if (release == null || release.length() < 4) return null;
        return "Năm: " + release.substring(0, 4);
    }

    private String join(String sep, Object... arr) {
        StringBuilder sb = new StringBuilder();
        for (Object o : arr) {
            if (o != null) {
                if (sb.length() > 0) sb.append(sep);
                sb.append(o);
            }
        }
        return sb.toString();
    }

    private String buildPoster(MovieDetail m) {
        if (m.posterPath == null || m.posterPath.isEmpty()) return null;
        return "https://image.tmdb.org/t/p/w500" + m.posterPath;
    }
}
