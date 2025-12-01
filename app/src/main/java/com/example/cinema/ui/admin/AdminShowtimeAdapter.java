package com.example.cinema.ui.admin;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cinema.R;
import com.example.cinema.model.AdminModels.ShowtimeAdminDTO;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AdminShowtimeAdapter extends ListAdapter<ShowtimeAdminDTO, AdminShowtimeAdapter.VH> {

    public AdminShowtimeAdapter() { super(DIFF); }

    public ShowtimeAdminDTO getItemAt(int pos){ return getItem(pos); }

    public void prepend(ShowtimeAdminDTO it){
        List<ShowtimeAdminDTO> cur = new ArrayList<>(getCurrentList());
        cur.add(0, it);
        submitList(cur);
    }

    public void removeAt(int pos){
        if (pos < 0 || pos >= getItemCount()) return;
        List<ShowtimeAdminDTO> cur = new ArrayList<>(getCurrentList());
        cur.remove(pos);
        submitList(cur);
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int vType) {
        View v = LayoutInflater.from(p.getContext()).inflate(R.layout.row_admin_showtime, p, false);
        return new VH(v);
    }

    @Override public void onBindViewHolder(@NonNull VH h, int i) {
        ShowtimeAdminDTO s = getItem(i);
        String title = "#" + s.id + " • " + (s.title != null ? s.title : "Movie " + s.movieId)
                + (s.room != null ? " (" + s.room + ")" : "");
        String when  = s.startAt != null ? s.startAt : "";
        String price = NumberFormat.getInstance(new Locale("vi","VN")).format(s.price) + " đ" +
                (s.locked ? " • [LOCKED]" : "");
        h.tvTitle.setText(title);
        h.tvSub.setText((when.isEmpty() ? "" : when + " • ") + price);
    }

    static final DiffUtil.ItemCallback<ShowtimeAdminDTO> DIFF =
            new DiffUtil.ItemCallback<ShowtimeAdminDTO>() {
                @Override public boolean areItemsTheSame(@NonNull ShowtimeAdminDTO o, @NonNull ShowtimeAdminDTO n) {
                    return o.id == n.id;
                }
                @Override public boolean areContentsTheSame(@NonNull ShowtimeAdminDTO o, @NonNull ShowtimeAdminDTO n) {
                    return o.id==n.id && o.movieId==n.movieId &&
                            eq(o.title,n.title) && eq(o.room,n.room) &&
                            eq(o.startAt,n.startAt) && o.price==n.price && o.locked==n.locked;
                }
                private boolean eq(Object a, Object b){ return a==b || (a!=null && a.equals(b)); }
            };

    static class VH extends RecyclerView.ViewHolder {
        TextView tvTitle, tvSub;
        VH(@NonNull View v) {
            super(v);
            tvTitle = v.findViewById(R.id.tvTitle);
            tvSub   = v.findViewById(R.id.tvSub);
        }
    }
}
