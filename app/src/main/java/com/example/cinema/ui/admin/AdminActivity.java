package com.example.cinema.ui.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.cinema.R;
import com.example.cinema.api.ApiServerClient;
import com.example.cinema.api.ApiService;
import com.example.cinema.model.AdminModels.ShowtimeAdminCreate;
import com.example.cinema.model.AdminModels.ShowtimeAdminDTO;
import com.example.cinema.util.Session;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminActivity extends AppCompatActivity {

    private SwipeRefreshLayout swipe;
    private RecyclerView rv;
    private View emptyBox;
    private AdminShowtimeAdapter ad;
    private ApiService api;

    private ShowtimeAdminDTO pending;
    private int pendingPos = -1;

    @Nullable private Integer currentMovieId = null;

    @Override protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        // Chặn non-admin
        Session s = new Session(this);
        if (!"ADMIN".equalsIgnoreCase(s.role())) {
            Toast.makeText(this, "Bạn không có quyền truy cập", Toast.LENGTH_LONG).show();
            finish(); return;
        }

        api = ApiServerClient.get(this).create(ApiService.class);

        swipe = findViewById(R.id.swipe);
        rv = findViewById(R.id.rvShowtimes);
        emptyBox = findViewById(R.id.emptyBox);

        rv.setLayoutManager(new LinearLayoutManager(this));
        ad = new AdminShowtimeAdapter();
        rv.setAdapter(ad);

        swipe.setOnRefreshListener(this::loadData);

        // Vuốt trái/phải để khoá/mở khoá
        ItemTouchHelper helper = new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0,
                ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override public boolean onMove(RecyclerView r, RecyclerView.ViewHolder v, RecyclerView.ViewHolder t){ return false; }
            @Override public void onSwiped(RecyclerView.ViewHolder vh, int dir) {
                int pos = vh.getBindingAdapterPosition();
                if (pos == RecyclerView.NO_POSITION) return;
                pending = ad.getItemAt(pos);
                pendingPos = pos;

                ad.removeAt(pos); updateEmpty();

                Snackbar.make(rv, "Đã đánh dấu khoá suất chiếu #" + pending.id, Snackbar.LENGTH_LONG)
                        .setAction("HOÀN TÁC", v -> {
                            // Gọi mở khoá nếu người dùng bấm HOÀN TÁC
                            api.adminLockShowtime(pending.id, false).enqueue(new Callback<Map<String, Object>>() {
                                @Override public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> res) {
                                    undoRemove();
                                }
                                @Override public void onFailure(Call<Map<String, Object>> call, Throwable t) { undoRemove(); }
                            });
                        })
                        .addCallback(new Snackbar.Callback() {
                            @Override public void onDismissed(Snackbar bar, int event) {
                                if (event != Snackbar.Callback.DISMISS_EVENT_ACTION) {
                                    doLock(true);
                                }
                            }
                        }).show();
            }
        });
        helper.attachToRecyclerView(rv);

        FloatingActionButton fab = findViewById(R.id.fabAddShowtime);
        fab.setOnClickListener(v -> openAddDialog());

        findViewById(R.id.fabLogout).setOnClickListener(v -> {
            new com.example.cinema.util.Session(this).clear();
            startActivity(new android.content.Intent(
                    this, com.example.cinema.ui.auth.LoginActivity.class
            ).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK
                    | android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK));
            finish();
        });

        loadData();
    }

    private void loadData() {
        swipe.setRefreshing(true);
        api.adminListShowtimes(currentMovieId).enqueue(new Callback<List<ShowtimeAdminDTO>>() {
            @Override public void onResponse(Call<List<ShowtimeAdminDTO>> call, Response<List<ShowtimeAdminDTO>> res) {
                swipe.setRefreshing(false);
                if (res.isSuccessful() && res.body()!=null) {
                    ad.submitList(res.body());
                    updateEmpty();
                } else {
                    Toast.makeText(AdminActivity.this, "Tải danh sách lỗi: "+res.code(), Toast.LENGTH_LONG).show();
                }
            }
            @Override public void onFailure(Call<List<ShowtimeAdminDTO>> call, Throwable t) {
                swipe.setRefreshing(false);
                Toast.makeText(AdminActivity.this, t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void updateEmpty() {
        emptyBox.setVisibility(ad.getItemCount()==0 ? View.VISIBLE : View.GONE);
    }

    private void openAddDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_showtime_add, null);
        EditText edtMovieId = view.findViewById(R.id.edtMovieId);
        EditText edtAuditoriumId = view.findViewById(R.id.edtAuditoriumId);
        EditText edtStartAt = view.findViewById(R.id.edtStartAt);
        EditText edtPrice   = view.findViewById(R.id.edtPrice);

        new AlertDialog.Builder(this)
                .setTitle("Thêm suất chiếu")
                .setView(view)
                .setPositiveButton("Lưu", (d,w)->{
                    String mIdS = safe(edtMovieId),
                            aIdS = safe(edtAuditoriumId),
                            startAt = safe(edtStartAt),
                            priceS = safe(edtPrice);
                    if (mIdS.isEmpty() || aIdS.isEmpty() || startAt.isEmpty() || priceS.isEmpty()) {
                        Toast.makeText(this, "Điền đủ thông tin", Toast.LENGTH_LONG).show(); return;
                    }
                    int movieId = Integer.parseInt(mIdS);
                    int auditoriumId = Integer.parseInt(aIdS);
                    long price = Long.parseLong(priceS);

                    ShowtimeAdminCreate body = new ShowtimeAdminCreate(movieId, auditoriumId, startAt, price);
                    api.adminCreateShowtime(body).enqueue(new Callback<ShowtimeAdminDTO>() {
                        @Override public void onResponse(Call<ShowtimeAdminDTO> call, Response<ShowtimeAdminDTO> res) {
                            if (res.isSuccessful() && res.body()!=null) {
                                ad.prepend(res.body());
                                updateEmpty();
                            } else {
                                Toast.makeText(AdminActivity.this, "Thêm lỗi: "+res.code(), Toast.LENGTH_LONG).show();
                            }
                        }
                        @Override public void onFailure(Call<ShowtimeAdminDTO> call, Throwable t) {
                            Toast.makeText(AdminActivity.this, t.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void undoRemove() {
        if (pending == null) return;
        List<ShowtimeAdminDTO> cur = new ArrayList<>(ad.getCurrentList());
        int pos = Math.max(0, Math.min(pendingPos, cur.size()));
        cur.add(pos, pending);
        ad.submitList(cur);
        updateEmpty();
        pending = null; pendingPos = -1;
    }

    private void doLock(boolean locked) {
        if (pending == null) return;
        long id = pending.id;
        api.adminLockShowtime(id, locked).enqueue(new Callback<Map<String, Object>>() {
            @Override public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> res) {
                if (!res.isSuccessful()) {
                    Toast.makeText(AdminActivity.this, "Khoá lỗi: "+res.code(), Toast.LENGTH_LONG).show();
                    undoRemove();
                }
                pending = null; pendingPos = -1;
            }
            @Override public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(AdminActivity.this, t.getMessage(), Toast.LENGTH_LONG).show();
                undoRemove();
                pending = null; pendingPos = -1;
            }
        });
    }

    private static String safe(EditText e){ return e==null ? "" : e.getText().toString().trim(); }
}
