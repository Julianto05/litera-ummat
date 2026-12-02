package com.example.manajemenperpustkaan;

import java.util.ArrayList;
import java.util.List;

public final class BookCatalogData {

    private BookCatalogData() {}

    public static List<Book> getBooks() {
        List<Book> bookList = new ArrayList<>();
        bookList.add(new Book(
                "Android Development",
                "John Doe",
                "Panduan komprehensif membangun aplikasi Android modern mulai dari dasar arsitektur Activity, antarmuka Material Design, penyimpanan SQLite, hingga praktik pengujian dan publikasi aplikasi.",
                "https://inc.mizanstore.com/aassets/img/com_cart/produk/cara-mudah-membuat-aplikasi-pembelajaran-berbasis-android-dengan-thunkable.jpg",
                "Pemrograman",
                "2024",
                348,
                "Rak TI-01",
                R.drawable.android_book
        ));
        bookList.add(new Book(
                "Java Programming",
                "Jane Smith",
                "Membahas fondasi pemrograman berorientasi objek dengan Java secara terstruktur: struktur data, exception handling, koleksi, multithreading, serta studi kasus sistem informasi kampus.",
                "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQfaaFcLioYv9LE159Zxocu4AKB5-yD8eIZRw&s",
                "Pemrograman",
                "2023",
                412,
                "Rak TI-02",
                R.drawable.android_book
        ));
        bookList.add(new Book(
                "Kotlin for Beginners",
                "Robert Brown",
                "Pengantar praktis bahasa Kotlin untuk pengembang mobile dan backend. Mencakup null-safety, lambda, coroutines dasar, serta interoperabilitas dengan kode Java.",
                "https://ebooks.gramedia.com/ebook-covers/62949/image_highres/BLK_PPK2021874666.jpg",
                "Pemrograman",
                "2024",
                296,
                "Rak TI-03",
                R.drawable.android_book
        ));
        bookList.add(new Book(
                "Flutter Guide",
                "Alice Green",
                "Pelajari pembuatan aplikasi lintas platform Android dan iOS menggunakan Flutter dan Dart. Dilengkapi teknik state management, animasi responsif, dan integrasi REST API.",
                "https://www.static-src.com/wcsstore/Indraprastha/images/catalog/full//95/MTA-44156183/informatika_informatika_buku_pemrograman_android_dengan_flutter_full02_nqktlbwl.jpg",
                "Pemrograman",
                "2024",
                364,
                "Rak TI-04",
                R.drawable.android_book
        ));
        bookList.add(new Book(
                "The Visual MBA",
                "Jason Barron",
                "Ringkasan visual konsep inti manajemen bisnis, pemasaran strategis, akuntansi manajerial, kepemimpinan organisasi, dan kewirausahaan untuk mahasiswa ekonomi dan manajemen.",
                "",
                "Manajemen",
                "2022",
                256,
                "Rak FE-02",
                R.drawable.java_book
        ));
        bookList.add(new Book(
                "Buku Pintar Statistik Komputer",
                "Duwi Priyatno",
                "Panduan olah data penelitian mahasiswa dan skripsi menggunakan SPSS, Minitab, dan Excel. Membahas uji validitas, reliabilitas, regresi linear, dan analisis korelasi.",
                "",
                "Statistika",
                "2023",
                288,
                "Rak RS-05",
                R.drawable.uiux_book
        ));
        bookList.add(new Book(
                "The C# Programmer's Study Guide",
                "Ali Asad & Hamza Ali",
                "Referensi mendalam pemrograman C# dan ekosistem .NET, mencakup tipe data lanjutan, pemrograman asinkron, keamanan aplikasi, serta desain arsitektur perangkat lunak.",
                "",
                "Pemrograman",
                "2023",
                440,
                "Rak TI-06",
                R.drawable.android_book
        ));
        bookList.add(new Book(
                "Prinsip Desain UI/UX Modern",
                "Rama Pratama",
                "Membahas riset pengguna, arsitektur informasi, wireframing, sistem desain Material Design 3, aksesibilitas visual, serta usability testing untuk produk digital mobile.",
                "",
                "Desain",
                "2025",
                224,
                "Rak DK-01",
                R.drawable.baseline_book_24
        ));
        return bookList;
    }

    public static int getCatalogCount() {
        return getBooks().size();
    }
}

