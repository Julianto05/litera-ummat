package com.example.manajemenperpustkaan;

public class PeminjamanModel {
    private int id;
    private String judulBuku;
    private String namaPeminjam;
    private String tanggalPeminjaman;
    private String tanggalPengembalian;
    private String status;

    public PeminjamanModel(int id, String judulBuku, String namaPeminjam, String tanggalPeminjaman, String tanggalPengembalian, String status) {
        this.id = id;
        this.judulBuku = judulBuku;
        this.namaPeminjam = namaPeminjam;
        this.tanggalPeminjaman = tanggalPeminjaman;
        this.tanggalPengembalian = tanggalPengembalian;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public String getJudulBuku() {
        return judulBuku;
    }

    public String getNamaPeminjam() {
        return namaPeminjam;
    }

    public String getTanggalPeminjaman() {
        return tanggalPeminjaman;
    }

    public String getTanggalPengembalian() {
        return tanggalPengembalian;
    }

    public String getStatus() {
        return status;
    }
}
