package com.example.manajemenperpustkaan;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BookAdapter extends RecyclerView.Adapter<BookAdapter.BookViewHolder> {

    public interface OnFilterResultListener {
        void onFilterResult(int count);
    }

    private final Context context;
    private final List<Book> bookList;
    private final List<Book> filteredList;
    private OnFilterResultListener filterResultListener;

    public BookAdapter(Context context, List<Book> bookList) {
        this.context = context;
        this.bookList = bookList;
        this.filteredList = new ArrayList<>(bookList);
    }

    public void setOnFilterResultListener(OnFilterResultListener listener) {
        this.filterResultListener = listener;
    }

    @NonNull
    @Override
    public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_book, parent, false);
        return new BookViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
        Book book = filteredList.get(position);
        holder.titleTextView.setText(book.getTitle());
        holder.authorTextView.setText("Oleh " + book.getAuthor());
        holder.categoryBadge.setText(book.getCategory());
        holder.previewTextView.setText(book.getDescription());
        holder.metaTextView.setText(book.getShelfCode() + " • " + book.getYear() + " • " + book.getPages() + " hal");

        String imageUrl = book.getImageUrl();
        if (imageUrl != null && !imageUrl.trim().isEmpty()) {
            Glide.with(context)
                    .load(imageUrl)
                    .placeholder(book.getFallbackDrawableRes())
                    .error(book.getFallbackDrawableRes())
                    .into(holder.bookImageView);
        } else {
            Glide.with(context)
                    .load(book.getFallbackDrawableRes())
                    .into(holder.bookImageView);
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, BookDetailActivity.class);
            intent.putExtra("title", book.getTitle());
            intent.putExtra("author", book.getAuthor());
            intent.putExtra("description", book.getDescription());
            intent.putExtra("imageUrl", book.getImageUrl());
            intent.putExtra("category", book.getCategory());
            intent.putExtra("year", book.getYear());
            intent.putExtra("pages", book.getPages());
            intent.putExtra("shelfCode", book.getShelfCode());
            intent.putExtra("fallbackRes", book.getFallbackDrawableRes());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return filteredList.size();
    }

    public void filter(String query) {
        filter(query, "Semua");
    }

    public void filter(String query, String category) {
        filteredList.clear();
        String lowerQuery = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        boolean filterByCategory = category != null && !category.equalsIgnoreCase("Semua");

        for (Book book : bookList) {
            boolean matchesCategory = !filterByCategory || book.getCategory().equalsIgnoreCase(category);
            boolean matchesQuery = lowerQuery.isEmpty()
                    || book.getTitle().toLowerCase(Locale.ROOT).contains(lowerQuery)
                    || book.getAuthor().toLowerCase(Locale.ROOT).contains(lowerQuery)
                    || book.getCategory().toLowerCase(Locale.ROOT).contains(lowerQuery);

            if (matchesCategory && matchesQuery) {
                filteredList.add(book);
            }
        }

        notifyDataSetChanged();
        if (filterResultListener != null) {
            filterResultListener.onFilterResult(filteredList.size());
        }
    }

    public static class BookViewHolder extends RecyclerView.ViewHolder {
        TextView titleTextView, authorTextView, categoryBadge, previewTextView, metaTextView;
        ImageView bookImageView;

        public BookViewHolder(@NonNull View itemView) {
            super(itemView);
            titleTextView = itemView.findViewById(R.id.titleTextView);
            authorTextView = itemView.findViewById(R.id.authorTextView);
            categoryBadge = itemView.findViewById(R.id.tvCategoryBadge);
            previewTextView = itemView.findViewById(R.id.tvBookPreview);
            metaTextView = itemView.findViewById(R.id.tvBookMeta);
            bookImageView = itemView.findViewById(R.id.bookImage);
        }
    }
}
