package com.example.cinema.ui.orders;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.cinema.R;
import com.example.cinema.api.ApiServerClient;
import com.example.cinema.api.ApiService;
import com.example.cinema.data.BookingDto;

import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrdersFragment extends Fragment {
    private TextView tv;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup c, @Nullable Bundle b) {
        View v = inf.inflate(R.layout.fragment_orders, c, false);
        tv = v.findViewById(R.id.tvOrders);
        load();
        return v;
    }

    private void load() {
        ApiService api = ApiServerClient.get(requireContext()).create(ApiService.class);
        api.myBookings().enqueue(new Callback<List<BookingDto>>() {
            @Override
            public void onResponse(Call<List<BookingDto>> call, Response<List<BookingDto>> res) {
                if (!isAdded()) return;
                if (res.isSuccessful() && res.body() != null) {
                    StringBuilder sb = new StringBuilder();
                    for (BookingDto r : res.body()) {
                        long id = r.id;
                        String status = r.status;
                        String room = r.room;
                        String startAt = String.valueOf(r.startAt);
                        String seats = r.seatCodesCsv;
                        double total = r.totalPrice;

                        sb.append("#").append(id)
                                .append(" • ").append(status)
                                .append(" • ").append(room)
                                .append(" • ").append(startAt)
                                .append(" • ").append(seats)
                                .append(" • ").append(String.format(Locale.US, "%,.0f", total)).append("đ")
                                .append("\n");
                    }
                    tv.setText(sb.length() > 0 ? sb.toString() : "Chưa có đơn");
                } else {
                    tv.setText("Tải đơn lỗi " + res.code());
                }
            }

            @Override
            public void onFailure(Call<List<BookingDto>> call, Throwable t) {
                if (!isAdded()) return;
                tv.setText("Lỗi: " + t.getMessage());
            }
        });
    }
}
