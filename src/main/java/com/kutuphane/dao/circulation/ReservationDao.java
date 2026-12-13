package com.kutuphane.dao.circulation;

import com.kutuphane.dao.BaseDao;
import com.kutuphane.exception.*;
import com.kutuphane.model.circulation.*;
import java.sql.*;
import java.time.*;
import java.util.List;

/** Kuyruk sırasını seçim ve sıra numarası sorgularında aynı şekilde uygular. */
public class ReservationDao extends BaseDao<Reservation> {
    @Override protected String getTableName() { return "reservations"; }

    @Override protected Reservation mapRow(ResultSet rs) throws SQLException {
        Reservation r = new Reservation();
        r.setId(rs.getInt("id"));
        r.setBookId(rs.getInt("book_id"));
        r.setMemberId(rs.getInt("member_id"));
        r.setCopyId(rs.getObject("copy_id", Integer.class));
        r.setRequestDate(rs.getObject("request_date", LocalDateTime.class));
        r.setReadyDate(rs.getObject("ready_date", LocalDate.class));
        r.setStatus(ReservationStatus.valueOf(rs.getString("status")));
        return r;
    }

    public Reservation insert(Reservation r) {
        int id = executeInsert("INSERT INTO reservations(book_id,member_id) VALUES(?,?)",
                r.getBookId(), r.getMemberId());
        return findById(id).orElseThrow(() -> new BusinessException("Rezervasyon kaydedilemedi."));
    }

    public Reservation lock(int id) {
        return queryOne("SELECT * FROM reservations WHERE id=? FOR UPDATE", id)
                .orElseThrow(() -> new BusinessException("Rezervasyon bulunamadı."));
    }

    public boolean hasActive(int memberId, int bookId) {
        return queryInt("""
                SELECT COUNT(*) FROM reservations WHERE member_id=? AND book_id=?
                AND status IN ('WAITING','READY')
                """, memberId, bookId) > 0;
    }

    public Reservation ready(int copyId) {
        return queryOne("SELECT * FROM reservations WHERE copy_id=? AND status='READY' FOR UPDATE",
                copyId).orElse(null);
    }

    public Reservation activeForMember(int memberId, int bookId) {
        return queryOne("""
                SELECT * FROM reservations WHERE member_id=? AND book_id=?
                AND status IN ('WAITING','READY') FOR UPDATE
                """, memberId, bookId).orElse(null);
    }

    /** Raftan doğrudan verilen kopyanın barkodu da rezervasyon geçmişinde bulunabilsin. */
    public void fulfill(Reservation row, int copyId) {
        if (executeUpdate("""
                UPDATE reservations SET status='FULFILLED', copy_id=?
                WHERE id=? AND status=? AND (copy_id IS NULL OR copy_id=?)
                """, copyId, row.getId(), row.getStatus().name(), copyId) != 1)
            throw new BusinessException("Rezervasyon tamamlanamadı.");
    }

    public Reservation first(int bookId) {
        return queryOne("""
                SELECT * FROM reservations WHERE book_id=? AND status='WAITING'
                ORDER BY request_date,id LIMIT 1 FOR UPDATE
                """, bookId).orElse(null);
    }

    public boolean available(int copyId, int bookId) {
        return queryInt("""
                SELECT id FROM book_copies WHERE id=? AND book_id=? AND status='AVAILABLE' FOR UPDATE
                """, copyId, bookId) > 0;
    }

    public void assign(int id, int copyId) {
        if (executeUpdate("""
                UPDATE reservations SET status='READY',copy_id=?,ready_date=?
                WHERE id=? AND status='WAITING'
                """, copyId, LocalDate.now(), id) != 1)
            throw new BusinessException("Kopya atanamadı.");
    }

    public void finish(Reservation r, ReservationStatus status) {
        if (executeUpdate("UPDATE reservations SET status=? WHERE id=? AND status=?",
                status.name(), r.getId(), r.getStatus().name()) != 1)
            throw new BusinessException("Rezervasyon durumu değişti.");
    }

    public List<Reservation> expired(LocalDate cutoff) {
        return queryList("SELECT * FROM reservations WHERE status='READY' AND ready_date<=? FOR UPDATE", cutoff);
    }

    public List<Reservation> list(int memberId) {
        return queryList("SELECT * FROM reservations WHERE member_id=? ORDER BY request_date DESC,id DESC", memberId);
    }

    public List<Reservation> list(ReservationStatus status) {
        if (status == null) return queryList("SELECT * FROM reservations ORDER BY request_date,id");
        return queryList("SELECT * FROM reservations WHERE status=? ORDER BY request_date,id", status.name());
    }

    public int position(int id, int memberId) {
        return queryInt("""
                SELECT COUNT(*) FROM reservations a JOIN reservations b ON a.book_id=b.book_id
                WHERE b.id=? AND b.member_id=? AND a.status='WAITING' AND b.status='WAITING'
                AND (a.request_date<b.request_date OR (a.request_date=b.request_date AND a.id<=b.id))
                """, id, memberId);
    }
}
