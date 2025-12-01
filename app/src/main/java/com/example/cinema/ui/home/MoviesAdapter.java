package com.example.cinema.ui.home;

import android.view.*;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.cinema.R;
import com.example.cinema.model.tmdb.Movie;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MoviesAdapter extends RecyclerView.Adapter<MoviesAdapter.Holder> {
    public interface OnClick { void onMovie(Movie m); }

    private final List<Movie> data = new ArrayList<>();
    private final OnClick onClick;

    public MoviesAdapter(OnClick onClick){ this.onClick = onClick; }

    // Overload KHÔNG tham số để tránh lỗi "Expected 1 argument but found 0"
    public void submit() { submit(Collections.emptyList()); }

    public void submit(List<Movie> list){
        data.clear();
        if (list != null) data.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup p, int v) {
        return new Holder(LayoutInflater.from(p.getContext()).inflate(R.layout.item_movie, p, false));
    }

    @Override public void onBindViewHolder(@NonNull Holder h, int pos){
        Movie m = data.get(pos);
        h.title.setText(m.title);
        Glide.with(h.poster)
                .load(m.posterUrlW500())
                .placeholder(R.drawable.ic_poster_placeholder)
                .into(h.poster);
        h.itemView.setOnClickListener(v -> onClick.onMovie(m));
    }

    @Override public int getItemCount(){ return data.size(); }

    static class Holder extends RecyclerView.ViewHolder {
        ImageView poster; TextView title;
        Holder(View v){
            super(v);
            poster = v.findViewById(R.id.imgPoster);
            title  = v.findViewById(R.id.tvTitle);
        }
    }
}
