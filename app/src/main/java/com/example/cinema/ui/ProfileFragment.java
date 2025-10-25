package com.example.cinema.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import com.example.cinema.R;
import com.example.cinema.TicketsAdapter;
import com.example.cinema.core.Session;
import com.example.cinema.data.BookingDto;
import com.example.cinema.net.ApiClient;
import com.example.cinema.net.ApiService;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileFragment extends Fragment {
    private TextView tvWelcome;
    private Button btnAdmin, btnLogout;
    private Session session;

    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_profile, container, false);
        tvWelcome = root.findViewById(R.id.tvWelcome);
        btnAdmin = root.findViewById(R.id.btnAdmin);
        btnLogout = root.findViewById(R.id.btnLogout);

        session = new Session(getContext());
        tvWelcome.setText("Xin chào " + session.getName());

        btnAdmin.setOnClickListener(v -> {
            if ("ADMIN".equals(session.getRole())) {
                Toast.makeText(getContext(), "Admin mode", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getContext(), "Không có quyền", Toast.LENGTH_SHORT).show();
            }
        });

        btnLogout.setOnClickListener(v -> {
            session.clear();
            startActivity(new