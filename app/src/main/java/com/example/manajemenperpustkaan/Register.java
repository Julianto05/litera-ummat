package com.example.manajemenperpustkaan;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.inputmethod.EditorInfo;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.HashMap;
import java.util.Map;

public class Register extends AppCompatActivity {

    private TextInputLayout tilNama, tilNim, tilNoWa, tilFakultas, tilProdi, tilAngkatan, tilPassword, tilConfirmPassword;
    private TextInputEditText etNama, etNIM, etNoWa, etPassword, etConfirmPassword;
    private AutoCompleteTextView etFakultas, etProdi, etAngkatan;
    private MaterialButton btnRegister;
    private TextView tvToLogin;
    private DatabaseHelper dbHelper;

    private final Map<String, String[]> fakultasProdiMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        tilNama = findViewById(R.id.tilNamaRegister);
        tilNim = findViewById(R.id.tilNimRegister);
        tilNoWa = findViewById(R.id.tilNoWaRegister);
        tilFakultas = findViewById(R.id.tilFakultas);
        tilProdi = findViewById(R.id.tilProdi);
        tilAngkatan = findViewById(R.id.tilAngkatan);
        tilPassword = findViewById(R.id.tilPasswordRegister);
        tilConfirmPassword = findViewById(R.id.tilConfirmPasswordRegister);

        etNama = findViewById(R.id.etNamaRegister);
        etNIM = findViewById(R.id.etNIMRegister);
        etNoWa = findViewById(R.id.etNoWaRegister);
        etPassword = findViewById(R.id.etPasswordRegister);
        etConfirmPassword = findViewById(R.id.etConfirmPasswordRegister);
        etFakultas = findViewById(R.id.etFakultas);
        etProdi = findViewById(R.id.etProdi);
        etAngkatan = findViewById(R.id.etAngkatan);
        btnRegister = findViewById(R.id.btnRegister);
        tvToLogin = findViewById(R.id.tvToLogin);

        dbHelper = new DatabaseHelper(this);
        dbHelper.ensureDefaultAdminAccount();

        setupAcademicDataMaps();
        setupDropdowns();

        clearErrorOnType(etNama, tilNama);
        clearErrorOnType(etNIM, tilNim);
        if (etNoWa != null && tilNoWa != null) clearErrorOnType(etNoWa, tilNoWa);
        clearErrorOnType(etPassword, tilPassword);
        clearErrorOnType(etConfirmPassword, tilConfirmPassword);

        etConfirmPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptRegister();
                return true;
            }
            return false;
        });

        btnRegister.setOnClickListener(v -> attemptRegister());
        tvToLogin.setOnClickListener(v -> finish());
    }

    private void setupAcademicDataMaps() {
        fakultasProdiMap.put("Fakultas Keguruan dan Ilmu Pendidikan (FKIP)", new String[]{
                "Pendidikan Pancasila dan Kewarganegaraan (PPKn)",
                "Pendidikan Matematika",
                "Pendidikan Sejarah",
                "Pendidikan Fisika",
                "Pendidikan Geografi",
                "Pendidikan Bahasa dan Sastra Indonesia",
                "Pendidikan Bahasa Inggris",
                "Pendidikan Guru Sekolah Dasar (PGSD)",
                "Pendidikan Profesi Guru (PPG)"
        });

        fakultasProdiMap.put("Fakultas Ilmu Sosial dan Ilmu Politik (FISIPOL)", new String[]{
                "Ilmu Administrasi Publik",
                "Ilmu Administrasi Bisnis",
                "Ilmu Pemerintahan",
                "Perpustakaan dan Sains Informasi",
                "Manajemen Retail",
                "D3 Perpustakaan"
        });

        fakultasProdiMap.put("Fakultas Agama Islam (FAI)", new String[]{
                "Pendidikan Bahasa Arab",
                "Pendidikan Guru Madrasah Ibtidaiyah (PGMI)",
                "Ekonomi Syariah",
                "Komunikasi dan Penyiaran Islam (KPI)"
        });

        fakultasProdiMap.put("Fakultas Hukum (FH)", new String[]{
                "Ilmu Hukum"
        });

        fakultasProdiMap.put("Fakultas Teknik (FT)", new String[]{
                "Teknik Sipil",
                "Perencanaan Wilayah dan Kota",
                "Teknik Pertambangan",
                "Sistem dan Teknologi Informasi",
                "Teknik Geologi",
                "D3 Teknik Pertambangan"
        });

        fakultasProdiMap.put("Fakultas Pertanian (FAPERTA)", new String[]{
                "Teknik Pertanian",
                "Teknologi Hasil Pertanian"
        });

        fakultasProdiMap.put("Fakultas Ilmu Kesehatan (FIK)", new String[]{
                "Kebidanan",
                "Farmasi",
                "Profesi Bidan",
                "Profesi Apoteker",
                "D3 Farmasi"
        });

        fakultasProdiMap.put("Fakultas Kedokteran", new String[]{
                "Pendidikan Dokter",
                "Profesi Dokter"
        });

        fakultasProdiMap.put("Pascasarjana", new String[]{
                "Magister Pendidikan Dasar",
                "Magister Hukum",
                "Magister Ilmu Lingkungan"
        });
    }

    private void setupDropdowns() {
        String[] fakultasArray = fakultasProdiMap.keySet().toArray(new String[0]);
        ArrayAdapter<String> adapterFakultas = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, fakultasArray);
        etFakultas.setAdapter(adapterFakultas);

        etFakultas.setOnItemClickListener((parent, view, position, id) -> {
            String selectedFakultas = (String) parent.getItemAtPosition(position);
            tilFakultas.setError(null);
            
            // Clear current prodi selection and update dropdown options
            etProdi.setText("", false);
            tilProdi.setError(null);
            
            String[] prodiArray = fakultasProdiMap.get(selectedFakultas);
            if (prodiArray != null) {
                ArrayAdapter<String> adapterProdi = new ArrayAdapter<>(Register.this, android.R.layout.simple_dropdown_item_1line, prodiArray);
                etProdi.setAdapter(adapterProdi);
            }
        });

        etProdi.setOnItemClickListener((parent, view, position, id) -> tilProdi.setError(null));

        String[] angkatanArray = new String[]{"2026", "2025", "2024", "2023", "2022", "2021", "2020"};
        ArrayAdapter<String> adapterAngkatan = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, angkatanArray);
        etAngkatan.setAdapter(adapterAngkatan);
        etAngkatan.setOnItemClickListener((parent, view, position, id) -> tilAngkatan.setError(null));
    }

    private void attemptRegister() {
        String nama = getText(etNama);
        String identifier = getText(etNIM);
        String noWa = etNoWa != null ? getText(etNoWa) : "";
        String fakultas = etFakultas.getText() != null ? etFakultas.getText().toString().trim() : "";
        String prodi = etProdi.getText() != null ? etProdi.getText().toString().trim() : "";
        String angkatan = etAngkatan.getText() != null ? etAngkatan.getText().toString().trim() : "";
        String password = getText(etPassword);
        String confirmPassword = getText(etConfirmPassword);

        boolean valid = true;
        if (nama.isEmpty()) {
            tilNama.setError("Nama lengkap wajib diisi");
            valid = false;
        }
        if (identifier.isEmpty()) {
            tilNim.setError("Email atau NIM wajib diisi");
            valid = false;
        } else if (identifier.contains("@") && !Patterns.EMAIL_ADDRESS.matcher(identifier).matches()) {
            tilNim.setError("Format email tidak valid");
            valid = false;
        }
        if (fakultas.isEmpty()) {
            tilFakultas.setError("Pilih fakultas Anda");
            valid = false;
        }
        if (prodi.isEmpty()) {
            tilProdi.setError("Pilih program studi Anda");
            valid = false;
        }
        if (angkatan.isEmpty()) {
            tilAngkatan.setError("Pilih tahun angkatan Anda");
            valid = false;
        }
        if (password.isEmpty()) {
            tilPassword.setError("Kata sandi wajib diisi");
            valid = false;
        } else if (password.length() < 6) {
            tilPassword.setError("Kata sandi minimal 6 karakter");
            valid = false;
        }
        if (confirmPassword.isEmpty()) {
            tilConfirmPassword.setError("Konfirmasi kata sandi wajib diisi");
            valid = false;
        } else if (!password.equals(confirmPassword)) {
            tilConfirmPassword.setError("Konfirmasi kata sandi tidak cocok");
            valid = false;
        }

        if (!valid) {
            return;
        }

        if (dbHelper.isNimExists(identifier)) {
            tilNim.setError("Email atau NIM ini sudah terdaftar");
            return;
        }

        boolean inserted = dbHelper.insertUser(identifier, nama, password, fakultas, prodi, angkatan, noWa);
        if (!inserted) {
            Toast.makeText(Register.this, "Gagal menyimpan akun, silakan coba lagi.", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(Register.this, "Registrasi berhasil! Silakan masuk.", Toast.LENGTH_SHORT).show();

        Intent resultIntent = new Intent();
        resultIntent.putExtra("registered_id", identifier);
        setResult(RESULT_OK, resultIntent);
        finish();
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
}
