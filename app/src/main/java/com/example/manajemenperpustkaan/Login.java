package com.example.manajemenperpustkaan;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.inputmethod.EditorInfo;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class Login extends AppCompatActivity {

    private TextInputLayout tilNim, tilPassword;
    private TextInputEditText etNIM, etPassword;
    private MaterialButton btnLogin, btnFillDemo;
    private TextView tvToRegister;
    private DatabaseHelper dbHelper;

    private final ActivityResultLauncher<Intent> registerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String registeredId = result.getData().getStringExtra("registered_id");
                    if (registeredId != null && !registeredId.isEmpty()) {
                        etNIM.setText(registeredId);
                        etPassword.setText("");
                        tilNim.setError(null);
                        tilPassword.setError(null);
                        etPassword.requestFocus();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        tilNim = findViewById(R.id.tilNimLogin);
        tilPassword = findViewById(R.id.tilPasswordLogin);
        etNIM = findViewById(R.id.etNIMLogin);
        etPassword = findViewById(R.id.etPasswordLogin);
        btnLogin = findViewById(R.id.btnLogin);
        btnFillDemo = findViewById(R.id.btnFillDemo);
        tvToRegister = findViewById(R.id.tvToRegister);

        dbHelper = new DatabaseHelper(this);
        dbHelper.ensureDefaultAdminAccount();

        applyPrefill(getIntent());

        clearErrorOnType(etNIM, tilNim);
        clearErrorOnType(etPassword, tilPassword);

        etPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin();
                return true;
            }
            return false;
        });

        btnLogin.setOnClickListener(v -> attemptLogin());

        btnFillDemo.setOnClickListener(v -> {
            etNIM.setText(DatabaseHelper.DEFAULT_ADMIN_EMAIL);
            etPassword.setText(DatabaseHelper.DEFAULT_ADMIN_PASSWORD);
            tilNim.setError(null);
            tilPassword.setError(null);
            etPassword.setSelection(DatabaseHelper.DEFAULT_ADMIN_PASSWORD.length());
        });

        tvToRegister.setOnClickListener(v -> {
            Intent intent = new Intent(Login.this, Register.class);
            registerLauncher.launch(intent);
        });
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        applyPrefill(intent);
    }

    private void applyPrefill(Intent intent) {
        if (intent == null) return;
        String prefill = intent.getStringExtra("prefill_nim");
        if (prefill != null && !prefill.isEmpty()) {
            etNIM.setText(prefill);
            etPassword.setText("");
            etPassword.requestFocus();
        }
    }

    private void attemptLogin() {
        String identifier = etNIM.getText() != null ? etNIM.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

        boolean valid = true;
        if (identifier.isEmpty()) {
            tilNim.setError("Email atau NIM tidak boleh kosong");
            valid = false;
        }
        if (password.isEmpty()) {
            tilPassword.setError("Kata sandi tidak boleh kosong");
            valid = false;
        }
        if (!valid) {
            return;
        }

        String matchedId = dbHelper.authenticateUser(identifier, password);
        if (matchedId != null) {
            if (!dbHelper.isUserActive(matchedId)) {
                new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                        .setTitle("Akun Dinonaktifkan")
                        .setMessage("Maaf, akun Anda telah dinonaktifkan oleh Administrator Perpustakaan. Silakan hubungi petugas untuk informasi lebih lanjut.")
                        .setPositiveButton("Mengerti", (dialog, which) -> dialog.dismiss())
                        .show();
                return;
            }

            SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
            sharedPreferences.edit().putString("nim", matchedId).apply();

            Toast.makeText(Login.this, "Login berhasil! Selamat datang.", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(Login.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        } else {
            tilPassword.setError("Email/NIM atau kata sandi salah");
        }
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
