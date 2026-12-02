package com.example.manajemenperpustkaan;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.graphics.Insets;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.List;

public class Katalog extends AppCompatActivity {

    private BookAdapter adapter;
    private EditText etSearchBook;
    private ImageButton btnClearSearch;
    private ChipGroup chipGroupCategory;
    private TextView tvResultCount;
    private RecyclerView recyclerView;
    private LinearLayout emptyStateCatalog;
    private DatabaseHelper dbHelper;

    private String currentQuery = "";
    private String currentCategory = "Semua";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_katalog);

        View rootView = findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(insets.left, insets.top, insets.right, insets.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        etSearchBook = findViewById(R.id.etSearchBook);
        btnClearSearch = findViewById(R.id.btnClearSearch);
        chipGroupCategory = findViewById(R.id.chipGroupCategory);
        tvResultCount = findViewById(R.id.tvResultCount);
        recyclerView = findViewById(R.id.recyclerView);
        emptyStateCatalog = findViewById(R.id.emptyStateCatalog);
        MaterialButton btnResetCatalog = findViewById(R.id.btnResetCatalog);
        dbHelper = new DatabaseHelper(this);

        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));

        List<Book> bookList = dbHelper.getAllBooks();
        adapter = new BookAdapter(this, bookList);
        adapter.setOnFilterResultListener(this::updateResultState);
        recyclerView.setAdapter(adapter);
        updateResultState(bookList.size());

        etSearchBook.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentQuery = s != null ? s.toString() : "";
                btnClearSearch.setVisibility(currentQuery.isEmpty() ? View.GONE : View.VISIBLE);
                adapter.filter(currentQuery, currentCategory);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnClearSearch.setOnClickListener(v -> etSearchBook.setText(""));

        chipGroupCategory.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                Chip selectedChip = findViewById(checkedIds.get(0));
                if (selectedChip != null) {
                    currentCategory = selectedChip.getText().toString();
                    adapter.filter(currentQuery, currentCategory);
                }
            }
        });

        btnResetCatalog.setOnClickListener(v -> {
            etSearchBook.setText("");
            chipGroupCategory.check(R.id.chipAll);
        });

        if (getIntent().getBooleanExtra("focus_search", false)) {
            etSearchBook.requestFocus();
        }
    }

    private void updateResultState(int count) {
        if (count == 0) {
            tvResultCount.setText("Tidak ada hasil ditemukan");
            recyclerView.setVisibility(View.GONE);
            emptyStateCatalog.setVisibility(View.VISIBLE);
        } else {
            tvResultCount.setText("Menampilkan " + count + " buku");
            recyclerView.setVisibility(View.VISIBLE);
            emptyStateCatalog.setVisibility(View.GONE);
        }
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
