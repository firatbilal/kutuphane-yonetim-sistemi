package com.kutuphane.dao.catalog;

import com.kutuphane.dao.BaseDao;
import com.kutuphane.model.catalog.BookCopy;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** Data access for physical book copies. */
public class BookCopyDao extends BaseDao<BookCopy> {

    @Override
    protected String getTableName() {
        return "book_copies";
    }

    @Override
    protected BookCopy mapRow(ResultSet rs) throws SQLException {
        BookCopy copy = new BookCopy();
        copy.setId(rs.getInt("id"));
        copy.setBookId(rs.getInt("book_id"));
        copy.setBarcode(rs.getString("barcode"));
        copy.setShelfLocation(rs.getString("shelf_location"));
        copy.setStatus(rs.getString("status"));
        return copy;
    }

    public List<BookCopy> findByBookId(int bookId) {
        return queryList("SELECT * FROM book_copies WHERE book_id = ? ORDER BY id", bookId);
    }

    public Optional<BookCopy> findByBarcode(String barcode) {
        return queryOne("SELECT * FROM book_copies WHERE barcode = ?", barcode);
    }

    public List<BookCopy> findAvailableByBookId(int bookId) {
        return queryList("SELECT * FROM book_copies WHERE book_id = ? AND status = ? ORDER BY id",
                bookId, "AVAILABLE");
    }

    public int nextBarcodeSequence(int bookId) {
        return queryInt("SELECT COALESCE(MAX(CAST(SUBSTRING_INDEX(barcode, '-', -1) AS UNSIGNED)), 0) + 1 "
                        + "FROM book_copies WHERE book_id = ? "
                        + "AND barcode REGEXP CONCAT('^', ?, '-[0-9]+$')",
                bookId, String.valueOf(bookId));
    }

    public boolean hasLoanHistory(int copyId) {
        return queryInt("SELECT COUNT(*) FROM loans WHERE copy_id = ?", copyId) > 0;
    }

    public boolean hasActiveReservation(int copyId) {
        return queryInt("SELECT COUNT(*) FROM reservations WHERE copy_id = ? "
                + "AND status IN ('WAITING', 'READY')", copyId) > 0;
    }

    /** Inserts a copy and writes the generated identifier back to the model. */
    public int insert(BookCopy copy) {
        int id = executeInsert("INSERT INTO book_copies (book_id, barcode, shelf_location, status) "
                        + "VALUES (?, ?, ?, ?)",
                copy.getBookId(), copy.getBarcode(), copy.getShelfLocation(), copy.getStatus());
        copy.setId(id);
        return id;
    }

    public boolean update(BookCopy copy) {
        return executeUpdate("UPDATE book_copies SET book_id = ?, barcode = ?, shelf_location = ?, status = ? "
                        + "WHERE id = ?",
                copy.getBookId(), copy.getBarcode(), copy.getShelfLocation(), copy.getStatus(), copy.getId()) > 0;
    }
}
