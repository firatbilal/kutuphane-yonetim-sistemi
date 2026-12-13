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
import java.math.BigDecimal;

/** Üye kendi kayıtlarını, personel üye detayını okuyabilir. */
public class LoanService {
    private final LoanDao dao = new LoanDao();

    private void check(int memberId) {
        var session = SessionManager.getInstance();
        if (session.requireLogin().getId() != memberId) session.requireStaff();
    }

    public int countActiveLoans(int memberId) {
        check(memberId);
        return dao.countActive(memberId);
    }

    public BigDecimal getUnpaidFineTotal(int memberId) {
        check(memberId);
        return dao.unpaid(memberId);
    }

    public List<LoanView> getActiveLoans(int memberId) {
        check(memberId);
        var rows = dao.views(memberId, null, false);
        // Aktif ödünçte ceza henüz kesinleşmediği için güncel tahmini göster.
        var calculator = new FineCalculator();
        var today = LocalDate.now();
        for (var row : rows) {
            row.setOverdueDays(calculator.overdueDays(row.getDueDate(), today));
            row.setFineAmount(calculator.calculate(row.getDueDate(), today));
        }
        return rows;
    }

    public List<LoanView> getLoanHistory(int memberId) {
        check(memberId);
        return dao.views(memberId, null, true);
    }

    public List<LoanView> getOverdueLoans(int memberId) {
        return getActiveLoans(memberId).stream().filter(l -> l.getOverdueDays() > 0).toList();
    }

    public LoanView preview(String barcode) {
        SessionManager.getInstance().requireStaff();
        return dao.views(null, barcode, false).stream().findFirst()
                .orElseThrow(() -> new BusinessException("Aktif ödünç bulunamadı."));
    }

    public Loan lend(int memberId, String barcode) {
        var operation = new LoanOperation(memberId, barcode);
        operation.execute();
        return operation.getLoan();
    }

    public Loan returnCopy(String barcode, LocalDate date, boolean damaged) {
        var operation = new ReturnOperation(barcode, date, damaged);
        operation.execute();
        return operation.getLoan();
    }

    public void markFinePaid(int loanId) {
        SessionManager.getInstance().requireStaff();
        dao.markFinePaid(loanId);
    }
}
