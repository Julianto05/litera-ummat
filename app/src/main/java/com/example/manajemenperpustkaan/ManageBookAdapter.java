package com.example.manajemenperpustkaan;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class ManageBookAdapter extends RecyclerView.Adapter<ManageBookAdapter.ViewHolder> {

    public interface OnBookActionListener {
        void onEditBook(Book book);
        void onDeleteBook(Book book);
    }

    private final List<Book> bookList;
    private final OnBookActionListener listener;

    public ManageBookAdapter(List<Book> bookList, OnBookActionListener listener) {
        this.bookList = bookList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_manage_book, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Book book = bookList.get(position);
        Context context = holder.itemView.getContext();

        holder.tvBookTitle.setText(book.getTitle());
        holder.tvBookAuthor.setText(book.getAuthor());
        holder.tvBookCategory.setText(book.getCategory());

        String meta = (book.getShelfCode() != null ? book.getShelfCode() : "Rak A-01") + " • " +
                (book.getYear() != null ? book.getYear() : "2024") + " • " +
                book.getPages() + " hal";
        holder.tvBookMeta.setText(meta);

        if (book.getImageUrl() != null && !book.getImageUrl().trim().isEmpty()) {
            Glide.with(context)
                    .load(book.getImageUrl())
                    .placeholder(book.getFallbackDrawableRes())
                    .error(book.getFallbackDrawableRes())
                    .into(holder.imgBookCover);
        } else {
            Glide.with(context)
                    .load(book.getFallbackDrawableRes())
                    .into(holder.imgBookCover);
        }

        holder.btnEditBook.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditBook(book);
            }
        });

        holder.btnDeleteBook.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteBook(book);
            }
        });
    }

    @Override
    public int getItemCount() {
        return bookList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgBookCover;
        TextView tvBookTitle, tvBookAuthor, tvBookCategory, tvBookMeta;
        ImageButton btnEditBook, btnDeleteBook;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgBookCover = itemView.findViewById(R.id.imgBookCover);
            tvBookTitle = itemView.findViewById(R.id.tvBookTitle);
            tvBookAuthor = itemView.findViewById(R.id.tvBookAuthor);
            tvBookCategory = itemView.findViewById(R.id.tvBookCategory);
            tvBookMeta = itemView.findViewById(R.id.tvBookMeta);
            btnEditBook = itemView.findViewById(R.id.btnEditBook);
            btnDeleteBook = itemView.findViewById(R.id.btnDeleteBook);
        }
    }
}
