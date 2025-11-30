package com.example.cinema;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cinema.data.BookingDto;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Adapter hiển thị danh sách vé/đơn đặt của người dùng */
public class TicketsAdapter extends RecyclerView.Adapter<TicketsAdapter.Holder> {

    public interface OnClick { void onTicket(BookingDto b); }

    private final List<BookingDto> data = new ArrayList<>();
    private final OnClick onClick;

    public TicketsAdapter(OnClick onClick) { this.onClick = onClick; }

    public void submit(List<BookingDto> list) {
        data.clear();
        if (list != null) data.addAll(list);
        notifyDataSetChanged();
    }

    @Override public long getItemId(int position) {
        // nếu server trả id > 0 thì dùng để ổn định item; nếu không có thì fall back
        long id = (position >=0 && position < data.size()) ? data.get(position).id : RecyclerView.NO_ID;
        return id > 0 ? id : position;
    }

    @NonNull @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_ticket, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int i) {
        BookingDto b = data.get(i);

        // Tiêu đề: phòng chiếu
        h.setText(R.id.tvTitle, b.room != null ? ("Phòng " + b.room) : "Phòng ?");

        // Thông tin suất + tổng tiền
        String start = b.startAt != null ? b.startAt : "?";
        String tong = vnd(b.totalPrice);
        h.setText(R.id.tvInfo, "Suất: " + start + " • Tổng: " + tong);

        // Ghế (nếu layout có tvSeats)
        h.setTextIfExist(R.id.tvSeats, "Ghế: " + safe(b.seatCodesCsv));

        // Trạng thái
        h.setText(R.id.tvStatus, safe(b.status));

        // Nếu layout có thêm tvTotal thì set luôn
        h.setTextIfExist(R.id.tvTotal, tong);

        if (onClick != null) {
            h.itemView.setOnClickListener(v -> onClick.onTicket(b));
        }
    }

    @Override
    public int getItemCount() { return data.size(); }

    // ---------------- Holder ----------------
    static class Holder extends RecyclerView.ViewHolder {
        Holder(@NonNull View v) { super(v); }

        void setText(@IdRes int id, String text) {
            TextView tv = itemView.findViewById(id);
            if (tv != null) tv.setText(text);
        }
        void setTextIfExist(@IdRes int id, String text) {
            View v = itemView.findViewById(id);
            if (v instanceof TextView) ((TextView) v).setText(text);
        }
    }

    // ---------------- Helpers ----------------
    private static String safe(String s) { return s == null ? "" : s; }
    private static String vnd(double value) {
        NumberFormat nf = NumberFormat.getInstance(new Locale("vi","VN"));
        return nf.format(Math.round(value)) + " đ";
    }
}
