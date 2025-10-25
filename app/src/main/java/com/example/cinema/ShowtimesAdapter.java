package com.example.cinema;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.cinema.data.ShowtimeDto;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class ShowtimesAdapter extends RecyclerView.Adapter<ShowtimesAdapter.ViewHolder> {
    private List<ShowtimeDto> showtimes;
    private OnShowtimeClickListener listener;

    public interface OnShowtimeClickListener {
        void onClick(ShowtimeDto showtime);
    }

    public ShowtimesAdapter(OnShowtimeClickListener listener) {
        this.listener = listener;
    }

    public void setShowtimes(List<ShowtimeDto> showtimes) {
        this.showtimes = showtimes;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_showtime, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ShowtimeDto showtime = showtimes.get(position);
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        holder.tvStartAt.setText("Thời gian: " + sdf.format(showtime.startAt));
        holder.tvPrice.setText("Giá: " + MoneyJava.formatVND(showtime.price));
        holder.itemView.setOnClickListener(v -> listener.onClick(showtime));
    }

    @Override
    public int getItemCount() {
        return showtimes != null ? showtimes.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvStartAt, tvPrice;

        ViewHolder(View itemView) {
            super(itemView);
            tvStartAt = itemView.findViewById(R.id.tvStartAt);
            tvPrice = itemView.findViewById(R.id.tvPrice);
        }
    }
}