package com.example.cinema;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cinema.api.ApiServerClient;
import com.example.cinema.api.ApiService;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PaymentActivity extends AppCompatActivity {
    TextView tvStatus;
    Button btnCreateBooking, btnVnpay, btnMomo;
    Long currentBookingId = null;
    Handler handler = new Handler();

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        tvStatus = findViewById(R.id.tvStatus);
        btnCreateBooking = findViewById(R.id.btnCreateBooking);
        btnVnpay = findViewById(R.id.btnVnpay);
        btnMomo  = findViewById(R.id.btnMomo);

        btnCreateBooking.setOnClickListener(v -> createBooking());
        btnVnpay.setOnClickListener(v -> openGateway("vnpay"));
        btnMomo.setOnClickListener(v -> openGateway("momo"));
    }

    void setStatus(String s){ tvStatus.setText(s); }

    // Tạo booking kiểu Map để KHỚP SeatsFragment hiện có
    void createBooking(){
        ApiService api = ApiServerClient.get(this).create(ApiService.class);
        Map<String,Object> body = new HashMap<>();
        // TODO: truyền showtimeId + seatCodes thật từ SeatsFragment qua Intent/Bundle
        body.put("showtimeId", 10030L);
        body.put("seatCodes", Arrays.asList("B9"));

        api.createBooking(body).enqueue(new Callback<Map<String,Object>>() {
            @Override public void onResponse(Call<Map<String,Object>> call, Response<Map<String,Object>> res) {
                if(!res.isSuccessful() || res.body()==null){
                    setStatus("Create booking failed");
                    return;
                }
                Object idObj = res.body().get("id");
                long id = (idObj instanceof Number) ? ((Number) idObj).longValue()
                        : Long.parseLong(String.valueOf(idObj));
                currentBookingId = id;
                setStatus("Booking PENDING id=" + id);
            }
            @Override public void onFailure(Call<Map<String,Object>> call, Throwable t) {
                setStatus(t.getMessage());
            }
        });
    }

    void openGateway(String gw){
        if(currentBookingId == null){ setStatus("Hãy tạo booking trước"); return; }
        ApiService api = ApiServerClient.get(this).create(ApiService.class);
        Map<String,Object> body = new HashMap<>();
        body.put("bookingId", currentBookingId);

        Callback<Map<String,Object>> cb = new Callback<Map<String,Object>>() {
            @Override public void onResponse(Call<Map<String,Object>> call, Response<Map<String,Object>> res) {
                if(!res.isSuccessful() || res.body()==null){
                    setStatus(gw + " create failed");
                    return;
                }
                String payUrl = String.valueOf(res.body().get("payUrl"));
                if (payUrl == null || "null".equals(payUrl)) {
                    setStatus("Không có payUrl");
                    return;
                }
                // mở trình duyệt mặc định (không cần androidx.browser)
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(payUrl)));
                // nếu PAY_MOCK=1: backend sẽ tự set PAID ~3s -> poll để cập nhật UI
                startPolling();
            }
            @Override public void onFailure(Call<Map<String,Object>> call, Throwable t) {
                setStatus(t.getMessage());
            }
        };

        if ("vnpay".equals(gw)) api.vnpayCreate(body).enqueue(cb);
        else api.momoCreate(body).enqueue(cb);
    }

    void startPolling(){ handler.postDelayed(pollRunnable, 3000); }

    final Runnable pollRunnable = new Runnable() {
        @Override public void run() {
            if(currentBookingId==null) return;
            ApiService api = ApiServerClient.get(PaymentActivity.this).create(ApiService.class);
            api.getBooking(currentBookingId).enqueue(new Callback<Map<String,Object>>() {
                @Override public void onResponse(Call<Map<String,Object>> call, Response<Map<String,Object>> res) {
                    if(res.isSuccessful() && res.body()!=null){
                        String status = String.valueOf(res.body().get("status"));
                        setStatus("Booking " + currentBookingId + " => " + status);
                        if(!"PAID".equals(status) && !"CANCELED".equals(status)){
                            handler.postDelayed(pollRunnable, 3000);
                        }
                    } else {
                        handler.postDelayed(pollRunnable, 3000);
                    }
                }
                @Override public void onFailure(Call<Map<String,Object>> call, Throwable t) {
                    handler.postDelayed(pollRunnable, 3000);
                }
            });
        }
    };
}
