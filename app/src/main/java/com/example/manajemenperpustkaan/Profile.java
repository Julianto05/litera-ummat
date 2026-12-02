package com.example.manajemenperpustkaan;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import com.google.android.material.snackbar.Snackbar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.graphics.Insets;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class Profile extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private TextInputLayout tilNama, tilFakultas, tilProdi, tilAngkatan, tilNoWa;
    private TextInputEditText etNama, etNim, etFakultas, etProdi, etAngkatan, etNoWa;
    private TextView tvProfileInitials, tvCardName, tvCardNim, tvCardAcademic;
    private TextView tvProfileTotalLoans, tvProfileActiveLoans;
    private String currentNim = "";
    private boolean isUserAdmin = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_profile);
        
        View rootView = findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(insets.left, insets.top, insets.right, insets.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        dbHelper = new DatabaseHelper(this);

        tvProfileInitials = findViewById(R.id.tvProfileInitials);
        tvCardName = findViewById(R.id.tvCardName);
        tvCardNim = findViewById(R.id.tvCardNim);
        tvCardAcademic = findViewById(R.id.tvCardAcademic);
        tvProfileTotalLoans = findViewById(R.id.tvProfileTotalLoans);
        tvProfileActiveLoans = findViewById(R.id.tvProfileActiveLoans);

        tilNama = findViewById(R.id.tilNama);
        tilFakultas = findViewById(R.id.tilFakultas);
        tilProdi = findViewById(R.id.tilProdi);
        tilAngkatan = findViewById(R.id.tilAngkatan);
        tilNoWa = findViewById(R.id.tilNoWa);

        etNama = findViewById(R.id.etNama);
        etNim = findViewById(R.id.etNim);
        etFakultas = findViewById(R.id.etFakultas);
        etProdi = findViewById(R.id.etProdi);
        etAngkatan = findViewById(R.id.etAngkatan);
        etNoWa = findViewById(R.id.etNoWa);
        MaterialButton btnEditProfile = findViewById(R.id.btnEditProfile);

        clearErrorOnType(etNama, tilNama);
        clearErrorOnType(etFakultas, tilFakultas);
        clearErrorOnType(etProdi, tilProdi);
        if (tilAngkatan != null) clearErrorOnType(etAngkatan, tilAngkatan);
        if (tilNoWa != null && etNoWa != null) clearErrorOnType(etNoWa, tilNoWa);

        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        currentNim = sharedPreferences.getString("nim", "");

        loadProfileData();

        btnEditProfile.setOnClickListener(v -> saveProfileChanges());
    }

    private void loadProfileData() {
        User user = dbHelper.getUser(currentNim);

        if (user != null) {
            isUserAdmin = user.isAdmin();
            etNama.setText(user.getNama());
            etNim.setText(user.getNim());

            if (isUserAdmin) {
                // Hide Fakultas, Prodi, and Angkatan for Admin profile
                tilFakultas.setVisibility(View.GONE);
                tilProdi.setVisibility(View.GONE);
                if (tilAngkatan != null) tilAngkatan.setVisibility(View.GONE);
                if (tilNoWa != null) tilNoWa.setVisibility(View.GONE);
                updateMemberCard(user.getNama(), user.getNim(), "", "", "");
            } else {
                tilFakultas.setVisibility(View.VISIBLE);
                tilProdi.setVisibility(View.VISIBLE);
                if (tilAngkatan != null) tilAngkatan.setVisibility(View.VISIBLE);
                if (tilNoWa != null) tilNoWa.setVisibility(View.VISIBLE);

                etFakultas.setText(user.getFakultas());
                etProdi.setText(user.getProdi());
                if (etAngkatan != null) etAngkatan.setText(user.getAngkatan());
                if (etNoWa != null) etNoWa.setText(user.getNoWa());
                updateMemberCard(user.getNama(), user.getNim(), user.getFakultas(), user.getProdi(), user.getAngkatan());
            }
        } else {
            etNim.setText(currentNim);
            updateMemberCard("Mahasiswa UMMAT", currentNim, "", "", "");
        }

        int totalLoans = dbHelper.getTotalLoanCount();
        int activeLoans = dbHelper.getActiveLoanCount();
        tvProfileTotalLoans.setText(totalLoans + " Buku");
        tvProfileActiveLoans.setText(activeLoans + " Buku");
    }

    private void saveProfileChanges() {
        String nama = getText(etNama);

        if (nama.isEmpty()) {
            tilNama.setError("Nama lengkap tidak boleh kosong");
            return;
        }

        if (currentNim.isEmpty()) {
            Snackbar.make(findViewById(android.R.id.content), "Sesi akun tidak ditemukan, silakan login ulang.", Snackbar.LENGTH_LONG).show();
            return;
        }

        if (isUserAdmin) {
            dbHelper.updateUser(currentNim, nama, "Perpustakaan Pusat", "Admin LITERA UMMAT", "-");
            updateMemberCard(nama, currentNim, "", "", "");
        } else {
            String fakultas = getText(etFakultas);
            String prodi = getText(etProdi);
            String angkatan = etAngkatan != null ? getText(etAngkatan) : "";
            String noWa = etNoWa != null ? getText(etNoWa) : "";

            boolean valid = true;
            if (fakultas.isEmpty()) {
                tilFakultas.setError("Fakultas tidak boleh kosong");
                valid = false;
            }
            if (prodi.isEmpty()) {
                tilProdi.setError("Program studi tidak boleh kosong");
                valid = false;
            }
            if (!valid) return;

            dbHelper.updateUser(currentNim, nama, fakultas, prodi, angkatan, noWa);
            updateMemberCard(nama, currentNim, fakultas, prodi, angkatan);
        }

        Snackbar snackbar = Snackbar.make(findViewById(android.R.id.content), "Profil berhasil diperbarui!", Snackbar.LENGTH_SHORT);
        snackbar.setAction("OK", v -> snackbar.dismiss());
        snackbar.show();
    }

    private void updateMemberCard(String nama, String nim, String fakultas, String prodi, String angkatan) {
        String safeName = (nama != null && !nama.trim().isEmpty()) ? nama.trim() : (isUserAdmin ? "Administrator" : "Mahasiswa UMMAT");
        tvCardName.setText(safeName);
        tvProfileInitials.setText(extractInitials(safeName));
        String idLabel = (nim != null && !nim.isEmpty())
                ? (nim.contains("@") ? nim : "NIM " + nim)
                : "-";
        tvCardNim.setText(idLabel);

        if (isUserAdmin) {
            tvCardAcademic.setText("Administrator Perpustakaan UMMAT");
        } else {
            StringBuilder academic = new StringBuilder();
            if (prodi != null && !prodi.trim().isEmpty()) {
                academic.append(prodi.trim());
            }
            if (fakultas != null && !fakultas.trim().isEmpty()) {
                if (academic.length() > 0) academic.append(" • ");
                academic.append(fakultas.trim());
            }
            if (angkatan != null && !angkatan.trim().isEmpty()) {
                if (academic.length() > 0) academic.append(" (Angkatan ").append(angkatan.trim()).append(")");
            }
            tvCardAcademic.setText(academic.length() > 0 ? academic.toString() : "Universitas Muhammadiyah Mataram");
        }
    }

    private String extractInitials(String name) {
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 0 || parts[0].isEmpty()) return "LU";
        if (parts.length == 1) return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        return (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase();
    }

    private String getText(TextInputEditText editText) {
        return editText.getText() != null ? editText.getText().toString().trim() : "";
    }

    private void clearErrorOnType(TextInputEditText editText, TextInputLayout inputLayout) {
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (inputLayout.getError() != null) {
                    inputLayout.setError(null);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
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
