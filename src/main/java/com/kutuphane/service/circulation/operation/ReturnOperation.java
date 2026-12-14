package com.kutuphane.service.circulation.operation;

import com.kutuphane.config.*;
import com.kutuphane.dao.circulation.*;
import com.kutuphane.event.*;
import com.kutuphane.exception.*;
import com.kutuphane.model.circulation.*;
import com.kutuphane.service.catalog.*;
import com.kutuphane.service.user.MemberService;
import java.time.LocalDate;
import com.kutuphane.service.circulation.FineCalculator;

/** İade günü ve ceza kaydı kopya değişikliğiyle aynı işlemde yazılır. */
public class ReturnOperation extends CirculationOperation {
    private final LoanDao loans = new LoanDao();
    private final String barcode;
    private final LocalDate date;
    private final boolean damaged;
    private int bookId;
    private Loan loan;

    public ReturnOperation(String barcode, LocalDate date, boolean damaged) {
        this.barcode = barcode;
        this.date = date;
        this.damaged = damaged;
    }

    @Override protected void validate() {
        SessionManager.getInstance().requireStaff();
        var copy = loans.lockCopy(barcode);
        bookId = copy.getBookId();
        loan = loans.active(copy.getId());
        if (date == null || date.isBefore(loan.getLoanDate()) || date.isAfter(LocalDate.now()))
            throw new BusinessException("İade tarihi ödünç tarihi ile bugün arasında olmalı.");
    }

    @Override protected void perform() {
        var calculator = new FineCalculator();
        loan.setReturnDate(date);
        loan.setOverdueDays(calculator.overdueDays(loan.getDueDate(), date));
        loan.setFineAmount(calculator.calculate(loan.getDueDate(), date));
        var copies = new CopyService();
        if (damaged) copies.markDamaged(loan.getCopyId());
        else copies.giveBack(loan.getCopyId());
    }

    @Override protected void save() {
        loans.complete(loan);
        events.add(new LibraryEvent(LibraryEventType.BOOK_RETURNED, loan.getMemberId(), bookId,
                loan.getCopyId(), bookTitle(bookId) + " (" + barcode + ") iade alındı."
                + (loan.getFineAmount().signum() > 0
                        ? " Gecikme cezası " + loan.getFineAmount() + " TL (" + loan.getOverdueDays() + " gün)." : "")));
    }

    public Loan getLoan() { return loan; }
}
