package com.kutuphane.model.catalog;

import com.kutuphane.model.catalog.state.AvailableState;
import com.kutuphane.model.catalog.state.CopyState;
import com.kutuphane.model.catalog.state.CopyStatus;

/**
 * A physical copy from the book_copies table.
 */
public class BookCopy {

    private int id;
    private int bookId;
    private String barcode;
    private String shelfLocation;
    private CopyState state = new AvailableState();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public String getShelfLocation() {
        return shelfLocation;
    }

    public void setShelfLocation(String shelfLocation) {
        this.shelfLocation = shelfLocation;
    }

    public String getStatus() {
        return state.getStatus().name();
    }

    public void setStatus(String status) {
        this.state = CopyStatus.fromDatabase(status).toState();
    }

    public CopyState getState() {
        return state;
    }

    public void setState(CopyState state) {
        this.state = java.util.Objects.requireNonNull(state, "state");
    }

    public void lend() {
        state = state.lend();
    }

    public void giveBack() {
        state = state.giveBack();
    }

    public void reserve() {
        state = state.reserve();
    }

    public void releaseReservation() {
        state = state.releaseReservation();
    }

    public void markLost() {
        state = state.markLost();
    }

    public void markDamaged() {
        state = state.markDamaged();
    }

    public void restore() {
        state = state.restore();
    }
}
