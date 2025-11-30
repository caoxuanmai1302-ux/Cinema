package com.example.cinema;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cinema.ui.seats.SeatsFragment;

public class SeatsActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seats_host);

        if (savedInstanceState == null) {
            long showtimeId = getIntent().getLongExtra("showtimeId", -1);
            String startAt = getIntent().getStringExtra("startAt");
            String room = getIntent().getStringExtra("room");

            Bundle args = new Bundle();
            args.putLong("showtimeId", showtimeId);
            args.putString("startAt", startAt);
            args.putString("room", room);

            SeatsFragment f = new SeatsFragment();
            f.setArguments(args);

            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.container, f)
                    .commit();
        }
    }
}
