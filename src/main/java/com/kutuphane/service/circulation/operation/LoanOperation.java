package com.kutuphane.service.circulation.operation;

import com.kutuphane.config.*;
import com.kutuphane.dao.circulation.*;
import com.kutuphane.event.*;
import com.kutuphane.exception.*;
import com.kutuphane.model.circulation.*;
import com.kutuphane.service.catalog.*;
import com.kutuphane.service.user.MemberService;
import java.time.LocalDate;
import com.kutuphane.model.catalog.BookCopy;

/** Üye ve kopya kilitleri aynı anda iki ödünç verilmesini önler. */
public class LoanOperation extends CirculationOperation {
    private final LoanDao loans = new LoanDao();
    private final ReservationDao reservations = new ReservationDao();
    private final CopyService copies = new CopyService();
    private final Loan loan = new Loan();
    private final String barcode;
    private BookCopy copy;
    private Reservation reservation;

    public LoanOperation(int memberId, String barcode) {
        loan.setMemberId(memberId);
        this.barcode = barcode;
    }

    @Override protected void validate() {
        var session = SessionManager.getInstance();
        session.requireStaff();
        loan.setStaffId(session.requireLogin().getId());
        int id = loan.getMemberId();
        loans.lockMember(id);
        var member = new MemberService().findById(id)
                .orElseThrow(() -> new BusinessException("Üye bulunamadı."));
        if (!member.isActive()) throw new BusinessException("Üyelik pasif.");
        if (loans.unpaid(id).signum() > 0) throw new BusinessException("Ödenmemiş ceza var.");
        if (loans.overdue(id)) throw new BusinessException("Gecikmiş kitap var.");
        if (loans.countActive(id) >= SystemSettings.getInstance().getMaxLoans())
            throw new BusinessException("Ödünç limiti dolu.");
        copy = loans.lockCopy(barcode);
        reservation = reservations.ready(copy.getId());
        if ("RESERVED".equals(copy.getStatus())) {
            if (reservation == null || reservation.getMemberId() != id)
                throw new BusinessException("Kopya bu üyeye ayrılmamış.");
        } else if (!"AVAILABLE".equals(copy.getStatus()) || reservation != null) {
            throw new BusinessException("Kopya ödünç verilemez.");
        } else {
            // Başka kopya ayrılmışsa onu rafta RESERVED durumunda bırakma.
            reservation = reservations.activeForMember(id, copy.getBookId());
            if (reservation != null && reservation.getStatus() == ReservationStatus.READY)
                throw new BusinessException("Üyeye ayrılmış kopyanın barkodunu kullanın.");
            var first = reservations.first(copy.getBookId());
            if (first != null && first.getMemberId() != id)
                throw new BusinessException("Önce sıradaki üyeye bir kopya ayırın.");
        }
    }

    @Override protected void perform() {
        loan.setCopyId(copy.getId());
        loan.setLoanDate(LocalDate.now());
        loan.setDueDate(loan.getLoanDate().plusDays(SystemSettings.getInstance().getLoanDays()));
        copies.lend(copy.getId());
    }

    @Override protected void save() {
        loan.setId(loans.insert(loan));
        if (reservation != null) reservations.fulfill(reservation, copy.getId());
        events.add(new LibraryEvent(LibraryEventType.BOOK_LENT, loan.getMemberId(), copy.getBookId(),
                copy.getId(), bookTitle(copy.getBookId()) + " (" + barcode + ") ödünç verildi. Son iade tarihi "
                + trDate(loan.getDueDate()) + "."));
    }

    public Loan getLoan() { return loan; }
}
