package com.example.cinema.data;

import com.example.cinema.model.*;

import java.text.SimpleDateFormat;
import java.util.*;

public class SeatStore {
    // Giữ trạng thái ghế/đơn tạm ở bộ nhớ (demo)
    public static final SeatStore I = new SeatStore();

    private final Map<String, Set<String>> takenByShowtime = new HashMap<>();
    private final List<Order> orders = new ArrayList<>();

    public Showtime buildShowtimeForMovie(Movie m) {
        Showtime s = new Showtime();
        s.movieId = m.id;
        s.date = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        s.time = "19:00";
        s.id = m.id + "_" + s.date + "_" + s.time;
        return s;
    }

    public List<Seat> seats(Showtime s) {
        List<Seat> list = new ArrayList<>();
        Set<String> taken = takenByShowtime.getOrDefault(s.id, new HashSet<>());
        for (int r=0;r<s.rows;r++) {
            char rowChar = (char)('A'+r);
            boolean vip = r < s.vipRows;
            for (int c=1;c<=s.cols;c++) {
                Seat seat = new Seat();
                seat.code = rowChar + String.valueOf(c);
                seat.vip = vip;
                seat.taken = taken.contains(seat.code);
                list.add(seat);
            }
        }
        return list;
    }

    public void markTaken(Showtime s, List<String> seatCodes) {
        Set<String> set = takenByShowtime.computeIfAbsent(s.id, k -> new HashSet<>());
        set.addAll(seatCodes);
    }

    public void addOrder(Order o) { orders.add(o); }
    public List<Order> getOrders() { return orders; }
}
