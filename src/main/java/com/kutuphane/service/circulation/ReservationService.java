package com.kutuphane.service.circulation;

import com.kutuphane.config.*;
import com.kutuphane.dao.circulation.*;
import com.kutuphane.event.*;
import com.kutuphane.exception.*;
import com.kutuphane.model.circulation.*;
import com.kutuphane.service.catalog.*;
import com.kutuphane.service.user.MemberService;
import java.time.LocalDate;
import com.kutuphane.service.circulation.operation.*;
import java.util.List;

/** Personel ataması ve otomatik atama aynı sıra kuralını kullanır. */
public class ReservationService {
    private final ReservationDao dao = new ReservationDao();

    public Reservation createReservation(int memberId, int bookId) {
        var operation = new ReservationOperation(memberId, bookId);
        operation.execute();
        return operation.getReservation();
    }

    public void cancel(int id) {
        new CancelReservationOperation(id).execute();
    }

    public int cancelExpired() {
        var operation = new CancelReservationOperation();
        operation.execute();
        return operation.getCount();
    }

    public List<Reservation> list(ReservationStatus status) {
        SessionManager.getInstance().requireStaff();
        return dao.list(status);
    }

    public List<Reservation> list(int memberId) {
        if (SessionManager.getInstance().requireLogin().getId() != memberId)
            SessionManager.getInstance().requireStaff();
        return dao.list(memberId);
    }

    public int position(int reservationId) {
        return dao.position(reservationId, SessionManager.getInstance().requireLogin().getId());
    }

    public void assignCopy(int reservationId, int copyId) {
        SessionManager.getInstance().requireStaff();
        var r = dao.findById(reservationId).orElseThrow(() -> new BusinessException("Kayıt bulunamadı."));
        assign(r.getBookId(), copyId, reservationId);
    }

    public void assignReturnedCopy(int bookId, int copyId) {
        SessionManager.getInstance().requireStaff();
        assign(bookId, copyId, null);
    }

    private void assign(int bookId, int copyId, Integer requested) {
        // Template Method sayesinde atama da kopya ve rezervasyonu birlikte kaydeder.
        new CirculationOperation() {
            private Reservation first;

            @Override protected void validate() {
                if (!dao.available(copyId, bookId)) {
                    if (requested == null) return; // Hasarlı iadede kopya ayrılmaz.
                    throw new BusinessException("Kopya bu kitaba ait ve rafta olmalı.");
                }
                first = dao.first(bookId);
                if (requested != null && (first == null || first.getId() != requested))
                    throw new BusinessException("Yalnızca sıranın başındaki talebe kopya atanabilir.");
            }

            @Override protected void perform() {
                if (first != null) new CopyService().reserve(copyId);
            }

            @Override protected void save() {
                if (first == null) return;
                dao.assign(first.getId(), copyId);
                events.add(new LibraryEvent(LibraryEventType.RESERVATION_READY, first.getMemberId(),
                        bookId, copyId, "Rezerve ettiğiniz kitap hazır (kitap no " + bookId + "). "
                        + SystemSettings.getInstance().getReservationHoldDays() + " gün içinde alınız."));
            }
        }.execute();
    }
}
