package com.example.cinema.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cinema.R;
import com.example.cinema.api.ApiClient;
import com.example.cinema.api.ApiService;
import com.example.cinema.data.BookingDto;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TicketsFragment extends Fragment {
    RecyclerView rv;
    Ad ad;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle b) {
        View v = i.inflate(R.layout.fragment_tickets, c, false);
        rv = v.findViewById(R.id.rv);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        ad = new Ad();
        rv.setAdapter(ad);
        load();
        return v;
    }

    void load() {
        ApiClient.svc(requireContext(), ApiService.class)
                .myBookings()
                .enqueue(new Callback<List<BookingDto>>() {
                    @Override
                    public void onResponse(@NonNull Call<List<BookingDto>> call,
                                           @NonNull Response<List<BookingDto>> r) {
                        if (r.isSuccessful() && r.body() != null) {
                            ad.set(r.body());
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<List<BookingDto>> call, @NonNull Throwable t) {
                        // TODO: show a Toast/log if bạn muốn
                    }
                });
    }

    static class Ad extends RecyclerView.Adapter<VH> {
        final List<BookingDto> data = new ArrayList<>();

        void set(List<BookingDto> d) {
            data.clear();
            data.addAll(d);
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup p, int viewType) {
            View item = LayoutInflater.from(p.getContext()).inflate(R.layout.item_ticket, p, false);
            return new VH(item);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            BookingDto b = data.get(position);
            h.title.setText(b.title);

            // "Suất: %1$s • Tổng: %2$dđ"
            h.info.setText(h.itemView.getContext().getString(R.string.ticket_info, b.startAt, (int) b.totalPrice));

            // "Ghế: %1$s"
            h.seats.setText(h.itemView.getContext().getString(R.string.ticket_seats, b.seatCodesCsv));

            h.status.setText(b.status);
        }

        @Override
        public int getItemCount() {
            return data.size();
        }
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView title, info, seats, status;

        VH(@NonNull View v) {
            super(v);
            title = v.findViewById(R.id.tvTitle);
            info = v.findViewById(R.id.tvInfo);
            seats = v.findViewById(R.id.tvSeats);
            status = v.findViewById(R.id.tvStatus);
        }
    }
}
