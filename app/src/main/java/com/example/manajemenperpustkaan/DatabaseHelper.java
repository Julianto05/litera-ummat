package com.example.manajemenperpustkaan;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "litera.db";
    private static final int DATABASE_VERSION = 9;

    public static final String DEFAULT_ADMIN_EMAIL = "admin@gmail.com";
    public static final String DEFAULT_ADMIN_PASSWORD = "admin123";

    // Tabel User
    public static final String TABLE_USER = "user";
    public static final String COLUMN_NIM = "nim";
    public static final String COLUMN_NAMA = "nama";
    public static final String COLUMN_PASSWORD = "password";
    public static final String COLUMN_FAKULTAS = "fakultas";
    public static final String COLUMN_PRODI = "prodi";
    public static final String COLUMN_ANGKATAN = "angkatan";
    public static final String COLUMN_NO_WA = "no_wa";
    public static final String COLUMN_ROLE = "role";
    public static final String COLUMN_IS_ACTIVE = "is_active";

    // Tabel Peminjaman
    public static final String TABLE_PEMINJAMAN = "peminjaman";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_JUDUL_BUKU = "judul_buku";
    public static final String COLUMN_NAMA_PEMINJAM = "nama_peminjam";
    public static final String COLUMN_TANGGAL_PEMINJAMAN = "tanggal_peminjaman";
    public static final String COLUMN_TANGGAL_PENGEMBALIAN = "tanggal_pengembalian";
    public static final String COLUMN_STATUS = "status";

    // Tabel Buku
    public static final String TABLE_BUKU = "buku";
    public static final String COLUMN_BUKU_ID = "id_buku";
    public static final String COLUMN_BUKU_JUDUL = "judul";
    public static final String COLUMN_BUKU_PENULIS = "penulis";
    public static final String COLUMN_BUKU_SINOPSIS = "sinopsis";
    public static final String COLUMN_BUKU_GAMBAR_URL = "gambar_url";
    public static final String COLUMN_BUKU_KATEGORI = "kategori";
    public static final String COLUMN_BUKU_TAHUN = "tahun";
    public static final String COLUMN_BUKU_HALAMAN = "halaman";
    public static final String COLUMN_BUKU_RAK = "rak";
    public static final String COLUMN_BUKU_RESOURCE_ID = "resource_id";

    private static final String TABLE_USER_CREATE =
            "CREATE TABLE IF NOT EXISTS " + TABLE_USER + " (" +
                    COLUMN_NIM + " TEXT PRIMARY KEY, " +
                    COLUMN_NAMA + " TEXT, " +
                    COLUMN_PASSWORD + " TEXT, " +
                    COLUMN_FAKULTAS + " TEXT, " +
                    COLUMN_PRODI + " TEXT, " +
                    COLUMN_ANGKATAN + " TEXT, " +
                    COLUMN_NO_WA + " TEXT, " +
                    COLUMN_ROLE + " TEXT DEFAULT 'mahasiswa', " +
                    COLUMN_IS_ACTIVE + " INTEGER DEFAULT 1);";

    private static final String TABLE_PEMINJAMAN_CREATE =
            "CREATE TABLE IF NOT EXISTS " + TABLE_PEMINJAMAN + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_JUDUL_BUKU + " TEXT, " +
                    COLUMN_NAMA_PEMINJAM + " TEXT, " +
                    COLUMN_TANGGAL_PEMINJAMAN + " TEXT, " +
                    COLUMN_TANGGAL_PENGEMBALIAN + " TEXT, " +
                    COLUMN_STATUS + " TEXT DEFAULT 'Dipinjam');";

    private static final String TABLE_BUKU_CREATE =
            "CREATE TABLE IF NOT EXISTS " + TABLE_BUKU + " (" +
                    COLUMN_BUKU_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_BUKU_JUDUL + " TEXT, " +
                    COLUMN_BUKU_PENULIS + " TEXT, " +
                    COLUMN_BUKU_SINOPSIS + " TEXT, " +
                    COLUMN_BUKU_GAMBAR_URL + " TEXT, " +
                    COLUMN_BUKU_KATEGORI + " TEXT, " +
                    COLUMN_BUKU_TAHUN + " TEXT, " +
                    COLUMN_BUKU_HALAMAN + " INTEGER, " +
                    COLUMN_BUKU_RAK + " TEXT, " +
                    COLUMN_BUKU_RESOURCE_ID + " INTEGER);";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(TABLE_USER_CREATE);
        db.execSQL(TABLE_PEMINJAMAN_CREATE);
        db.execSQL(TABLE_BUKU_CREATE);
        seedDefaultAdmin(db);
        seedDefaultBooks(db);
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        if (!db.isReadOnly()) {
            seedDefaultAdmin(db);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        try {
            db.execSQL("ALTER TABLE " + TABLE_USER + " ADD COLUMN " + COLUMN_FAKULTAS + " TEXT;");
        } catch (Exception ignored) {}
        try {
            db.execSQL("ALTER TABLE " + TABLE_USER + " ADD COLUMN " + COLUMN_PRODI + " TEXT;");
        } catch (Exception ignored) {}
        try {
            db.execSQL("ALTER TABLE " + TABLE_USER + " ADD COLUMN " + COLUMN_ANGKATAN + " TEXT;");
        } catch (Exception ignored) {}
        try {
            db.execSQL("ALTER TABLE " + TABLE_USER + " ADD COLUMN " + COLUMN_NO_WA + " TEXT;");
        } catch (Exception ignored) {}
        try {
            db.execSQL("ALTER TABLE " + TABLE_USER + " ADD COLUMN " + COLUMN_ROLE + " TEXT DEFAULT 'mahasiswa';");
        } catch (Exception ignored) {}
        try {
            db.execSQL("ALTER TABLE " + TABLE_USER + " ADD COLUMN " + COLUMN_IS_ACTIVE + " INTEGER DEFAULT 1;");
        } catch (Exception ignored) {}

        try {
            db.execSQL(TABLE_BUKU_CREATE);
            seedDefaultBooks(db);
        } catch (Exception ignored) {}

        seedDefaultAdmin(db);
    }

    private void seedDefaultAdmin(SQLiteDatabase db) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_NIM, DEFAULT_ADMIN_EMAIL);
        values.put(COLUMN_NAMA, "Administrator");
        values.put(COLUMN_PASSWORD, DEFAULT_ADMIN_PASSWORD);
        values.put(COLUMN_FAKULTAS, "Perpustakaan Pusat");
        values.put(COLUMN_PRODI, "Admin LITERA UMMAT");
        values.put(COLUMN_ANGKATAN, "-");
        values.put(COLUMN_ROLE, "admin");
        values.put(COLUMN_IS_ACTIVE, 1);
        db.insertWithOnConflict(TABLE_USER, null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public void ensureDefaultAdminAccount() {
        SQLiteDatabase db = this.getWritableDatabase();
        seedDefaultAdmin(db);
        db.close();
    }

    private void seedDefaultBooks(SQLiteDatabase db) {
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_BUKU, null);
            if (cursor.moveToFirst()) {
                int count = cursor.getInt(0);
                if (count == 0) {
                    List<Book> initialBooks = BookCatalogData.getBooks();
                    for (Book book : initialBooks) {
                        insertBookInternal(db, book);
                    }
                }
            }
        } catch (Exception ignored) {
        } finally {
            if (cursor != null) cursor.close();
        }
    }

    private void insertBookInternal(SQLiteDatabase db, Book book) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_BUKU_JUDUL, book.getTitle());
        values.put(COLUMN_BUKU_PENULIS, book.getAuthor());
        values.put(COLUMN_BUKU_SINOPSIS, book.getDescription());
        values.put(COLUMN_BUKU_GAMBAR_URL, book.getImageUrl());
        values.put(COLUMN_BUKU_KATEGORI, book.getCategory());
        values.put(COLUMN_BUKU_TAHUN, book.getYear());
        values.put(COLUMN_BUKU_HALAMAN, book.getPages());
        values.put(COLUMN_BUKU_RAK, book.getShelfCode());
        values.put(COLUMN_BUKU_RESOURCE_ID, book.getFallbackDrawableRes());
        db.insert(TABLE_BUKU, null, values);
    }

    public void insertBook(Book book) {
        SQLiteDatabase db = this.getWritableDatabase();
        insertBookInternal(db, book);
        db.close();
    }

    public void updateBook(String oldTitle, Book book) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_BUKU_JUDUL, book.getTitle());
        values.put(COLUMN_BUKU_PENULIS, book.getAuthor());
        values.put(COLUMN_BUKU_SINOPSIS, book.getDescription());
        values.put(COLUMN_BUKU_GAMBAR_URL, book.getImageUrl());
        values.put(COLUMN_BUKU_KATEGORI, book.getCategory());
        values.put(COLUMN_BUKU_TAHUN, book.getYear());
        values.put(COLUMN_BUKU_HALAMAN, book.getPages());
        values.put(COLUMN_BUKU_RAK, book.getShelfCode());
        values.put(COLUMN_BUKU_RESOURCE_ID, book.getFallbackDrawableRes());
        db.update(TABLE_BUKU, values, "LOWER(" + COLUMN_BUKU_JUDUL + ") = LOWER(?)", new String[]{oldTitle.trim()});
        db.close();
    }

    public void deleteBook(String title) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_BUKU, "LOWER(" + COLUMN_BUKU_JUDUL + ") = LOWER(?)", new String[]{title.trim()});
        db.close();
    }

    public List<Book> getAllBooks() {
        List<Book> bookList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT * FROM " + TABLE_BUKU + " ORDER BY " + COLUMN_BUKU_JUDUL + " ASC", null);
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    Book book = new Book(
                            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BUKU_JUDUL)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BUKU_PENULIS)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BUKU_SINOPSIS)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BUKU_GAMBAR_URL)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BUKU_KATEGORI)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BUKU_TAHUN)),
                            cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BUKU_HALAMAN)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BUKU_RAK)),
                            cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BUKU_RESOURCE_ID))
                    );
                    bookList.add(book);
                } while (cursor.moveToNext());
            }
        } catch (Exception ignored) {
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return bookList;
    }

    public void insertPeminjaman(String judulBuku, String namaPeminjam, String tanggalPeminjaman, String tanggalPengembalian) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_JUDUL_BUKU, judulBuku);
        values.put(COLUMN_NAMA_PEMINJAM, namaPeminjam);
        values.put(COLUMN_TANGGAL_PEMINJAMAN, tanggalPeminjaman);
        values.put(COLUMN_TANGGAL_PENGEMBALIAN, tanggalPengembalian);
        values.put(COLUMN_STATUS, "Dipinjam");

        db.insert(TABLE_PEMINJAMAN, null, values);
        db.close();
    }

    public List<PeminjamanModel> getRiwayatPeminjaman(String userNameFilter, boolean isAdmin) {
        List<PeminjamanModel> riwayatList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = null;
        try {
            if (isAdmin) {
                cursor = db.rawQuery("SELECT * FROM " + TABLE_PEMINJAMAN + " ORDER BY " + COLUMN_ID + " DESC", null);
            } else {
                cursor = db.rawQuery("SELECT * FROM " + TABLE_PEMINJAMAN + " WHERE LOWER(" + COLUMN_NAMA_PEMINJAM + ") = LOWER(?) ORDER BY " + COLUMN_ID + " DESC", new String[]{userNameFilter});
            }

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    PeminjamanModel peminjaman = new PeminjamanModel(
                            cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_JUDUL_BUKU)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAMA_PEMINJAM)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TANGGAL_PEMINJAMAN)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TANGGAL_PENGEMBALIAN)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS))
                    );
                    riwayatList.add(peminjaman);
                } while (cursor.moveToNext());
            }
        } catch (Exception ignored) {
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return riwayatList;
    }

    public void updateStatusPeminjaman(int id, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_STATUS, status);
        db.update(TABLE_PEMINJAMAN, values, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    public void deletePeminjaman(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_PEMINJAMAN, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    public int getActiveLoanCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        int count = 0;
        try {
            cursor = db.rawQuery(
                    "SELECT COUNT(*) FROM " + TABLE_PEMINJAMAN + " WHERE " + COLUMN_STATUS + " = ?",
                    new String[]{"Dipinjam"}
            );
            if (cursor != null && cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
        } catch (Exception ignored) {
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return count;
    }

    public int getStudentActiveLoanCount(String studentName) {
        if (studentName == null || studentName.trim().isEmpty()) return 0;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        int count = 0;
        try {
            cursor = db.rawQuery(
                    "SELECT COUNT(*) FROM " + TABLE_PEMINJAMAN + " WHERE LOWER(" + COLUMN_NAMA_PEMINJAM + ") = LOWER(?) AND (" + COLUMN_STATUS + " = ? OR " + COLUMN_STATUS + " = ?)",
                    new String[]{studentName.trim(), "Dipinjam", "Menunggu Persetujuan"}
            );
            if (cursor != null && cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
        } catch (Exception ignored) {
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return count;
    }

    public int getTotalLoanCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        int count = 0;
        try {
            cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_PEMINJAMAN, null);
            if (cursor != null && cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
        } catch (Exception ignored) {
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return count;
    }

    public boolean isNimExists(String identifier) {
        if (identifier == null || identifier.trim().isEmpty()) {
            return false;
        }
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        boolean exists = false;
        try {
            cursor = db.rawQuery(
                    "SELECT " + COLUMN_NIM + " FROM " + TABLE_USER + " WHERE LOWER(" + COLUMN_NIM + ") = LOWER(?)",
                    new String[]{identifier.trim()}
            );
            exists = cursor != null && cursor.moveToFirst();
        } catch (Exception ignored) {
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return exists;
    }

    public boolean insertUser(String identifier, String nama, String password, String fakultas, String prodi) {
        return insertUser(identifier, nama, password, fakultas, prodi, "");
    }

    public boolean insertUser(String identifier, String nama, String password, String fakultas, String prodi, String angkatan) {
        return insertUser(identifier, nama, password, fakultas, prodi, angkatan, "");
    }

    public boolean insertUser(String identifier, String nama, String password, String fakultas, String prodi, String angkatan, String noWa) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NIM, identifier.trim());
        values.put(COLUMN_NAMA, nama.trim());
        values.put(COLUMN_PASSWORD, password);
        values.put(COLUMN_FAKULTAS, fakultas.trim());
        values.put(COLUMN_PRODI, prodi.trim());
        values.put(COLUMN_ANGKATAN, angkatan.trim());
        values.put(COLUMN_NO_WA, noWa.trim());
        values.put(COLUMN_ROLE, "mahasiswa");
        values.put(COLUMN_IS_ACTIVE, 1);
        long rowId = db.insert(TABLE_USER, null, values);
        db.close();
        return rowId != -1;
    }

    public String authenticateUser(String identifier, String password) {
        if (identifier == null || password == null) {
            return null;
        }
        SQLiteDatabase db = this.getWritableDatabase();
        seedDefaultAdmin(db);
        Cursor cursor = null;
        String matchedId = null;
        try {
            String query = "SELECT " + COLUMN_NIM + " FROM " + TABLE_USER +
                    " WHERE LOWER(" + COLUMN_NIM + ") = LOWER(?) AND " + COLUMN_PASSWORD + " = ?";
            cursor = db.rawQuery(query, new String[]{identifier.trim(), password});
            if (cursor != null && cursor.moveToFirst()) {
                matchedId = cursor.getString(0);
            }
        } catch (Exception ignored) {
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return matchedId;
    }

    public boolean checkLogin(String identifier, String password) {
        return authenticateUser(identifier, password) != null;
    }

    public User getUser(String identifier) {
        if (identifier == null || identifier.trim().isEmpty()) {
            return null;
        }
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery(
                    "SELECT * FROM " + TABLE_USER + " WHERE LOWER(" + COLUMN_NIM + ") = LOWER(?)",
                    new String[]{identifier.trim()}
            );

            if (cursor != null && cursor.moveToFirst()) {
                String nim = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NIM));
                String nama = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAMA));
                String fakultas = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FAKULTAS));
                String prodi = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODI));
                int angkatanIdx = cursor.getColumnIndex(COLUMN_ANGKATAN);
                String angkatan = angkatanIdx != -1 ? cursor.getString(angkatanIdx) : "";
                int waIdx = cursor.getColumnIndex(COLUMN_NO_WA);
                String noWa = waIdx != -1 ? cursor.getString(waIdx) : "";
                int roleIdx = cursor.getColumnIndex(COLUMN_ROLE);
                String role = roleIdx != -1 ? cursor.getString(roleIdx) : "mahasiswa";
                int activeIdx = cursor.getColumnIndex(COLUMN_IS_ACTIVE);
                boolean isActive = activeIdx == -1 || cursor.getInt(activeIdx) == 1;

                return new User(nim, nama, fakultas, prodi, angkatan, noWa, role, isActive);
            }
        } catch (Exception ignored) {
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return null;
    }

    public User getUserByName(String namaQuery) {
        if (namaQuery == null || namaQuery.trim().isEmpty()) return null;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery(
                    "SELECT * FROM " + TABLE_USER + " WHERE LOWER(" + COLUMN_NAMA + ") = LOWER(?)",
                    new String[]{namaQuery.trim()}
            );
            if (cursor != null && cursor.moveToFirst()) {
                String nim = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NIM));
                String nama = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAMA));
                String fakultas = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FAKULTAS));
                String prodi = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODI));
                int angkatanIdx = cursor.getColumnIndex(COLUMN_ANGKATAN);
                String angkatan = angkatanIdx != -1 ? cursor.getString(angkatanIdx) : "";
                int waIdx = cursor.getColumnIndex(COLUMN_NO_WA);
                String noWa = waIdx != -1 ? cursor.getString(waIdx) : "";
                int roleIdx = cursor.getColumnIndex(COLUMN_ROLE);
                String role = roleIdx != -1 ? cursor.getString(roleIdx) : "mahasiswa";
                int activeIdx = cursor.getColumnIndex(COLUMN_IS_ACTIVE);
                boolean isActive = activeIdx == -1 || cursor.getInt(activeIdx) == 1;

                return new User(nim, nama, fakultas, prodi, angkatan, noWa, role, isActive);
            }
        } catch (Exception ignored) {
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return null;
    }

    public boolean isUserActive(String identifier) {
        User user = getUser(identifier);
        if (user == null) return true;
        return user.isActive();
    }

    public List<User> getAllStudents() {
        List<User> userList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT * FROM " + TABLE_USER + " ORDER BY " + COLUMN_NAMA + " ASC", null);
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    String nim = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NIM));
                    String nama = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAMA));
                    String fakultas = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FAKULTAS));
                    String prodi = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODI));
                    int angkatanIdx = cursor.getColumnIndex(COLUMN_ANGKATAN);
                    String angkatan = angkatanIdx != -1 ? cursor.getString(angkatanIdx) : "";
                    int waIdx = cursor.getColumnIndex(COLUMN_NO_WA);
                    String noWa = waIdx != -1 ? cursor.getString(waIdx) : "";
                    int roleIdx = cursor.getColumnIndex(COLUMN_ROLE);
                    String role = roleIdx != -1 ? cursor.getString(roleIdx) : "mahasiswa";
                    int activeIdx = cursor.getColumnIndex(COLUMN_IS_ACTIVE);
                    boolean isActive = activeIdx == -1 || cursor.getInt(activeIdx) == 1;

                    User user = new User(nim, nama, fakultas, prodi, angkatan, noWa, role, isActive);
                    if (!user.isAdmin()) {
                        userList.add(user);
                    }
                } while (cursor.moveToNext());
            }
        } catch (Exception ignored) {
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return userList;
    }

    public void updateUserStatus(String identifier, boolean isActive) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_IS_ACTIVE, isActive ? 1 : 0);
        db.update(TABLE_USER, values, "LOWER(" + COLUMN_NIM + ") = LOWER(?)", new String[]{identifier.trim()});
        db.close();
    }

    public int getStudentCount() {
        List<User> students = getAllStudents();
        return students != null ? students.size() : 0;
    }

    public void updateUser(String identifier, String nama, String fakultas, String prodi) {
        updateUser(identifier, nama, fakultas, prodi, "");
    }

    public void updateUser(String identifier, String nama, String fakultas, String prodi, String angkatan) {
        updateUser(identifier, nama, fakultas, prodi, angkatan, "");
    }

    public void updateUser(String identifier, String nama, String fakultas, String prodi, String angkatan, String noWa) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAMA, nama.trim());
        values.put(COLUMN_FAKULTAS, fakultas.trim());
        values.put(COLUMN_PRODI, prodi.trim());
        values.put(COLUMN_ANGKATAN, angkatan.trim());
        values.put(COLUMN_NO_WA, noWa.trim());
        db.update(TABLE_USER, values, "LOWER(" + COLUMN_NIM + ") = LOWER(?)", new String[]{identifier.trim()});
        db.close();
    }
}
