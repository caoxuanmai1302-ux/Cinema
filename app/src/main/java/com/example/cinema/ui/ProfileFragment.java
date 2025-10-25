package com.example.cinema.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.cinema.MainActivity;
import com.example.cinema.R;
import com.example.cinema.ui.admin.AdminActivity;
import com.example.cinema.util.Session;

public class ProfileFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_profile, container, false);

        TextView tv = v.findViewById(R.id.tvName);
        Button btnAdmin = v.findViewById(R.id.btnAdmin);
        Button btnLogout = v.findViewById(R.id.btnLogout);

        // Dùng instance Session (vì các method là non-static)
        Session session = new Session(requireContext());

        tv.setText(getString(R.string.hello_name, session.name()));

        // Chỉ hiện nút Admin khi role là ADMIN
        boolean isAdmin = "ADMIN".equalsIgnoreCase(session.role());
        btnAdmin.setVisibility(isAdmin ? View.VISIBLE : View.GONE);

        btnAdmin.setOnClickListener(x ->
                startActivity(new Intent(requireContext(), AdminActivity.class)));

        btnLogout.setOnClickListener(x -> {
            session.clear();
            startActivity(new Intent(requireContext(), MainActivity.class));
            requireActivity().finish();
        });

        return v;
    }
}
