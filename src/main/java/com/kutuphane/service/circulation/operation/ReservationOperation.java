package com.kutuphane.service.circulation.operation;

import com.kutuphane.config.*;
import com.kutuphane.dao.circulation.*;
import com.kutuphane.event.*;
import com.kutuphane.exception.*;
import com.kutuphane.model.circulation.*;
import com.kutuphane.service.catalog.*;
import com.kutuphane.service.user.MemberService;
import java.time.LocalDate;

/** Aynı üyenin eşzamanlı talepleri üye satırında sıralanır. */
public class ReservationOperation extends CirculationOperation {
    private final int memberId;
    private final int bookId;
    private final ReservationDao dao = new ReservationDao();
    private Reservation reservation;

    public ReservationOperation(int memberId, int bookId) {
        this.memberId = memberId;
        this.bookId = bookId;
    }

    @Override protected void validate() {
        requireMemberOrStaff(memberId);
        var loans = new LoanDao();
        loans.lockMember(memberId);
        if (!new MemberService().findById(memberId).map(m -> m.isActive()).orElse(false))
            throw new BusinessException("Aktif üye bulunamadı.");
        if (new BookService().findById(bookId).isEmpty()) throw new BusinessException("Kitap bulunamadı.");
        if (dao.hasActive(memberId, bookId)) throw new BusinessException("Aktif rezervasyon var.");
        if (loans.holds(memberId, bookId)) throw new BusinessException("Bu kitap zaten üyede.");
    }

    @Override protected void perform() {
        reservation = new Reservation();
        reservation.setMemberId(memberId);
        reservation.setBookId(bookId);
        reservation.setStatus(ReservationStatus.WAITING);
    }

    @Override protected void save() {
        reservation = dao.insert(reservation);
        events.add(new LibraryEvent(LibraryEventType.RESERVATION_CREATED, memberId, bookId, null,
                bookTitle(bookId) + " için rezervasyonunuz sıraya alındı."));
    }

    public Reservation getReservation() { return reservation; }
}
