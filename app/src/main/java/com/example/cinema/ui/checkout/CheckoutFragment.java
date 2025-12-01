package com.example.cinema.ui.checkout;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.cinema.R;
import com.example.cinema.api.ApiServerClient;
import com.example.cinema.api.ApiService;
import com.example.cinema.model.CreateBookingModels.PayResponse;

import java.text.NumberFormat;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CheckoutFragment extends Fragment {

    private static final String ARG_BOOKING_ID = "booking_id";
    private static final String ARG_TOTAL      = "total";

    public static CheckoutFragment newInstance(long bookingId, double total) {
        CheckoutFragment f = new CheckoutFragment();
        Bundle b = new Bundle();
        b.putLong(ARG_BOOKING_ID, bookingId);
        b.putDouble(ARG_TOTAL, total);
        f.setArguments(b);
        return f;
    }

    private long bookingId;
    private double total;

    private TextView tvBill;
    private Button btnPay;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_checkout, container, false);

        tvBill = v.findViewById(R.id.tvBill);
        btnPay = v.findViewById(R.id.btnPay);

        if (getArguments() != null) {
            bookingId = getArguments().getLong(ARG_BOOKING_ID, 0L);
            // ✅ Fallback nếu màn trước truyền "bookingId"
            if (bookingId == 0L) {
                bookingId = getArguments().getLong("bookingId", 0L);
            }
            total = getArguments().getDouble(ARG_TOTAL, 0d);
        }

        tvBill.setText("Mã đơn #" + bookingId + " • Tổng: " + vnd(total));

        // Nếu vẫn chưa có bookingId hợp lệ -> chặn thanh toán
        if (bookingId == 0L) {
            btnPay.setEnabled(false);
            Toast.makeText(requireContext(),
                    "Không tìm thấy mã đơn hợp lệ (bookingId=0). Vui lòng tạo đơn lại.",
                    Toast.LENGTH_LONG).show();
        }

        btnPay.setOnClickListener(x -> pay());
        return v;
    }

    private void pay() {
        if (!isAdded()) return;
        if (bookingId == 0L) {
            Toast.makeText(getContext(), "bookingId=0 — vui lòng tạo đơn lại.", Toast.LENGTH_LONG).show();
            return;
        }
        btnPay.setEnabled(false);

        ApiService api = ApiServerClient.get(requireContext()).create(ApiService.class);
        api.pay(bookingId).enqueue(new Callback<PayResponse>() {
            @Override public void onResponse(@NonNull Call<PayResponse> call,
                                             @NonNull Response<PayResponse> res) {
                if (!isAdded()) return;
                btnPay.setEnabled(true);

                if (res.isSuccessful() && res.body() != null) {
                    Toast.makeText(getContext(), "Đã thanh toán!", Toast.LENGTH_SHORT).show();
                    requireActivity().getOnBackPressedDispatcher().onBackPressed();
                } else {
                    Toast.makeText(getContext(), "Thanh toán lỗi " + res.code(), Toast.LENGTH_LONG).show();
                }
            }
            @Override public void onFailure(@NonNull Call<PayResponse> call, @NonNull Throwable t) {
                if (!isAdded()) return;
                btnPay.setEnabled(true);
                Toast.makeText(getContext(), t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private static String vnd(double value) {
        NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
        return nf.format(Math.round(value)) + " đ";
    }
}
