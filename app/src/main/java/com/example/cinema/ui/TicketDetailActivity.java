package com.example.cinema.ui;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.cinema.R;
import com.example.cinema.api.ApiServerClient;
import com.example.cinema.api.ApiService;
import com.example.cinema.data.TicketDetailDto;
import com.example.cinema.util.QRUtil;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TicketDetailActivity extends AppCompatActivity {

    private ImageView imgQR;
    private TextView tvMovie, tvSeats, tvTime, tvRoom, tvStatus, tvTotal;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ticket_detail);

        imgQR   = findViewById(R.id.imgQR);
        tvMovie = findViewById(R.id.tvMovie);
        tvSeats = findViewById(R.id.tvSeats);
        tvTime  = findViewById(R.id.tvTime);
        tvRoom  = findViewById(R.id.tvRoom);
        tvStatus= findViewById(R.id.tvStatus);
        tvTotal = findViewById(R.id.tvTotal);

        long bookingId = getIntent().getLongExtra("bookingId", -1);
        if (bookingId > 0) {
            loadTicket(bookingId);
        }
    }

    private void loadTicket(long id) {
        ApiService api = ApiServerClient.get(this).create(ApiService.class);
        api.getTicketDetail(id).enqueue(new Callback<TicketDetailDto>() {
            @Override
            public void onResponse(Call<TicketDetailDto> call, Response<TicketDetailDto> response) {
                if (!response.isSuccessful() || response.body() == null) return;

                TicketDetailDto t = response.body();

                tvMovie.setText(t.movieTitle);
                tvSeats.setText("Ghế: " + t.seatCodesCsv);
                tvRoom.setText("Phòng: " + t.room);
                tvTime.setText("Giờ chiếu: " + t.startAt);
                tvStatus.setText("Trạng thái: " + t.status);
                tvTotal.setText("Tổng tiền: " + Math.round(t.totalPrice) + "đ");

                Bitmap qrBitmap = QRUtil.generate(t.qrContent);
                imgQR.setImageBitmap(qrBitmap);
            }

            @Override
            public void onFailure(Call<TicketDetailDto> call, Throwable t) {
                // có thể Toast lỗi nếu muốn
            }
        });
    }
}
