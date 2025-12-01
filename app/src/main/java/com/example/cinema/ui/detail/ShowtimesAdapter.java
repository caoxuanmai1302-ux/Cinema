package com.example.cinema.ui.detail;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cinema.R;
import com.example.cinema.model.ShowtimeDTO;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/** Adapter hiển thị suất chiếu cho màn MovieDetail (client). */
public class ShowtimesAdapter extends ListAdapter<ShowtimeDTO, ShowtimesAdapter.VH> {

    public interface OnClick { void onClick(ShowtimeDTO s); }

    private final OnClick onClick;

    public ShowtimesAdapter(OnClick onClick) {
        super(DIFF);
        this.onClick = onClick;
    }

    // Cho MovieDetailFragment gọi như hiện tại: ad.submit(list)
    public void submit(List<ShowtimeDTO> list) { submitList(list); }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int vType) {
        // Dùng item_showtime với 3 TextView: tvTop, tvMid, tvBottom
        View v = LayoutInflater.from(p.getContext()).inflate(R.layout.item_showtime, p, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int i) {
        ShowtimeDTO s = getItem(i);

        // Top: "Suất #id"
        h.tvTop.setText("Suất #" + s.id);

        // Mid: thời gian + phòng (nếu có)
        String time = safe(read(s, "startAt"));
        String room = safe(read(s, "room"));
        String mid = room.isEmpty() ? time : (time.isEmpty() ? room : time + " • " + room);
        h.tvMid.setText(mid);

        // Bottom: giá (nếu có)
        String priceStr = safe(read(s, "price"));
        if (!priceStr.isEmpty()) {
            try {
                double price = Double.parseDouble(priceStr);
                priceStr = NumberFormat.getInstance(new Locale("vi", "VN")).format(price) + " đ";
            } catch (Throwable ignored) {}
        }
        h.tvBottom.setText(priceStr);

        h.itemView.setOnClickListener(v -> {
            if (onClick != null) onClick.onClick(s);
        });
    }

    static final DiffUtil.ItemCallback<ShowtimeDTO> DIFF = new DiffUtil.ItemCallback<ShowtimeDTO>() {
        @Override public boolean areItemsTheSame(@NonNull ShowtimeDTO o, @NonNull ShowtimeDTO n) { return o.id == n.id; }
        @Override public boolean areContentsTheSame(@NonNull ShowtimeDTO o, @NonNull ShowtimeDTO n) {
            // So sánh tối thiểu (tránh thiếu field giữa các dự án)
            return o.id == n.id && o.movieId == n.movieId;
        }
    };

    static class VH extends RecyclerView.ViewHolder {
        TextView tvTop, tvMid, tvBottom;
        VH(@NonNull View v) {
            super(v);
            tvTop = v.findViewById(R.id.tvTop);
            tvMid = v.findViewById(R.id.tvMid);
            tvBottom = v.findViewById(R.id.tvBottom);
        }
    }

    private static String safe(Object s){ return s==null ? "" : String.valueOf(s); }

    /** Đọc field bằng reflection để không phụ thuộc tên biến chính xác trong DTO */
    private static String read(Object obj, String field) {
        try {
            Object v = obj.getClass().getField(field).get(obj);
            return v == null ? "" : String.valueOf(v);
        } catch (Throwable ignored) { return ""; }
    }
}
