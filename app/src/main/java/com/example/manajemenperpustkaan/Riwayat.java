package com.example.manajemenperpustkaan;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Riwayat extends AppCompatActivity {

    private RecyclerView recyclerView;
    private RiwayatAdapter adapter;
    private final List<PeminjamanModel> allRiwayatList = new ArrayList<>();
    private final List<PeminjamanModel> filteredRiwayatList = new ArrayList<>();
    private DatabaseHelper dbHelper;

    private EditText etSearchRiwayat;
    private ImageButton btnClearRiwayat;
    private ChipGroup chipGroupStatus;
    private TextView tvRiwayatCount, tvEmptyTitle, tvEmptyDesc;
    private LinearLayout emptyStateRiwayat;
    private MaterialButton btnExploreKatalog;

    private String currentQuery = "";
    private String currentStatusFilter = "Semua";
    private boolean currentUserIsAdmin = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_riwayat);

        View rootView = findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(insets.left, insets.top, insets.right, insets.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        recyclerView = findViewById(R.id.recyclerViewBorrowHistory);
        etSearchRiwayat = findViewById(R.id.etSearchRiwayat);
        btnClearRiwayat = findViewById(R.id.btnClearRiwayat);
        chipGroupStatus = findViewById(R.id.chipGroupStatus);
        tvRiwayatCount = findViewById(R.id.tvRiwayatCount);
        emptyStateRiwayat = findViewById(R.id.emptyStateRiwayat);
        tvEmptyTitle = findViewById(R.id.tvEmptyRiwayatTitle);
        tvEmptyDesc = findViewById(R.id.tvEmptyRiwayatDesc);
        btnExploreKatalog = findViewById(R.id.btnExploreKatalog);

        dbHelper = new DatabaseHelper(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        checkUserRole();

        adapter = new RiwayatAdapter(filteredRiwayatList, currentUserIsAdmin, new RiwayatAdapter.OnItemClickListener() {
            @Override
            public void onDeleteClick(PeminjamanModel peminjaman) {
                konfirmasiHapus(peminjaman);
            }

            @Override
            public void onReturnClick(PeminjamanModel peminjaman) {
                konfirmasiPengembalian(peminjaman);
            }

            @Override
            public void onWaClick(PeminjamanModel peminjaman) {
                kirimWaPengingat(peminjaman);
            }
        });
        recyclerView.setAdapter(adapter);

        etSearchRiwayat.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentQuery = s != null ? s.toString() : "";
                btnClearRiwayat.setVisibility(currentQuery.isEmpty() ? View.GONE : View.VISIBLE);
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnClearRiwayat.setOnClickListener(v -> etSearchRiwayat.setText(""));

        chipGroupStatus.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                Chip selectedChip = findViewById(checkedIds.get(0));
                if (selectedChip != null) {
                    currentStatusFilter = selectedChip.getText().toString();
                    applyFilters();
                }
            }
        });

        btnExploreKatalog.setOnClickListener(v -> {
            if (!currentQuery.isEmpty() || !"Semua".equals(currentStatusFilter)) {
                etSearchRiwayat.setText("");
                chipGroupStatus.check(R.id.chipStatusAll);
            } else {
                startActivity(new Intent(Riwayat.this, Katalog.class));
            }
        });

        loadRiwayat();
    }

    private void checkUserRole() {
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String currentNim = prefs.getString("nim", "");
        User currentUser = dbHelper.getUser(currentNim);
        currentUserIsAdmin = currentUser != null && currentUser.isAdmin();
    }

    @Override
    protected void onResume() {
        super.onResume();
        checkUserRole();
        loadRiwayat();
    }

    private void loadRiwayat() {
        allRiwayatList.clear();

        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String currentNim = prefs.getString("nim", "");
        User user = dbHelper.getUser(currentNim);

        String userNameFilter = user != null ? user.getNama() : "";

        List<PeminjamanModel> data = dbHelper.getRiwayatPeminjaman(userNameFilter, currentUserIsAdmin);
        if (data != null) {
            allRiwayatList.addAll(data);
        }
        applyFilters();
    }

    private void applyFilters() {
        filteredRiwayatList.clear();
        String lowerQuery = currentQuery.trim().toLowerCase(Locale.ROOT);
        boolean filterStatus = !"Semua".equalsIgnoreCase(currentStatusFilter);

        for (PeminjamanModel item : allRiwayatList) {
            String status = item.getStatus() != null ? item.getStatus() : "Dipinjam";
            boolean matchesStatus = !filterStatus || status.equalsIgnoreCase(currentStatusFilter);

            String judul = item.getJudulBuku() != null ? item.getJudulBuku().toLowerCase(Locale.ROOT) : "";
            String nama = item.getNamaPeminjam() != null ? item.getNamaPeminjam().toLowerCase(Locale.ROOT) : "";
            boolean matchesQuery = lowerQuery.isEmpty() || judul.contains(lowerQuery) || nama.contains(lowerQuery);

            if (matchesStatus && matchesQuery) {
                filteredRiwayatList.add(item);
            }
        }

        adapter.notifyDataSetChanged();
        updateEmptyAndCountState();
    }

    private void updateEmptyAndCountState() {
        int count = filteredRiwayatList.size();
        tvRiwayatCount.setText(count + " catatan peminjaman");

        if (count == 0) {
            recyclerView.setVisibility(View.GONE);
            emptyStateRiwayat.setVisibility(View.VISIBLE);

            if (allRiwayatList.isEmpty()) {
                tvEmptyTitle.setText("Belum Ada Riwayat Peminjaman");
                tvEmptyDesc.setText("Buku yang dipinjam dari katalog akan tercatat di halaman ini.");
                btnExploreKatalog.setText("Jelajahi Katalog");
            } else {
                tvEmptyTitle.setText("Catatan Tidak Ditemukan");
                tvEmptyDesc.setText("Tidak ada riwayat peminjaman yang sesuai dengan filter atau pencarian Anda.");
                btnExploreKatalog.setText("Reset Filter");
            }
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyStateRiwayat.setVisibility(View.GONE);
        }
    }

    private void kirimWaPengingat(PeminjamanModel peminjaman) {
        User student = dbHelper.getUserByName(peminjaman.getNamaPeminjam());
        String phone = student != null ? student.getNoWa() : "";

        if (phone.isEmpty()) {
            final EditText input = new EditText(this);
            input.setHint("081234567890");
            input.setInputType(android.text.InputType.TYPE_CLASS_PHONE);

            new MaterialAlertDialogBuilder(this)
                    .setTitle("Nomor WhatsApp Mahasiswa")
                    .setMessage("Nomor WA untuk \"" + peminjaman.getNamaPeminjam() + "\" belum terdaftar. Masukkan nomor WA aktif:")
                    .setView(input)
                    .setPositiveButton("Kirim WA", (dialog, which) -> {
                        String inputPhone = input.getText().toString().trim();
                        if (!inputPhone.isEmpty()) {
                            launchWhatsApp(inputPhone, peminjaman);
                        } else {
                            Toast.makeText(this, "Nomor WhatsApp tidak boleh kosong", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Batal", (dialog, which) -> dialog.dismiss())
                    .show();
        } else {
            launchWhatsApp(phone, peminjaman);
        }
    }

    private void launchWhatsApp(String phone, PeminjamanModel peminjaman) {
        String formattedPhone = phone.trim().replaceAll("[^0-9]", "");
        if (formattedPhone.startsWith("0")) {
            formattedPhone = "62" + formattedPhone.substring(1);
        }

        String msg = "Assalamu'alaikum / Salam, Sdr/i *" + peminjaman.getNamaPeminjam() + "*\n\n" +
                "Pengingat dari *LITERA UMMAT (Perpustakaan Pusat)*:\n\n" +
                "📚 *Judul Buku:* " + peminjaman.getJudulBuku() + "\n" +
                "📅 *Tanggal Pinjam:* " + peminjaman.getTanggalPeminjaman() + "\n" +
                "⏳ *Batas Pengembalian:* " + peminjaman.getTanggalPengembalian() + "\n\n" +
                "Harap segera mengembalikan atau memproses perpanjangan buku Anda. Terima kasih!";

        try {
            String url = "https://api.whatsapp.com/send?phone=" + formattedPhone + "&text=" + URLEncoder.encode(msg, "UTF-8");
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(url));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Gagal membuka WhatsApp: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void konfirmasiPengembalian(PeminjamanModel peminjaman) {
        if (currentUserIsAdmin) {
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Persetujuan Pengembalian")
                    .setMessage("Setujui pengembalian buku \"" + peminjaman.getJudulBuku() + "\" oleh " + peminjaman.getNamaPeminjam() + "?")
                    .setPositiveButton("Setujui", (dialog, which) -> {
                        dbHelper.updateStatusPeminjaman(peminjaman.getId(), "Dikembalikan");
                        loadRiwayat();

                        Snackbar snackbar = Snackbar.make(findViewById(android.R.id.content), "Status pengembalian berhasil disetujui!", Snackbar.LENGTH_SHORT);
                        snackbar.setAction("Tutup", v -> snackbar.dismiss());
                        snackbar.show();
                    })
                    .setNegativeButton("Batal", (dialog, which) -> dialog.dismiss())
                    .show();
        } else {
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Ajukan Pengembalian Buku")
                    .setMessage("Kirim pengajuan pengembalian buku \"" + peminjaman.getJudulBuku() + "\" ke Administrator Perpustakaan?")
                    .setPositiveButton("Kirim Pengajuan", (dialog, which) -> {
                        dbHelper.updateStatusPeminjaman(peminjaman.getId(), "Menunggu Persetujuan");
                        loadRiwayat();

                        Snackbar snackbar = Snackbar.make(findViewById(android.R.id.content), "Pengajuan pengembalian dikirim. Menunggu persetujuan Admin.", Snackbar.LENGTH_LONG);
                        snackbar.setAction("OK", v -> snackbar.dismiss());
                        snackbar.show();
                    })
                    .setNegativeButton("Batal", (dialog, which) -> dialog.dismiss())
                    .show();
        }
    }

    private void konfirmasiHapus(PeminjamanModel peminjaman) {
        String status = peminjaman.getStatus() != null ? peminjaman.getStatus() : "Dipinjam";

        if (!currentUserIsAdmin && !"Dikembalikan".equalsIgnoreCase(status)) {
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Persetujuan Diperlukan")
                    .setMessage("Catatan peminjaman aktif hanya dapat dihapus atau disetujui oleh Administrator Perpustakaan.")
                    .setPositiveButton("Mengerti", (dialog, which) -> dialog.dismiss())
                    .show();
            return;
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle("Hapus Riwayat")
                .setMessage("Apakah Anda yakin ingin menghapus catatan peminjaman \"" + peminjaman.getJudulBuku() + "\"?")
                .setPositiveButton("Hapus", (dialog, which) -> {
                    dbHelper.deletePeminjaman(peminjaman.getId());
                    loadRiwayat();

                    Snackbar snackbar = Snackbar.make(findViewById(android.R.id.content), "Catatan peminjaman berhasil dihapus.", Snackbar.LENGTH_SHORT);
                    snackbar.setAction("Tutup", v -> snackbar.dismiss());
                    snackbar.show();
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
