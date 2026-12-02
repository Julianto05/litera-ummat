package com.example.manajemenperpustkaan;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

public class BookDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_detail);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        TextView titleTextView = findViewById(R.id.detailTitle);
        TextView authorTextView = findViewById(R.id.detailAuthor);
        TextView descriptionTextView = findViewById(R.id.detailDescription);
        TextView categoryTextView = findViewById(R.id.detailCategory);
        TextView shelfTextView = findViewById(R.id.detailShelf);
        TextView pagesTextView = findViewById(R.id.detailPages);
        TextView yearTextView = findViewById(R.id.detailYear);
        ImageView imageView = findViewById(R.id.detailImage);
        MaterialButton tombolRiwayat = findViewById(R.id.tombolRiwayat);
        MaterialButton tombolPinjam = findViewById(R.id.tombolPinjam);

        String title = getIntent().getStringExtra("title");
        String author = getIntent().getStringExtra("author");
        String description = getIntent().getStringExtra("description");
        String imageUrl = getIntent().getStringExtra("imageUrl");
        String category = getIntent().getStringExtra("category");
        String year = getIntent().getStringExtra("year");
        String shelfCode = getIntent().getStringExtra("shelfCode");
        int pages = getIntent().getIntExtra("pages", 240);
        int fallbackRes = getIntent().getIntExtra("fallbackRes", R.drawable.baseline_book_24);

        titleTextView.setText(title != null ? title : "Judul Buku");
        authorTextView.setText(author != null ? "Oleh " + author : "Penulis tidak diketahui");
        descriptionTextView.setText(description != null ? description : "Tidak ada deskripsi.");
        categoryTextView.setText(category != null && !category.isEmpty() ? category : "Umum");
        shelfTextView.setText(shelfCode != null && !shelfCode.isEmpty() ? shelfCode : "Rak A-01");
        pagesTextView.setText(pages + " hal");
        yearTextView.setText(year != null && !year.isEmpty() ? year : "2024");

        if (imageUrl != null && !imageUrl.trim().isEmpty()) {
            Glide.with(this)
                    .load(imageUrl)
                    .placeholder(fallbackRes)
                    .error(fallbackRes)
                    .into(imageView);
        } else {
            Glide.with(this)
                    .load(fallbackRes)
                    .into(imageView);
        }

        tombolRiwayat.setOnClickListener(v -> {
            Intent intent = new Intent(BookDetailActivity.this, Riwayat.class);
            startActivity(intent);
        });

        tombolPinjam.setOnClickListener(v -> {
            Intent intent = new Intent(BookDetailActivity.this, Peminjaman.class);
            intent.putExtra("title", title);
            startActivity(intent);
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
