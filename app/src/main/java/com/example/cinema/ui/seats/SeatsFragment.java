package com.example.cinema.ui.seats;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cinema.R;
import com.example.cinema.api.ApiServerClient;
import com.example.cinema.api.ApiService;
import com.example.cinema.model.CreateBookingModels.CreateBookingRequest;
import com.example.cinema.model.CreateBookingModels.CreateBookingResponse;
import com.example.cinema.model.SeatDTO;
import com.example.cinema.ui.auth.LoginActivity;
import com.example.cinema.util.Session;

import java.util.*;
import retrofit2.*;

public class SeatsFragment extends Fragment {

    private long showtimeId;
    private String startAt, room;

    private final List<SeatDTO> current = new ArrayList<>();
    private SeatsAdapter ad;

    private View btnCheckout;
    private TextView tvSummary;

    private final ActivityResultLauncher<Intent> loginLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), res -> {
                if (res.getResultCode() == Activity.RESULT_OK && isAdded()) {
                    View root = getView();
                    if (root != null) createBooking(root);
                }
            });

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup c, @Nullable Bundle b) {
        View v = inf.inflate(R.layout.fragment_seats, c, false);

        Bundle args = getArguments() != null ? getArguments() : new Bundle();
        showtimeId = args.getLong("showtimeId", 0L);
        startAt    = args.getString("startAt", "");
        room       = args.getString("room", "");

        TextView tvInfo = v.findViewById(R.id.tvInfo);
        tvInfo.setText(room + " • " + startAt);

        tvSummary   = v.findViewById(R.id.tvSummary);
        btnCheckout = v.findViewById(R.id.btnCheckout);
        btnCheckout.setEnabled(false);

        RecyclerView rv = v.findViewById(R.id.rvSeats);
        rv.setLayoutManager(new GridLayoutManager(getContext(), 10));
        ad = new SeatsAdapter(selectedCodes -> renderSummary(getView()));
        rv.setAdapter(ad);

        btnCheckout.setOnClickListener(x -> {
            String token = new Session(requireContext()).token();
            if (token == null || token.isEmpty()) {
                Intent i = new Intent(getContext(), LoginActivity.class);
                loginLauncher.launch(i);
            } else {
                createBooking(v);
            }
        });



        load();
        return v;
    }

    private void load() {
        if (!isAdded()) return;
        ApiService api = ApiServerClient.get(requireContext()).create(ApiService.class);
        api.seats(showtimeId).enqueue(new Callback<List<SeatDTO>>() {
            @Override public void onResponse(Call<List<SeatDTO>> call, Response<List<SeatDTO>> res) {
                if (!isAdded()) return;
                if (res.isSuccessful() && res.body() != null) {
                    current.clear();
                    current.addAll(res.body());
                    ad.submit(current);
                    renderSummary(getView());
                } else {
                    Toast.makeText(getContext(), "Không tải được ghế ("+res.code()+")", Toast.LENGTH_SHORT).show();
                }
            }
            @Override public void onFailure(Call<List<SeatDTO>> call, Throwable t) {
                if (!isAdded()) return;
                Toast.makeText(getContext(), t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void renderSummary(@Nullable View v) {
        if (v == null) return;
        int count = ad.getSelectedCodes().size();
        tvSummary.setText("Đã chọn: " + count + " ghế");
        btnCheckout.setEnabled(count > 0);
    }

    private void createBooking(View v) {
        Set<String> chosen = ad.getSelectedCodes();
        if (chosen.isEmpty()) {
            Toast.makeText(getContext(), "Chọn ít nhất 1 ghế", Toast.LENGTH_SHORT).show();
            return;
        }

        ApiService api = ApiServerClient.get(requireContext()).create(ApiService.class);
        CreateBookingRequest req = new CreateBookingRequest();
        req.showtimeId = showtimeId;
        req.seatCodes  = new ArrayList<>(chosen);
        req.promoCode  = null;

        api.createBooking(req).enqueue(new Callback<CreateBookingResponse>() {
            @Override public void onResponse(Call<CreateBookingResponse> call, Response<CreateBookingResponse> res) {
                if (!isAdded()) return;
                if (res.isSuccessful() && res.body() != null) {
                    Bundle args = new Bundle();
                    // ✅ CHUẨN HÓA: dùng "booking_id" (tránh rơi về 0 ở màn Checkout)
                    args.putLong("booking_id", res.body().id);
                    args.putDouble("total", res.body().totalPrice);
                    Navigation.findNavController(v).navigate(R.id.action_seats_to_checkout, args);
                } else if (res.code() == 401) {
                    Intent i = new Intent(getContext(), LoginActivity.class);
                    loginLauncher.launch(i);
                } else if (res.code() == 409) {
                    Toast.makeText(getContext(), "Có ghế đã bị đặt, tải lại!", Toast.LENGTH_LONG).show();
                    load();
                } else {
                    Toast.makeText(getContext(), "Tạo đơn lỗi " + res.code(), Toast.LENGTH_LONG).show();
                }
            }
            @Override public void onFailure(Call<CreateBookingResponse> call, Throwable t) {
                if (!isAdded()) return;
                Toast.makeText(getContext(), t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
