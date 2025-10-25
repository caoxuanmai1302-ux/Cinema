package com.example.cinema;

import android.os.Bundle;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.cinema.core.Session;
import com.example.cinema.data.*;
import com.example.cinema.net.ApiClient;
import com.example.cinema.net.ApiService;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SeatActivity extends AppCompatActivity {
    private GridLayout gridSeats;
    private TextView tvTotal, tvShowtimeInfo;
    private Button btnBook;
    private Session session;
    private long showtimeId;
    private List<String> selectedSeats = new ArrayList<>();
    private double basePrice;
    private int vipSurcharge = 15000;
    private List<SeatCell> allSeats;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seat);

        session = new Session(this);
        showtimeId = getIntent().getLongExtra("showtimeId", -1);
        gridSeats = findViewById(R.id.gridSeats);
        tvTotal = findViewById(R.id.tvTotal);
        tvShowtimeInfo = findViewById(R.id.tvShowtimeInfo);
        btnBook = findViewById(R.id.btnBook);

        btnBook.setOnClickListener(v -> createBooking());

        loadShowtimeInfo();
        loadSeats();
    }

    private void loadShowtimeInfo() {
        ApiService api = ApiClient.getClient().create(ApiService.class);
        api.getShowtimeDetail(showtimeId).enqueue(new Callback<ShowtimeDto>() {
            @Override
            public void onResponse(Call<ShowtimeDto> call, Response<ShowtimeDto> response) {
                if (response.isSuccessful()) {
                    ShowtimeDto st = response.body();
                    basePrice = st.price;
                    tvShowtimeInfo.setText("Phim: " + st.movieTitle + " | Phòng: " + st.auditoriumName + " | Giá: " + MoneyJava.formatVND(basePrice));
                } else {
                    Toast.makeText(SeatActivity.this, "Lỗi tải info", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ShowtimeDto> call, Throwable t) {
                Toast.makeText(SeatActivity.this, "Lỗi mạng", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadSeats() {
        ApiService api = ApiClient.getClient().create(ApiService.class);
        api.getSeats(showtimeId).enqueue(new Callback<SeatsResp>() {
            @Override
            public void onResponse(Call<SeatsResp> call, Response<SeatsResp> response) {
                if (response.isSuccessful()) {
                    SeatsResp resp = response.body();
                    allSeats = resp.seats;
                    renderSeats(resp);
                } else {
                    Toast.makeText(SeatActivity.this, "Lỗi tải ghế", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<SeatsResp> call, Throwable t) {
                Toast.makeText(SeatActivity.this, "Lỗi mạng", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void renderSeats(SeatsResp resp) {
        gridSeats.removeAllViews();
        gridSeats.setColumnCount(resp.cols);
        for (int r = 0; r < resp.rows; r++) {
            for (int c = 0; c < resp.cols; c++) {
                Button btn = new Button(this);
                String code = (char)('A' + r) + String.valueOf(c + 1);
                btn.setText(code);
                boolean isVip = allSeats.stream().anyMatch(s -> s.code.equals(code) && s.isVip);
                boolean isTaken = resp.taken.contains(code);
                if (isTaken) {
                    btn.setEnabled(false);
                    btn.setBackgroundColor(getResources().getColor(R.color.taken_seat));
                } else {
                    if (isVip) {
                        btn.setTypeface(null, android.graphics.Typeface.BOLD);
                        btn.setTextColor(getResources().getColor(R.color.vip_seat));
                    }
                    btn.setOnClickListener(v -> toggleSeat(code, isVip));
                }
                gridSeats.addView(btn);
            }
        }
    }

    private void toggleSeat(String code, boolean isVip) {
        if (selectedSeats.contains(code)) {
            selectedSeats.remove(code);
        } else {
            selectedSeats.add(code);
        }
        updateTotal();
    }

    private void updateTotal() {
        int vipCount = 0;
        for (String code : selectedSeats) {
            boolean isVip = allSeats.stream().anyMatch(s -> s.code.equals(code) && s.isVip);
            if (isVip) vipCount++;
        }
        double total = (selectedSeats.size() * basePrice) + (vipCount * vipSurcharge);
        tvTotal.setText("Tổng: " + MoneyJava.formatVND(total) + " (VIP: " + vipCount + ")");
    }

    private void createBooking() {
        if (selectedSeats.isEmpty()) {
            Toast.makeText(this, "Chọn ghế", Toast.LENGTH_SHORT).show();
            return;
        }

        BookingCreate req = new BookingCreate();
        req.showtimeId = showtimeId;
        req.seatCodes = selectedSeats;

        ApiService api = ApiClient.getClient().create(ApiService.class);
        api.createBooking("Bearer " + session.getToken(), req).enqueue(new Callback<BookingCreated>() {
            @Override
            public void onResponse(Call<BookingCreated> call, Response<BookingCreated> response) {
                if (response.isSuccessful()) {
                    long bookingId = response.body().booking.id;
                    payBooking(bookingId);
                } else {
                    Toast.makeText(SeatActivity.this, "Lỗi tạo đơn", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<BookingCreated> call, Throwable t) {
                Toast.makeText(SeatActivity.this, "Lỗi mạng", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void payBooking(long bookingId) {
        ApiService api = ApiClient.getClient().create(ApiService.class);
        api.payBooking("Bearer " + session.getToken(), bookingId).enqueue(new Callback<GenericResp>() {
            @Override
            public void onResponse(Call<GenericResp> call, Response<GenericResp> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(SeatActivity.this, "Thanh toán thành công", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(SeatActivity.this, "Thanh toán thất bại", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<GenericResp> call, Throwable t) {
                Toast.makeText(SeatActivity.this, "Lỗi mạng", Toast.LENGTH_SHORT).show();
            }
        });
    }
}