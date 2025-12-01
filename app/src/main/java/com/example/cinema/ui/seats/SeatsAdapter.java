package com.example.cinema.ui.seats;

import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cinema.R;
import com.example.cinema.model.SeatDTO;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class SeatsAdapter extends RecyclerView.Adapter<SeatsAdapter.Holder> {

    /** Trả ra tập mã ghế đang chọn mỗi lần toggle */
    public interface OnToggle { void onToggle(Set<String> selectedCodes); }

    private final List<SeatDTO> data = new ArrayList<>();
    private final Set<String> selected = new LinkedHashSet<>();
    private final OnToggle cb;

    public SeatsAdapter(OnToggle cb){ this.cb = cb; }

    /** Nạp danh sách ghế mới, reset lựa chọn */
    public void submit(List<SeatDTO> list){
        data.clear();
        if (list != null) data.addAll(list);
        selected.clear();
        notifyDataSetChanged();
        if (cb != null) cb.onToggle(Collections.unmodifiableSet(selected));
    }

    /** Lấy danh sách mã ghế đang chọn */
    public Set<String> getSelectedCodes(){
        return Collections.unmodifiableSet(selected);
    }

    @NonNull @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup p, int v) {
        View view = LayoutInflater.from(p.getContext()).inflate(R.layout.item_seat, p, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int pos){
        SeatDTO s = data.get(pos);
        h.tv.setText(s.code);

        // VIP -> chữ đậm cho dễ phân biệt
        h.tv.setTypeface(s.isVip ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);

        boolean isSelected = selected.contains(s.code);

        // Chọn background theo trạng thái (ưu tiên: taken -> selected -> vip/normal)
        int bgRes;
        int textColor = android.R.color.black;

        if (s.taken) {
            bgRes = R.drawable.bg_seat_taken;
            textColor = android.R.color.white;
        } else if (isSelected) {
            // Dùng chung bg_seat_selected (khỏi phải có bg_seat_vip_selected)
            bgRes = R.drawable.bg_seat_selected;
            textColor = android.R.color.white;
        } else {
            bgRes = s.isVip ? R.drawable.bg_seat_vip_normal : R.drawable.bg_seat_normal;
        }

        h.tv.setBackground(ContextCompat.getDrawable(h.tv.getContext(), bgRes));
        h.tv.setTextColor(ContextCompat.getColor(h.tv.getContext(), textColor));

        h.itemView.setOnClickListener(v -> {
            if (s.taken) return; // ghế đã đặt/khóa thì không cho chọn
            if (isSelected) selected.remove(s.code); else selected.add(s.code);
            notifyItemChanged(pos);
            if (cb != null) cb.onToggle(Collections.unmodifiableSet(selected));
        });
    }

    @Override public int getItemCount(){ return data.size(); }

    static class Holder extends RecyclerView.ViewHolder {
        TextView tv;
        Holder(View v){ super(v); tv = v.findViewById(R.id.tvCode); }
    }
}
