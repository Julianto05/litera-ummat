package com.example.manajemenperpustkaan;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.graphics.Insets;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private MaterialCardView cardProfile, cardKatalog, cardPinjam, cardRiwayat, cardTentangKami, cardLokasi, cardKeluar, cardKelolaBuku, cardKelolaAnggota;
    private MaterialCardView cardQuickSearch, cardStatBorrowed, cardStatCatalog, cardDueWarning;
    private TextView tvGreeting, tvUserName, tvUserMeta, tvHeaderAvatar, tvStatActiveLoans, tvStatCatalogCount, tvDueWarningText;
    private TextView tvLabelAdmin;
    private LinearLayout panelAdmin;
    private ImageButton btnHeaderLogout;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_main);

        View rootView = findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(insets.left, 0, insets.right, insets.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        dbHelper = new DatabaseHelper(this);

        tvGreeting = findViewById(R.id.tvGreeting);
        tvUserName = findViewById(R.id.tvUserName);
        tvUserMeta = findViewById(R.id.tvUserMeta);
        tvHeaderAvatar = findViewById(R.id.tvHeaderAvatar);
        tvStatActiveLoans = findViewById(R.id.tvStatActiveLoans);
        tvStatCatalogCount = findViewById(R.id.tvStatCatalogCount);
        btnHeaderLogout = findViewById(R.id.btnHeaderLogout);

        cardQuickSearch = findViewById(R.id.cardQuickSearch);
        cardStatBorrowed = findViewById(R.id.cardStatBorrowed);
        cardStatCatalog = findViewById(R.id.cardStatCatalog);
        cardDueWarning = findViewById(R.id.cardDueWarning);
        tvDueWarningText = findViewById(R.id.tvDueWarningText);

        cardProfile = findViewById(R.id.cardProfile);
        cardKatalog = findViewById(R.id.cardKatalog);
        cardPinjam = findViewById(R.id.cardPinjam);
        cardRiwayat = findViewById(R.id.cardRiwayat);
        cardTentangKami = findViewById(R.id.cardTentangKami);
        cardLokasi = findViewById(R.id.cardLokasi);
        cardKeluar = findViewById(R.id.cardKeluar);
        cardKelolaBuku = findViewById(R.id.cardKelolaBuku);
        cardKelolaAnggota = findViewById(R.id.cardKelolaAnggota);
        tvLabelAdmin = findViewById(R.id.tvLabelAdmin);
        panelAdmin = findViewById(R.id.panelAdmin);

        tvStatCatalogCount.setText(String.valueOf(dbHelper.getAllBooks().size()));

        cardQuickSearch.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, Katalog.class);
            intent.putExtra("focus_search", true);
            startActivity(intent);
        });

        cardStatBorrowed.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, Riwayat.class)));
        cardStatCatalog.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, Katalog.class)));

        tvHeaderAvatar.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, Profile.class)));
        cardProfile.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, Profile.class)));
        cardKatalog.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, Katalog.class)));
        cardPinjam.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, Peminjaman.class)));
        cardRiwayat.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, Riwayat.class)));
        cardTentangKami.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, TentangKamiActivity.class)));
        cardLokasi.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, MapsActivity.class)));
        cardKelolaBuku.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ManageBookActivity.class)));
        if (cardKelolaAnggota != null) {
            cardKelolaAnggota.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ManageUsersActivity.class)));
        }

        cardKeluar.setOnClickListener(this::showDialog);
        btnHeaderLogout.setOnClickListener(this::showDialog);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshDashboardData();
    }

    private void refreshDashboardData() {
        tvGreeting.setText(getTimeGreeting());

        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String nim = prefs.getString("nim", "");
        User user = dbHelper.getUser(nim);

        if (user != null) {
            String nama = user.getNama() != null && !user.getNama().trim().isEmpty()
                    ? user.getNama().trim()
                    : "Mahasiswa UMMAT";
            tvUserName.setText(nama);
            tvHeaderAvatar.setText(extractInitials(nama));

            String prodi = user.getProdi() != null ? user.getProdi().trim() : "";
            
            boolean isAdmin = user.isAdmin();
            if (isAdmin) {
                tvLabelAdmin.setVisibility(View.VISIBLE);
                panelAdmin.setVisibility(View.VISIBLE);
                tvUserMeta.setText("Administrator Perpustakaan UMMAT");
            } else {
                tvLabelAdmin.setVisibility(View.GONE);
                panelAdmin.setVisibility(View.GONE);
                String idDisplay = user.getNim() != null && user.getNim().contains("@")
                        ? user.getNim()
                        : "NIM " + user.getNim();
                String angkatanText = (user.getAngkatan() != null && !user.getAngkatan().isEmpty())
                        ? " ('" + user.getAngkatan().substring(Math.max(0, user.getAngkatan().length() - 2)) + ")"
                        : "";
                String metaText = !prodi.isEmpty()
                        ? prodi + angkatanText + "  •  " + idDisplay
                        : idDisplay;
                tvUserMeta.setText(metaText);
            }
        } else {
            tvUserName.setText("Mahasiswa UMMAT");
            tvHeaderAvatar.setText("LU");
            tvUserMeta.setText("Anggota Perpustakaan UMMAT");
        }

        int activeLoans = dbHelper.getActiveLoanCount();
        tvStatActiveLoans.setText(String.valueOf(activeLoans));

        checkUpcomingDueLoans(user);
    }

    private void checkUpcomingDueLoans(User user) {
        if (user == null || user.isAdmin() || cardDueWarning == null) {
            if (cardDueWarning != null) cardDueWarning.setVisibility(View.GONE);
            return;
        }

        List<PeminjamanModel> loans = dbHelper.getRiwayatPeminjaman(user.getNama(), false);
        if (loans == null || loans.isEmpty()) {
            cardDueWarning.setVisibility(View.GONE);
            return;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);

        PeminjamanModel urgentLoan = null;
        long minDiffDays = Long.MAX_VALUE;

        for (PeminjamanModel loan : loans) {
            String status = loan.getStatus() != null ? loan.getStatus() : "";
            if ("Dikembalikan".equalsIgnoreCase(status)) continue;

            String dueStr = loan.getTanggalPengembalian();
            if (dueStr != null && !dueStr.trim().isEmpty()) {
                try {
                    Date dueDate = sdf.parse(dueStr.trim());
                    if (dueDate != null) {
                        long diffMillis = dueDate.getTime() - today.getTimeInMillis();
                        long diffDays = diffMillis / (24 * 60 * 60 * 1000);

                        if (diffDays <= 5 && diffDays < minDiffDays) {
                            minDiffDays = diffDays;
                            urgentLoan = loan;
                        }
                    }
                } catch (Exception ignored) {}
            }
        }

        if (urgentLoan != null) {
            cardDueWarning.setVisibility(View.VISIBLE);
            String dayText = minDiffDays <= 0 ? "HARI INI / TERLEWAT!" : minDiffDays + " hari lagi";
            String warningMsg = "Buku \"" + urgentLoan.getJudulBuku() + "\" harus dikembalikan " + dayText + " (Batas: " + urgentLoan.getTanggalPengembalian() + ").";
            tvDueWarningText.setText(warningMsg);
            cardDueWarning.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, Riwayat.class)));

            sendLocalNotification("Pengingat Pengembalian Buku", warningMsg);
        } else {
            cardDueWarning.setVisibility(View.GONE);
        }
    }

    @SuppressWarnings("MissingPermission")
    private void sendLocalNotification(String title, String message) {
        String channelId = "peminjaman_channel";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    channelId,
                    "Notifikasi Peminjaman",
                    NotificationManager.IMPORTANCE_HIGH
            );
            NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) {
                nm.createNotificationChannel(channel);
            }
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, channelId)
                .setSmallIcon(R.drawable.baseline_book_24)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        try {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                NotificationManagerCompat.from(this).notify(1001, builder.build());
            }
        } catch (Exception ignored) {}
    }

    private String getTimeGreeting() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour >= 4 && hour < 11) {
            return "Selamat Pagi,";
        } else if (hour >= 11 && hour < 15) {
            return "Selamat Siang,";
        } else if (hour >= 15 && hour < 18) {
            return "Selamat Sore,";
        } else {
            return "Selamat Malam,";
        }
    }

    private String extractInitials(String name) {
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 0 || parts[0].isEmpty()) {
            return "LU";
        }
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        }
        return (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase();
    }

    public void showDialog(View view) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Keluar dari Akun")
                .setMessage("Apakah Anda yakin ingin keluar dari sesi LITERA UMMAT saat ini?")
                .setPositiveButton("Keluar", (dialog, which) -> {
                    getSharedPreferences("UserPrefs", MODE_PRIVATE).edit().clear().apply();

                    Intent intent = new Intent(MainActivity.this, Login.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Batal", (dialog, which) -> dialog.dismiss())
                .show();
    }
}
