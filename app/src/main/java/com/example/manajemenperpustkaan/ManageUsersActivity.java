package com.example.manajemenperpustkaan;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

public class ManageUsersActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private RecyclerView rvUsers;
    private TextView tvTotalUsersCount;
    private UserAdapter adapter;
    private final List<User> studentList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_manage_users);

        View rootView = findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(insets.left, insets.top, insets.right, insets.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        dbHelper = new DatabaseHelper(this);

        tvTotalUsersCount = findViewById(R.id.tvTotalUsersCount);
        rvUsers = findViewById(R.id.rvUsers);

        rvUsers.setLayoutManager(new LinearLayoutManager(this));
        adapter = new UserAdapter(studentList, this::toggleUserStatus);
        rvUsers.setAdapter(adapter);

        loadStudents();
    }

    private void loadStudents() {
        studentList.clear();
        List<User> data = dbHelper.getAllStudents();
        if (data != null) {
            studentList.addAll(data);
        }
        tvTotalUsersCount.setText(String.valueOf(studentList.size()));
        adapter.notifyDataSetChanged();
    }

    private void toggleUserStatus(User user) {
        boolean newStatus = !user.isActive();
        String actionText = newStatus ? "Mengaktifkan" : "Menonaktifkan";
        String confirmText = newStatus ? "Aktifkan Akun" : "Nonaktifkan Akun";

        new MaterialAlertDialogBuilder(this)
                .setTitle(confirmText)
                .setMessage("Apakah Anda yakin ingin " + actionText.toLowerCase() + " akun mahasiswa \"" + user.getNama() + "\" (" + user.getNim() + ")?")
                .setPositiveButton(confirmText, (dialog, which) -> {
                    dbHelper.updateUserStatus(user.getNim(), newStatus);
                    loadStudents();
                    String msg = "Status akun " + user.getNama() + " berhasil diubah menjadi " + (newStatus ? "Aktif" : "Non-Aktif");
                    Snackbar.make(findViewById(android.R.id.content), msg, Snackbar.LENGTH_SHORT).show();
                })
                .setNegativeButton("Batal", (dialog, which) -> dialog.dismiss())
                .show();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
