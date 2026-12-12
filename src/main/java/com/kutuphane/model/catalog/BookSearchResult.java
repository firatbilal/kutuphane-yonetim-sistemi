package com.kutuphane.model.catalog;

/** A book together with copy availability and shelf summary information. */
public class BookSearchResult {

    private Book book;
    private int totalCopies;
    private int onLoanCopies;
    private int availableCopies;
    private String shelfLocations;

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    public void setTotalCopies(int totalCopies) {
        this.totalCopies = totalCopies;
    }

    public int getOnLoanCopies() {
        return onLoanCopies;
    }

    public void setOnLoanCopies(int onLoanCopies) {
        this.onLoanCopies = onLoanCopies;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public void setAvailableCopies(int availableCopies) {
        this.availableCopies = availableCopies;
    }

    public String getShelfLocations() {
        return shelfLocations;
    }

    public void setShelfLocations(String shelfLocations) {
        this.shelfLocations = shelfLocations;
    }
}
