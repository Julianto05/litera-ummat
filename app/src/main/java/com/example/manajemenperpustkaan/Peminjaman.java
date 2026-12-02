package com.example.manajemenperpustkaan;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class Peminjaman extends AppCompatActivity {

    public static final int MAX_LOAN_LIMIT = 2;

    private DatabaseHelper dbHelper;
    private TextView tvQuotaText, tvQuotaBadge;
    private RecyclerView rvActiveLoans;
    private LinearLayout emptyStateActiveLoans;
    private FloatingActionButton fabAddLoan;

    private RiwayatAdapter adapter;
    private final List<PeminjamanModel> activeLoansList = new ArrayList<>();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
    private int selectedDurationDays = 7;
    private boolean currentUserIsAdmin = false;
    private String currentStudentName = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_peminjaman);

        View rootView = findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(insets.left, insets.top, insets.right, insets.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        dbHelper = new DatabaseHelper(this);

        tvQuotaText = findViewById(R.id.tvQuotaText);
        tvQuotaBadge = findViewById(R.id.tvQuotaBadge);
        rvActiveLoans = findViewById(R.id.rvActiveLoans);
        emptyStateActiveLoans = findViewById(R.id.emptyStateActiveLoans);
        fabAddLoan = findViewById(R.id.fabAddLoan);

        rvActiveLoans.setLayoutManager(new LinearLayoutManager(this));

        checkUserRole();

        adapter = new RiwayatAdapter(activeLoansList, currentUserIsAdmin, new RiwayatAdapter.OnItemClickListener() {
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
        rvActiveLoans.setAdapter(adapter);

        fabAddLoan.setOnClickListener(v -> attemptOpenAddLoanDialog());

        // Auto-open add loan if launched with book title from catalog
        String titleExtra = getIntent().getStringExtra("title");
        if (titleExtra != null && !titleExtra.trim().isEmpty()) {
            showAddLoanDialog(titleExtra);
        } else {
            loadActiveLoans();
        }
    }

    private void checkUserRole() {
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String currentNim = prefs.getString("nim", "");
        User currentUser = dbHelper.getUser(currentNim);
        currentUserIsAdmin = currentUser != null && currentUser.isAdmin();
        currentStudentName = currentUser != null ? currentUser.getNama() : "Mahasiswa";
    }

    @Override
    protected void onResume() {
        super.onResume();
        checkUserRole();
        loadActiveLoans();
    }

    private void loadActiveLoans() {
        activeLoansList.clear();

        List<PeminjamanModel> allLoans = dbHelper.getRiwayatPeminjaman(currentStudentName, currentUserIsAdmin);
        if (allLoans != null) {
            for (PeminjamanModel item : allLoans) {
                String status = item.getStatus() != null ? item.getStatus() : "";
                if (!"Dikembalikan".equalsIgnoreCase(status)) {
                    activeLoansList.add(item);
                }
            }
        }

        int activeCount = currentUserIsAdmin ? activeLoansList.size() : dbHelper.getStudentActiveLoanCount(currentStudentName);
        int remainingQuota = Math.max(0, MAX_LOAN_LIMIT - activeCount);

        if (currentUserIsAdmin) {
            tvQuotaText.setText("Terdapat " + activeCount + " transaksi peminjaman aktif");
            tvQuotaBadge.setText("Mode Admin");
            tvQuotaBadge.setBackgroundResource(R.drawable.bg_badge_blue);
            tvQuotaBadge.setTextColor(ContextCompat.getColor(this, R.color.brand_blue));
        } else {
            tvQuotaText.setText("Meminjam " + activeCount + " dari Maksimal " + MAX_LOAN_LIMIT + " Buku");
            if (remainingQuota == 0) {
                tvQuotaBadge.setText("Kuota Penuh!");
                tvQuotaBadge.setBackgroundResource(R.drawable.bg_badge_amber);
                tvQuotaBadge.setTextColor(ContextCompat.getColor(this, R.color.brand_amber));
            } else {
                tvQuotaBadge.setText("Sisa " + remainingQuota + " Buku");
                tvQuotaBadge.setBackgroundResource(R.drawable.bg_badge_teal);
                tvQuotaBadge.setTextColor(ContextCompat.getColor(this, R.color.brand_teal));
            }
        }

        adapter.notifyDataSetChanged();

        if (activeLoansList.isEmpty()) {
            rvActiveLoans.setVisibility(View.GONE);
            emptyStateActiveLoans.setVisibility(View.VISIBLE);
        } else {
            rvActiveLoans.setVisibility(View.VISIBLE);
            emptyStateActiveLoans.setVisibility(View.GONE);
        }
    }

    private void attemptOpenAddLoanDialog() {
        if (!currentUserIsAdmin) {
            int activeCount = dbHelper.getStudentActiveLoanCount(currentStudentName);
            if (activeCount >= MAX_LOAN_LIMIT) {
                new MaterialAlertDialogBuilder(this)
                        .setTitle("🔒 Batas Peminjaman Terpenuhi")
                        .setMessage("Setiap mahasiswa hanya dapat meminjam maksimal " + MAX_LOAN_LIMIT + " buku sekaligus.\n\nSaat ini Anda memiliki " + activeCount + " peminjaman aktif. Harap kembalikan buku yang dipinjam terlebih dahulu untuk meminjam lagi.")
                        .setPositiveButton("Mengerti", (dialog, which) -> dialog.dismiss())
                        .show();
                return;
            }
        }
        showAddLoanDialog(null);
    }

    private void showAddLoanDialog(String prefilledTitle) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_loan, null);
        TextInputLayout tilJudulBukuDialog = dialogView.findViewById(R.id.tilJudulBukuDialog);
        TextInputLayout tilNamaPeminjamDialog = dialogView.findViewById(R.id.tilNamaPeminjamDialog);
        TextInputLayout tilTanggalPinjamDialog = dialogView.findViewById(R.id.tilTanggalPinjamDialog);
        TextInputLayout tilTanggalKembaliDialog = dialogView.findViewById(R.id.tilTanggalKembaliDialog);

        AutoCompleteTextView etJudulBukuDialog = dialogView.findViewById(R.id.etJudulBukuDialog);
        TextInputEditText etNamaPeminjamDialog = dialogView.findViewById(R.id.etNamaPeminjamDialog);
        ChipGroup chipGroupDurationDialog = dialogView.findViewById(R.id.chipGroupDurationDialog);
        TextInputEditText etTanggalPinjamDialog = dialogView.findViewById(R.id.etTanggalPinjamDialog);
        TextInputEditText etTanggalKembaliDialog = dialogView.findViewById(R.id.etTanggalKembaliDialog);
        MaterialButton btnSimpanLoanDialog = dialogView.findViewById(R.id.btnSimpanLoanDialog);

        List<Book> books = dbHelper.getAllBooks();
        List<String> bookTitles = new ArrayList<>();
        for (Book book : books) {
            bookTitles.add(book.getTitle());
        }
        ArrayAdapter<String> bookAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, bookTitles);
        etJudulBukuDialog.setAdapter(bookAdapter);

        if (prefilledTitle != null && !prefilledTitle.trim().isEmpty()) {
            etJudulBukuDialog.setText(prefilledTitle, false);
        }

        if (!currentUserIsAdmin) {
            etNamaPeminjamDialog.setEnabled(false);
            tilNamaPeminjamDialog.setHelperText("Dikunci sesuai nama akun Anda");
            etNamaPeminjamDialog.setText(currentStudentName);
        } else {
            etNamaPeminjamDialog.setEnabled(true);
            tilNamaPeminjamDialog.setHelperText("Masukkan nama mahasiswa peminjam");
        }

        final Calendar borrowCal = Calendar.getInstance();
        final Calendar returnCal = Calendar.getInstance();
        selectedDurationDays = 7;

        borrowCal.setTimeInMillis(System.currentTimeMillis());
        etTanggalPinjamDialog.setText(dateFormat.format(borrowCal.getTime()));

        returnCal.setTimeInMillis(borrowCal.getTimeInMillis());
        returnCal.add(Calendar.DAY_OF_MONTH, selectedDurationDays);
        etTanggalKembaliDialog.setText(dateFormat.format(returnCal.getTime()));

        chipGroupDurationDialog.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if (id == R.id.chip3DaysDialog) selectedDurationDays = 3;
            else if (id == R.id.chip7DaysDialog) selectedDurationDays = 7;
            else if (id == R.id.chip14DaysDialog) selectedDurationDays = 14;

            returnCal.setTimeInMillis(borrowCal.getTimeInMillis());
            returnCal.add(Calendar.DAY_OF_MONTH, selectedDurationDays);
            etTanggalKembaliDialog.setText(dateFormat.format(returnCal.getTime()));
        });

        etTanggalPinjamDialog.setOnClickListener(v -> {
            DatePickerDialog dpd = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                borrowCal.set(year, month, dayOfMonth);
                etTanggalPinjamDialog.setText(dateFormat.format(borrowCal.getTime()));
                returnCal.setTimeInMillis(borrowCal.getTimeInMillis());
                returnCal.add(Calendar.DAY_OF_MONTH, selectedDurationDays);
                etTanggalKembaliDialog.setText(dateFormat.format(returnCal.getTime()));
            }, borrowCal.get(Calendar.YEAR), borrowCal.get(Calendar.MONTH), borrowCal.get(Calendar.DAY_OF_MONTH));
            dpd.show();
        });

        etTanggalKembaliDialog.setOnClickListener(v -> {
            DatePickerDialog dpd = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                returnCal.set(year, month, dayOfMonth);
                chipGroupDurationDialog.clearCheck();
                etTanggalKembaliDialog.setText(dateFormat.format(returnCal.getTime()));
            }, returnCal.get(Calendar.YEAR), returnCal.get(Calendar.MONTH), returnCal.get(Calendar.DAY_OF_MONTH));
            dpd.getDatePicker().setMinDate(borrowCal.getTimeInMillis());
            dpd.show();
        });

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setView(dialogView)
                .create();

        btnSimpanLoanDialog.setOnClickListener(v -> {
            String judulBuku = etJudulBukuDialog.getText() != null ? etJudulBukuDialog.getText().toString().trim() : "";
            String namaPeminjam = etNamaPeminjamDialog.getText() != null ? etNamaPeminjamDialog.getText().toString().trim() : "";
            String tglPinjam = etTanggalPinjamDialog.getText() != null ? etTanggalPinjamDialog.getText().toString().trim() : "";
            String tglKembali = etTanggalKembaliDialog.getText() != null ? etTanggalKembaliDialog.getText().toString().trim() : "";

            boolean valid = true;
            if (judulBuku.isEmpty()) {
                tilJudulBukuDialog.setError("Judul buku wajib dipilih");
                valid = false;
            } else tilJudulBukuDialog.setError(null);

            if (namaPeminjam.isEmpty()) {
                tilNamaPeminjamDialog.setError("Nama peminjam wajib diisi");
                valid = false;
            } else tilNamaPeminjamDialog.setError(null);

            if (!valid) return;

            if (!currentUserIsAdmin) {
                int activeCount = dbHelper.getStudentActiveLoanCount(namaPeminjam);
                if (activeCount >= MAX_LOAN_LIMIT) {
                    Toast.makeText(this, "Gagal: Kuota peminjaman Anda sudah habis!", Toast.LENGTH_LONG).show();
                    dialog.dismiss();
                    return;
                }
            }

            dbHelper.insertPeminjaman(judulBuku, namaPeminjam, tglPinjam, tglKembali);
            dialog.dismiss();
            loadActiveLoans();

            if (currentUserIsAdmin) {
                new MaterialAlertDialogBuilder(this)
                        .setTitle("Peminjaman Berhasil!")
                        .setMessage("Peminjaman buku \"" + judulBuku + "\" berhasil dicatat.\n\nKirimkan rincian bukti peminjaman ini ke WhatsApp mahasiswa?")
                        .setPositiveButton("Kirim WA", (d, which) -> launchWhatsAppForBorrower(namaPeminjam, judulBuku, tglPinjam, tglKembali))
                        .setNegativeButton("Tutup", (d, which) -> d.dismiss())
                        .show();
            } else {
                Snackbar.make(findViewById(android.R.id.content), "Peminjaman buku \"" + judulBuku + "\" berhasil dicatat!", Snackbar.LENGTH_LONG).show();
            }
        });

        dialog.show();
    }

    private void launchWhatsAppForBorrower(String namaPeminjam, String judulBuku, String tglPinjam, String tglKembali) {
        User student = dbHelper.getUserByName(namaPeminjam);
        String phone = student != null ? student.getNoWa() : "";

        if (phone.isEmpty()) {
            final EditText input = new EditText(this);
            input.setHint("081234567890");
            input.setInputType(android.text.InputType.TYPE_CLASS_PHONE);

            new MaterialAlertDialogBuilder(this)
                    .setTitle("Nomor WhatsApp Mahasiswa")
                    .setMessage("Nomor WA untuk \"" + namaPeminjam + "\" belum terdaftar. Masukkan nomor WA aktif:")
                    .setView(input)
                    .setPositiveButton("Kirim WA", (dialog, which) -> {
                        String inputPhone = input.getText().toString().trim();
                        if (!inputPhone.isEmpty()) {
                            sendWaMessage(inputPhone, namaPeminjam, judulBuku, tglPinjam, tglKembali);
                        }
                    })
                    .setNegativeButton("Batal", (dialog, which) -> dialog.dismiss())
                    .show();
        } else {
            sendWaMessage(phone, namaPeminjam, judulBuku, tglPinjam, tglKembali);
        }
    }

    private void sendWaMessage(String phone, String namaPeminjam, String judulBuku, String tglPinjam, String tglKembali) {
        String formattedPhone = phone.trim().replaceAll("[^0-9]", "");
        if (formattedPhone.startsWith("0")) {
            formattedPhone = "62" + formattedPhone.substring(1);
        }

        String msg = "Assalamu'alaikum / Salam, Sdr/i *" + namaPeminjam + "*\n\n" +
                "Berikut adalah bukti/rincian peminjaman buku Anda di *LITERA UMMAT (Perpustakaan Pusat)*:\n\n" +
                "📚 *Judul Buku:* " + judulBuku + "\n" +
                "📅 *Tanggal Pinjam:* " + tglPinjam + "\n" +
                "⏳ *Batas Pengembalian:* " + tglKembali + "\n\n" +
                "Harap mengembalikan buku tepat waktu sesuai batas pengembalian. Terima kasih!";

        try {
            String url = "https://api.whatsapp.com/send?phone=" + formattedPhone + "&text=" + URLEncoder.encode(msg, "UTF-8");
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(url));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Gagal membuka WhatsApp: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void kirimWaPengingat(PeminjamanModel peminjaman) {
        launchWhatsAppForBorrower(peminjaman.getNamaPeminjam(), peminjaman.getJudulBuku(), peminjaman.getTanggalPeminjaman(), peminjaman.getTanggalPengembalian());
    }

    private void konfirmasiPengembalian(PeminjamanModel peminjaman) {
        if (currentUserIsAdmin) {
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Persetujuan Pengembalian")
                    .setMessage("Setujui pengembalian buku \"" + peminjaman.getJudulBuku() + "\" oleh " + peminjaman.getNamaPeminjam() + "?")
                    .setPositiveButton("Setujui", (dialog, which) -> {
                        dbHelper.updateStatusPeminjaman(peminjaman.getId(), "Dikembalikan");
                        loadActiveLoans();

                        Snackbar.make(findViewById(android.R.id.content), "Status pengembalian berhasil disetujui!", Snackbar.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Batal", (dialog, which) -> dialog.dismiss())
                    .show();
        } else {
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Ajukan Pengembalian Buku")
                    .setMessage("Kirim pengajuan pengembalian buku \"" + peminjaman.getJudulBuku() + "\" ke Administrator Perpustakaan?")
                    .setPositiveButton("Kirim Pengajuan", (dialog, which) -> {
                        dbHelper.updateStatusPeminjaman(peminjaman.getId(), "Menunggu Persetujuan");
                        loadActiveLoans();

                        Snackbar.make(findViewById(android.R.id.content), "Pengajuan pengembalian dikirim. Menunggu persetujuan Admin.", Snackbar.LENGTH_LONG).show();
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
                    loadActiveLoans();

                    Snackbar.make(findViewById(android.R.id.content), "Catatan peminjaman berhasil dihapus.", Snackbar.LENGTH_SHORT).show();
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
