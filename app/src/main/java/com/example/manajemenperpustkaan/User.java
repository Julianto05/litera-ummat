package com.example.manajemenperpustkaan;

public class User {
    private String nim;
    private String nama;
    private String fakultas;
    private String prodi;
    private String angkatan;
    private String noWa;
    private String role;
    private boolean active;

    public User(String nim, String nama, String fakultas, String prodi) {
        this(nim, nama, fakultas, prodi, "", "", "mahasiswa", true);
    }

    public User(String nim, String nama, String fakultas, String prodi, String angkatan) {
        this(nim, nama, fakultas, prodi, angkatan, "", "mahasiswa", true);
    }

    public User(String nim, String nama, String fakultas, String prodi, String angkatan, String noWa, String role, boolean active) {
        this.nim = nim;
        this.nama = nama;
        this.fakultas = fakultas;
        this.prodi = prodi;
        this.angkatan = angkatan;
        this.noWa = noWa;
        this.role = role != null ? role : "mahasiswa";
        this.active = active;
    }

    public String getNim() {
        return nim;
    }

    public String getNama() {
        return nama;
    }

    public String getFakultas() {
        return fakultas;
    }

    public String getProdi() {
        return prodi;
    }

    public String getAngkatan() {
        return angkatan != null ? angkatan : "";
    }

    public String getNoWa() {
        return noWa != null ? noWa : "";
    }

    public String getRole() {
        return role != null ? role : "mahasiswa";
    }

    public boolean isActive() {
        return active;
    }

    public boolean isAdmin() {
        if ("admin".equalsIgnoreCase(role)) {
            return true;
        }
        if (nim != null) {
            String lower = nim.toLowerCase().trim();
            return lower.equals("admin@gmail.com") || lower.startsWith("admin");
        }
        return false;
    }
}
