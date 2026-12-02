package com.example.manajemenperpustkaan;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.List;

public class RiwayatAdapter extends RecyclerView.Adapter<RiwayatAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onDeleteClick(PeminjamanModel peminjaman);
        void onReturnClick(PeminjamanModel peminjaman);
        void onWaClick(PeminjamanModel peminjaman);
    }

    private final List<PeminjamanModel> riwayatList;
    private final boolean isAdmin;
    private final OnItemClickListener listener;

    public RiwayatAdapter(List<PeminjamanModel> riwayatList, boolean isAdmin, OnItemClickListener listener) {
        this.riwayatList = riwayatList;
        this.isAdmin = isAdmin;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_riwayat, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PeminjamanModel peminjaman = riwayatList.get(position);
        Context context = holder.itemView.getContext();

        holder.judulBuku.setText(peminjaman.getJudulBuku());
        holder.namaPeminjam.setText(peminjaman.getNamaPeminjam());
        holder.tanggalPinjam.setText(peminjaman.getTanggalPeminjaman());
        String tglKembali = peminjaman.getTanggalPengembalian();
        holder.tanggalKembali.setText(tglKembali != null && !tglKembali.isEmpty() ? tglKembali : "-");

        String status = peminjaman.getStatus() != null ? peminjaman.getStatus() : "Dipinjam";
        boolean isReturned = "Dikembalikan".equalsIgnoreCase(status);
        boolean isPending = "Menunggu Persetujuan".equalsIgnoreCase(status);
        holder.statusPeminjaman.setText(status);

        if (isReturned) {
            holder.statusAccentBar.setBackgroundColor(ContextCompat.getColor(context, R.color.brand_teal));
            holder.statusPeminjaman.setBackgroundResource(R.drawable.bg_badge_teal);
            holder.statusPeminjaman.setTextColor(ContextCompat.getColor(context, R.color.brand_teal));
            holder.btnKembalikan.setVisibility(View.GONE);
            holder.btnWaReminder.setVisibility(View.GONE);
            holder.btnHapus.setVisibility(View.VISIBLE);
        } else if (isPending) {
            holder.statusAccentBar.setBackgroundColor(ContextCompat.getColor(context, R.color.brand_blue));
            holder.statusPeminjaman.setBackgroundResource(R.drawable.bg_badge_blue);
            holder.statusPeminjaman.setTextColor(ContextCompat.getColor(context, R.color.brand_blue));

            if (isAdmin) {
                holder.btnKembalikan.setVisibility(View.VISIBLE);
                holder.btnKembalikan.setText("Setujui Pengembalian");
                holder.btnKembalikan.setEnabled(true);
                holder.btnWaReminder.setVisibility(View.VISIBLE);
                holder.btnHapus.setVisibility(View.VISIBLE);
            } else {
                holder.btnKembalikan.setVisibility(View.VISIBLE);
                holder.btnKembalikan.setText("Menunggu Persetujuan");
                holder.btnKembalikan.setEnabled(false);
                holder.btnWaReminder.setVisibility(View.GONE);
                holder.btnHapus.setVisibility(View.GONE);
            }
        } else {
            // Dipinjam
            holder.statusAccentBar.setBackgroundColor(ContextCompat.getColor(context, R.color.brand_amber));
            holder.statusPeminjaman.setBackgroundResource(R.drawable.bg_badge_amber);
            holder.statusPeminjaman.setTextColor(ContextCompat.getColor(context, R.color.brand_amber));

            if (isAdmin) {
                holder.btnKembalikan.setVisibility(View.VISIBLE);
                holder.btnKembalikan.setText("Setujui Pengembalian");
                holder.btnKembalikan.setEnabled(true);
                holder.btnWaReminder.setVisibility(View.VISIBLE);
                holder.btnHapus.setVisibility(View.VISIBLE);
            } else {
                holder.btnKembalikan.setVisibility(View.VISIBLE);
                holder.btnKembalikan.setText("Ajukan Pengembalian");
                holder.btnKembalikan.setEnabled(true);
                holder.btnWaReminder.setVisibility(View.GONE);
                holder.btnHapus.setVisibility(View.GONE);
            }
        }

        holder.btnKembalikan.setOnClickListener(v -> {
            if (listener != null) {
                listener.onReturnClick(peminjaman);
            }
        });

        holder.btnWaReminder.setOnClickListener(v -> {
            if (listener != null) {
                listener.onWaClick(peminjaman);
            }
        });

        holder.btnHapus.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(peminjaman);
            }
        });
    }

    @Override
    public int getItemCount() {
        return riwayatList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        View statusAccentBar;
        TextView judulBuku, namaPeminjam, tanggalPinjam, tanggalKembali, statusPeminjaman;
        MaterialButton btnKembalikan, btnWaReminder, btnHapus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            statusAccentBar = itemView.findViewById(R.id.statusAccentBar);
            judulBuku = itemView.findViewById(R.id.listJudul);
            namaPeminjam = itemView.findViewById(R.id.listNama);
            tanggalPinjam = itemView.findViewById(R.id.listTglPinjam);
            tanggalKembali = itemView.findViewById(R.id.listTglKembali);
            statusPeminjaman = itemView.findViewById(R.id.listStatus);
            btnKembalikan = itemView.findViewById(R.id.btnKembalikan);
            btnWaReminder = itemView.findViewById(R.id.btnWaReminder);
            btnHapus = itemView.findViewById(R.id.btnHapus);
        }
    }
}
