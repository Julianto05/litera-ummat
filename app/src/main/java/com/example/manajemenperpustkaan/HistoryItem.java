package com.example.manajemenperpustkaan;

public class HistoryItem {
    private String bookTitle;
    private String borrowerName;
    private String borrowDate;
    private String returnDate;
    private boolean isReturned; // Status apakah buku sudah dikembalikan atau belum

    // Constructor
    public HistoryItem(String bookTitle, String borrowerName, String borrowDate, String returnDate, boolean isReturned) {
        this.bookTitle = bookTitle;
        this.borrowerName = borrowerName;
        this.borrowDate = borrowDate;
        this.returnDate = returnDate;
        this.isReturned = isReturned;
    }

    // Getters dan Setters
    public String getBookTitle() {
        return bookTitle;
    }

    public String getBorrowerName() {
        return borrowerName;
    }

    public String getBorrowDate() {
        return borrowDate;
    }

    public String getReturnDate() {
        return returnDate;
    }

    public boolean isReturned() {
        return isReturned;
    }

    public void setReturned(boolean returned) {
        isReturned = returned;
    }
}
