package com.example.cinema;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.cinema.data.MovieDto;
import java.util.List;

public class MoviesAdapter extends RecyclerView.Adapter<MoviesAdapter.ViewHolder> {
    private List<MovieDto> movies;
    private OnMovieClickListener listener;

    public interface OnMovieClickListener {
        void onClick(MovieDto movie);
    }

    public MoviesAdapter(OnMovieClickListener listener) {
        this.listener = listener;
    }

    public void setMovies(List<MovieDto> movies) {
        this.movies = movies;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_movie, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MovieDto movie = movies.get(position);
        holder.tvTitle.setText(movie.title);
        holder.tvGenre.setText(movie.genre);
        Glide.with(holder.itemView.getContext()).load(movie.poster).into(holder.ivPoster);
        holder.itemView.setOnClickListener(v -> listener.onClick(movie));
    }

    @Override
    public int getItemCount() {
        return movies != null ? movies.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvGenre;
        ImageView ivPoster;

        ViewHolder(View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvGenre = itemView.findViewById(R.id.tvGenre);
            ivPoster = itemView.findViewById(R.id.ivPoster);
        }
    }
}