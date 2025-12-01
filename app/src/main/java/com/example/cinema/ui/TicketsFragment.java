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
import com.example.cinema.api.ApiServerClient;
import com.example.cinema.api.ApiService;
import com.example.cinema.data.BookingDto;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import android.content.Intent;
import com.example.cinema.ui.TicketDetailActivity;

public class TicketsFragment extends Fragment {
    RecyclerView rv;
    Ad ad;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle b) {
        View v = i.inflate(R.layout.fragment_tickets, c, false);
        rv = v.findViewById(R.id.rv);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setHasFixedSize(true);
        rv.setItemViewCacheSize(12);

        ad = new Ad();
        rv.setAdapter(ad);
        load();
        return v;
    }

    void load() {
        ApiService api = ApiServerClient.get(requireContext()).create(ApiService.class);
        api.myBookings().enqueue(new Callback<List<BookingDto>>() {
            @Override public void onResponse(@NonNull Call<List<BookingDto>> call,
                                             @NonNull Response<List<BookingDto>> r) {
                if (!isAdded()) return;
                if (r.isSuccessful() && r.body()!=null) {
                    ad.submit(r.body());
                } else {
                    ad.submit(new ArrayList<>());
                }
            }
            @Override public void onFailure(@NonNull Call<List<BookingDto>> call, @NonNull Throwable t) {
                if (!isAdded()) return;
                ad.submit(new ArrayList<>());
            }
        });
    }

    static class Ad extends RecyclerView.Adapter<VH> {
        final List<BookingDto> data = new ArrayList<>();
        void submit(List<BookingDto> list){
            data.clear();
            if (list!=null) data.addAll(list);
            notifyDataSetChanged();
        }

        @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int vt) {
            return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_ticket, p, false));
        }

        @Override public void onBindViewHolder(@NonNull VH h, int i) {
            BookingDto b = data.get(i);

            String roomTxt = (b.room != null && !b.room.isEmpty()) ? ("Phòng " + b.room) : "Phòng ?";
            h.title.setText(roomTxt);

            String start = (b.startAt != null) ? b.startAt : "?";
            String tong = vnd(b.totalPrice);
            h.info.setText("Suất: " + start + " • Tổng: " + tong);

            String seats = (b.seatCodesCsv != null) ? b.seatCodesCsv : "";
            h.seats.setText("Ghế: " + seats);

            h.status.setText(b.status != null ? b.status : "");

            TextView tvTotal = h.itemView.findViewById(R.id.tvTotal);
            if (tvTotal != null) tvTotal.setText(tong);

            h.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(v.getContext(), TicketDetailActivity.class);
                intent.putExtra("bookingId", b.id);
                v.getContext().startActivity(intent);
            });
        }

        @Override public int getItemCount() { return data.size(); }

        private static String vnd(double value) {
            NumberFormat nf = NumberFormat.getInstance(new Locale("vi","VN"));
            return nf.format(Math.round(value)) + "đ";
        }
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView title, info, seats, status;
        VH(@NonNull View v) {
            super(v);
            title = v.findViewById(R.id.tvTitle);
            info  = v.findViewById(R.id.tvInfo);
            seats = v.findViewById(R.id.tvSeats);
            status= v.findViewById(R.id.tvStatus);
        }
    }
}
