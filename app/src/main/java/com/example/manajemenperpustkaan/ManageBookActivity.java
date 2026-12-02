package com.example.manajemenperpustkaan;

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

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ManageBookActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private RecyclerView rvManageBooks;
    private TextView tvTotalBooksCount;
    private EditText etSearchManageBooks;
    private LinearLayout emptyStateManageBooks;
    private FloatingActionButton fabAddBook;

    private ManageBookAdapter adapter;
    private final List<Book> allBooksList = new ArrayList<>();
    private final List<Book> filteredBooksList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_manage_book);

        View rootView = findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(insets.left, insets.top, insets.right, insets.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        dbHelper = new DatabaseHelper(this);

        tvTotalBooksCount = findViewById(R.id.tvTotalBooksCount);
        etSearchManageBooks = findViewById(R.id.etSearchManageBooks);
        rvManageBooks = findViewById(R.id.rvManageBooks);
        emptyStateManageBooks = findViewById(R.id.emptyStateManageBooks);
        fabAddBook = findViewById(R.id.fabAddBook);

        rvManageBooks.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ManageBookAdapter(filteredBooksList, new ManageBookAdapter.OnBookActionListener() {
            @Override
            public void onEditBook(Book book) {
                showAddEditBookDialog(book);
            }

            @Override
            public void onDeleteBook(Book book) {
                confirmDeleteBook(book);
            }
        });
        rvManageBooks.setAdapter(adapter);

        etSearchManageBooks.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilter(s != null ? s.toString() : "");
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        fabAddBook.setOnClickListener(v -> showAddEditBookDialog(null));

        loadBooksData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBooksData();
    }

    private void loadBooksData() {
        allBooksList.clear();
        List<Book> data = dbHelper.getAllBooks();
        if (data != null) {
            allBooksList.addAll(data);
        }
        tvTotalBooksCount.setText(String.valueOf(allBooksList.size()));
        applyFilter(etSearchManageBooks.getText() != null ? etSearchManageBooks.getText().toString() : "");
    }

    private void applyFilter(String query) {
        filteredBooksList.clear();
        String q = query.trim().toLowerCase(Locale.ROOT);

        for (Book book : allBooksList) {
            String title = book.getTitle() != null ? book.getTitle().toLowerCase(Locale.ROOT) : "";
            String author = book.getAuthor() != null ? book.getAuthor().toLowerCase(Locale.ROOT) : "";
            String shelf = book.getShelfCode() != null ? book.getShelfCode().toLowerCase(Locale.ROOT) : "";
            String cat = book.getCategory() != null ? book.getCategory().toLowerCase(Locale.ROOT) : "";

            if (q.isEmpty() || title.contains(q) || author.contains(q) || shelf.contains(q) || cat.contains(q)) {
                filteredBooksList.add(book);
            }
        }

        adapter.notifyDataSetChanged();

        if (filteredBooksList.isEmpty()) {
            rvManageBooks.setVisibility(View.GONE);
            emptyStateManageBooks.setVisibility(View.VISIBLE);
        } else {
            rvManageBooks.setVisibility(View.VISIBLE);
            emptyStateManageBooks.setVisibility(View.GONE);
        }
    }

    private void showAddEditBookDialog(Book existingBook) {
        boolean isEdit = existingBook != null;

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_edit_book, null);
        TextView tvDialogTitle = dialogView.findViewById(R.id.tvDialogTitle);
        TextInputLayout tilJudul = dialogView.findViewById(R.id.tilJudul);
        TextInputLayout tilPenulis = dialogView.findViewById(R.id.tilPenulis);

        TextInputEditText etJudul = dialogView.findViewById(R.id.etJudul);
        TextInputEditText etPenulis = dialogView.findViewById(R.id.etPenulis);
        AutoCompleteTextView etKategori = dialogView.findViewById(R.id.etKategori);
        TextInputEditText etRak = dialogView.findViewById(R.id.etRak);
        TextInputEditText etTahun = dialogView.findViewById(R.id.etTahun);
        TextInputEditText etHalaman = dialogView.findViewById(R.id.etHalaman);
        TextInputEditText etGambarUrl = dialogView.findViewById(R.id.etGambarUrl);
        TextInputEditText etSinopsis = dialogView.findViewById(R.id.etSinopsis);
        MaterialButton btnSimpanBookDialog = dialogView.findViewById(R.id.btnSimpanBookDialog);

        String[] categories = {"Pemrograman", "Manajemen", "Statistika", "Desain", "Fiksi", "Sains", "Umum"};
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, categories);
        etKategori.setAdapter(catAdapter);

        if (isEdit) {
            tvDialogTitle.setText("Edit Koleksi Buku");
            etJudul.setText(existingBook.getTitle());
            etPenulis.setText(existingBook.getAuthor());
            etKategori.setText(existingBook.getCategory(), false);
            etRak.setText(existingBook.getShelfCode());
            etTahun.setText(existingBook.getYear());
            etHalaman.setText(String.valueOf(existingBook.getPages()));
            etGambarUrl.setText(existingBook.getImageUrl());
            etSinopsis.setText(existingBook.getDescription());
            btnSimpanBookDialog.setText("Perbarui Buku");
        } else {
            tvDialogTitle.setText("Tambah Koleksi Buku");
            btnSimpanBookDialog.setText("Simpan Buku Baru");
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setView(dialogView)
                .create();

        btnSimpanBookDialog.setOnClickListener(v -> {
            String judul = etJudul.getText() != null ? etJudul.getText().toString().trim() : "";
            String penulis = etPenulis.getText() != null ? etPenulis.getText().toString().trim() : "";
            String kategori = etKategori.getText() != null ? etKategori.getText().toString().trim() : "";
            String rak = etRak.getText() != null ? etRak.getText().toString().trim() : "";
            String tahun = etTahun.getText() != null ? etTahun.getText().toString().trim() : "";
            String halamanStr = etHalaman.getText() != null ? etHalaman.getText().toString().trim() : "";
            String gambarUrl = etGambarUrl.getText() != null ? etGambarUrl.getText().toString().trim() : "";
            String sinopsis = etSinopsis.getText() != null ? etSinopsis.getText().toString().trim() : "";

            boolean valid = true;
            if (judul.isEmpty()) {
                tilJudul.setError("Judul buku wajib diisi");
                valid = false;
            } else tilJudul.setError(null);

            if (penulis.isEmpty()) {
                tilPenulis.setError("Penulis wajib diisi");
                valid = false;
            } else tilPenulis.setError(null);

            if (!valid) return;

            int halaman = 200;
            if (!halamanStr.isEmpty()) {
                try {
                    halaman = Integer.parseInt(halamanStr);
                } catch (NumberFormatException ignored) {}
            }

            Book newBook = new Book(
                    judul,
                    penulis,
                    sinopsis.isEmpty() ? "Buku koleksi Perpustakaan UMMAT." : sinopsis,
                    gambarUrl,
                    kategori.isEmpty() ? "Umum" : kategori,
                    tahun.isEmpty() ? "2024" : tahun,
                    halaman,
                    rak.isEmpty() ? "Rak A-01" : rak,
                    R.drawable.baseline_book_24
            );

            if (isEdit) {
                dbHelper.updateBook(existingBook.getTitle(), newBook);
                Snackbar.make(findViewById(android.R.id.content), "Buku berhasil diperbarui!", Snackbar.LENGTH_SHORT).show();
            } else {
                dbHelper.insertBook(newBook);
                Snackbar.make(findViewById(android.R.id.content), "Buku baru berhasil ditambahkan!", Snackbar.LENGTH_SHORT).show();
            }

            dialog.dismiss();
            loadBooksData();
        });

        dialog.show();
    }

    private void confirmDeleteBook(Book book) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Hapus Koleksi Buku")
                .setMessage("Apakah Anda yakin ingin menghapus buku \"" + book.getTitle() + "\" dari katalog?")
                .setPositiveButton("Hapus", (dialog, which) -> {
                    dbHelper.deleteBook(book.getTitle());
                    loadBooksData();
                    Snackbar.make(findViewById(android.R.id.content), "Buku \"" + book.getTitle() + "\" berhasil dihapus.", Snackbar.LENGTH_SHORT).show();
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
