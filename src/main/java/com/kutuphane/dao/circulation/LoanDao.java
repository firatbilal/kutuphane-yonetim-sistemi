package com.kutuphane.dao.circulation;

import com.kutuphane.dao.BaseDao;
import com.kutuphane.exception.*;
import com.kutuphane.model.circulation.*;
import java.sql.*;
import java.time.*;
import java.util.List;
import com.kutuphane.model.catalog.BookCopy;
import java.math.BigDecimal;
import java.util.ArrayList;

/** BaseDao ortak sorguları yürütür. Birleşik satırlar LoanView olarak okunur. */
public class LoanDao extends BaseDao<Loan> {
    @Override protected String getTableName() { return "loans"; }

    @Override protected Loan mapRow(ResultSet rs) throws SQLException {
        Loan l = new Loan();
        l.setId(rs.getInt("id"));
        l.setCopyId(rs.getInt("copy_id"));
        l.setMemberId(rs.getInt("member_id"));
        l.setStaffId(rs.getInt("staff_id"));
        l.setLoanDate(rs.getObject("loan_date", LocalDate.class));
        l.setDueDate(rs.getObject("due_date", LocalDate.class));
        l.setReturnDate(rs.getObject("return_date", LocalDate.class));
        l.setOverdueDays(rs.getInt("overdue_days"));
        l.setFineAmount(rs.getBigDecimal("fine_amount"));
        l.setFinePaid(rs.getBoolean("fine_paid"));
        return l;
    }

    public void lockMember(int id) {
        if (queryInt("SELECT id FROM users WHERE id=? FOR UPDATE", id) == 0)
            throw new BusinessException("Üye bulunamadı.");
    }

    // Güncel durumu kilitleyerek oku, eski bir ekran seçimine güvenme.
    public BookCopy lockCopy(String barcode) {
        try (var ps = getConnection().prepareStatement(
                "SELECT * FROM book_copies WHERE barcode=? FOR UPDATE")) {
            ps.setString(1, barcode);
            try (var r = ps.executeQuery()) {
                if (!r.next()) throw new BusinessException("Barkod bulunamadı.");
                BookCopy c = new BookCopy();
                c.setId(r.getInt("id"));
                c.setBookId(r.getInt("book_id"));
                c.setBarcode(barcode);
                c.setStatus(r.getString("status"));
                return c;
            }
        } catch (SQLException ex) {
            throw new BusinessException("Kopya okunamadı.", ex);
        }
    }

    public int countActive(int memberId) {
        return queryInt("SELECT COUNT(*) FROM loans WHERE member_id=? AND return_date IS NULL", memberId);
    }

    public boolean overdue(int memberId) {
        return queryInt("SELECT COUNT(*) FROM loans WHERE member_id=? AND return_date IS NULL AND due_date<?",
                memberId, LocalDate.now()) > 0;
    }

    public boolean holds(int memberId, int bookId) {
        return queryInt("""
                SELECT COUNT(*) FROM loans l JOIN book_copies c ON l.copy_id=c.id
                WHERE l.member_id=? AND c.book_id=? AND l.return_date IS NULL
                """, memberId, bookId) > 0;
    }

    public BigDecimal unpaid(int memberId) {
        try (var ps = getConnection().prepareStatement(
                "SELECT COALESCE(SUM(fine_amount),0) FROM loans WHERE member_id=? AND fine_paid=FALSE")) {
            ps.setInt(1, memberId);
            try (var rs = ps.executeQuery()) {
                rs.next();
                return rs.getBigDecimal(1);
            }
        } catch (SQLException ex) {
            throw new BusinessException("Ceza toplamı okunamadı.", ex);
        }
    }

    public int insert(Loan l) {
        return executeInsert("INSERT INTO loans(copy_id,member_id,staff_id,loan_date,due_date) VALUES(?,?,?,?,?)",
                l.getCopyId(), l.getMemberId(), l.getStaffId(), l.getLoanDate(), l.getDueDate());
    }

    public Loan active(int copyId) {
        return queryOne("SELECT * FROM loans WHERE copy_id=? AND return_date IS NULL FOR UPDATE", copyId)
                .orElseThrow(() -> new BusinessException("Aktif ödünç bulunamadı."));
    }

    public void complete(Loan l) {
        if (executeUpdate("""
                UPDATE loans SET return_date=?, overdue_days=?, fine_amount=?
                WHERE id=? AND return_date IS NULL
                """, l.getReturnDate(), l.getOverdueDays(), l.getFineAmount(), l.getId()) != 1)
            throw new BusinessException("İade kaydedilemedi.");
    }

    public void markFinePaid(int id) {
        if (executeUpdate("""
                UPDATE loans SET fine_paid=TRUE WHERE id=? AND return_date IS NOT NULL
                AND fine_amount>0 AND fine_paid=FALSE
                """, id) != 1) throw new BusinessException("Ödenecek ceza bulunamadı.");
    }

    public List<LoanView> views(Integer memberId, String barcode, boolean history) {
        String sql = """
                SELECT l.*, b.title, c.barcode, CONCAT(u.first_name,' ',u.last_name) AS member_name
                FROM loans l JOIN book_copies c ON c.id=l.copy_id
                JOIN books b ON b.id=c.book_id JOIN users u ON u.id=l.member_id
                WHERE
                """ + (memberId == null ? "c.barcode=?" : "l.member_id=?")
                + (history ? " AND l.return_date IS NOT NULL" : " AND l.return_date IS NULL")
                + " ORDER BY l.loan_date DESC,l.id DESC";
        List<LoanView> rows = new ArrayList<>();
        try (var ps = getConnection().prepareStatement(sql)) {
            if (memberId == null) ps.setString(1, barcode);
            else ps.setInt(1, memberId);
            try (var rs = ps.executeQuery()) {
                while (rs.next()) {
                    Loan l = mapRow(rs);
                    LoanView v = new LoanView();
                    v.setId(l.getId());
                    v.setMemberId(l.getMemberId());
                    v.setCopyId(l.getCopyId());
                    v.setBookTitle(rs.getString("title"));
                    v.setBarcode(rs.getString("barcode"));
                    v.setMemberName(rs.getString("member_name"));
                    v.setLoanDate(l.getLoanDate());
                    v.setDueDate(l.getDueDate());
                    v.setReturnDate(l.getReturnDate());
                    v.setOverdueDays(l.getOverdueDays());
                    v.setFineAmount(l.getFineAmount());
                    v.setFinePaid(l.isFinePaid());
                    rows.add(v);
                }
            }
            return rows;
        } catch (SQLException ex) {
            throw new BusinessException("Ödünç listesi okunamadı.", ex);
        }
    }
}
