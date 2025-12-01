package com.example.cinema.ui.showtime;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.cinema.R;

public class ShowtimeFragment extends Fragment {

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup c, @Nullable Bundle b) {
        View v = inf.inflate(R.layout.fragment_showtime, c, false);
        TextView tv = v.findViewById(R.id.tvInfo);

        Bundle in = getArguments() != null ? getArguments() : new Bundle();

        // === Chuẩn hoá tham số ===
        // 1) showtimeId (ưu tiên lấy long; nếu bạn truyền "showId" dạng String thì parse sang long)
        long showtimeId = 0L;
        if (in.containsKey("showtimeId")) {
            showtimeId = in.getLong("showtimeId", 0L);
        } else if (in.containsKey("showId")) {
            try { showtimeId = Long.parseLong(in.getString("showId", "0")); } catch (Exception ignored) {}
        }

        // 2) startAt: nếu có 'startAt' dùng luôn; nếu chỉ có 'date' + 'time' thì ghép lại
        String startAt = in.getString("startAt", "");
        if (startAt.isEmpty()) {
            String date = in.getString("date", "");
            String time = in.getString("time", "");
            startAt = (date + " " + time).trim();
        }

        // 3) room
        String room = in.getString("room", "");

        // Hiển thị info (tuỳ UI)
        // ...
// Hiển thị info
        if (tv != null) {
            String label = "Suất: " + (room.isEmpty() ? "(phòng ?)" : room)
                    + " • " + (startAt.isEmpty() ? "(thời gian ?)" : startAt)
                    + " • #" + showtimeId;
            tv.setText(label);
        }

        final long   finalShowtimeId = showtimeId;
        final String finalStartAt    = startAt;
        final String finalRoom       = room;
        final View   root            = v;

        View btn = v.findViewById(R.id.btnChooseSeats);
        if (btn != null) {
            btn.setOnClickListener(view -> {
                Bundle out = new Bundle();
                out.putLong("showtimeId", finalShowtimeId);
                out.putString("startAt",  finalStartAt);
                out.putString("room",     finalRoom);
                Navigation.findNavController(view)
                        .navigate(R.id.action_showtime_to_seats, out);
            });
        } else {
            root.post(() -> {
                Bundle out = new Bundle();
                out.putLong("showtimeId", finalShowtimeId);
                out.putString("startAt",  finalStartAt);
                out.putString("room",     finalRoom);
                Navigation.findNavController(root)
                        .navigate(R.id.action_showtime_to_seats, out);
            });
        }


        return v;
    }
}
