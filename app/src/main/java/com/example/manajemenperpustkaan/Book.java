package com.example.manajemenperpustkaan;

import androidx.annotation.DrawableRes;

public class Book {
    private final String title;
    private final String author;
    private final String description;
    private final String imageUrl;
    private final String category;
    private final String year;
    private final int pages;
    private final String shelfCode;
    @DrawableRes
    private final int fallbackDrawableRes;

    public Book(String title, String author, String description, String imageUrl) {
        this(title, author, description, imageUrl, "Umum", "2024", 240, "Rak A-01", R.drawable.baseline_book_24);
    }

    public Book(
            String title,
            String author,
            String description,
            String imageUrl,
            String category,
            String year,
            int pages,
            String shelfCode,
            @DrawableRes int fallbackDrawableRes
    ) {
        this.title = title;
        this.author = author;
        this.description = description;
        this.imageUrl = imageUrl;
        this.category = category;
        this.year = year;
        this.pages = pages;
        this.shelfCode = shelfCode;
        this.fallbackDrawableRes = fallbackDrawableRes;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getDescription() {
        return description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getCategory() {
        return category;
    }

    public String getYear() {
        return year;
    }

    public int getPages() {
        return pages;
    }

    public String getShelfCode() {
        return shelfCode;
    }

    @DrawableRes
    public int getFallbackDrawableRes() {
        return fallbackDrawableRes;
    }
}
