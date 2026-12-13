package com.kutuphane.service.circulation;

import com.kutuphane.config.DatabaseConnection;
import com.kutuphane.config.SessionManager;
import com.kutuphane.dao.circulation.ReservationDao;
import com.kutuphane.exception.BusinessException;
import com.kutuphane.model.circulation.ReservationStatus;
import com.kutuphane.model.user.Staff;
import com.kutuphane.service.catalog.CopyService;
import java.time.LocalDate;

/**
 * Bağımsız MySQL testi. Yalnızca boş bir kutuphane_test veritabanında çalıştırın.
 * schema.sql ve seed.sql kopyalarında veritabanı adını kutuphane_test yapın,
 * sırasıyla yükleyin, test dizinindeki db.properties ile bu main metodunu çalıştırın.
 * Her çalıştırma için temiz örnek veriler gerekir. Ek test kütüphanesi gerektirmez.
 */
public final class ReservationRegressionTest {
    private static void check(boolean passed, String message) {
        if (!passed) throw new AssertionError(message);
    }

    public static void main(String[] args) throws Exception {
        var db = DatabaseConnection.getInstance().getConnection();
        check("kutuphane_test".equals(db.getCatalog()), "Sadece kutuphane_test kullanılabilir.");
        var staff = new Staff();
        staff.setId(1);
        SessionManager.getInstance().login(staff);
        CirculationModule.registerObservers();
        var loans = new LoanService();
        var reservations = new ReservationService();
        var dao = new ReservationDao();
        var copies = new CopyService();
        String barcode = "FIRAT-9786054444444-01";
        var copy = copies.findByBarcode(barcode).orElseThrow();

        // Ayşe'nin süresi dolunca sıradaki Zeynep aynı kopyayı almalı.
        var first = reservations.createReservation(2, copy.getBookId());
        reservations.assignCopy(first.getId(), copy.getId());
        var next = reservations.createReservation(4, copy.getBookId());
        try (var ps = db.prepareStatement("UPDATE reservations SET ready_date=? WHERE id=?")) {
            ps.setObject(1, LocalDate.now().minusDays(3));
            ps.setInt(2, first.getId());
            ps.executeUpdate();
        }
        check(reservations.cancelExpired() == 1, "Süresi dolan talep sayısı");
        check(dao.findById(first.getId()).orElseThrow().getStatus() == ReservationStatus.CANCELLED,
                "İlk talep iptal edilmedi");
        var ready = dao.findById(next.getId()).orElseThrow();
        check(ready.getStatus() == ReservationStatus.READY && ready.getCopyId() == copy.getId()
                && LocalDate.now().equals(ready.getReadyDate()), "Kopya sıradaki üyeye geçmedi");
        check(reservations.cancelExpired() == 0, "Yeni atama tekrar iptal edildi");
        reservations.cancel(next.getId());

        // Doğrudan ödünç alan kişi iade sonrasında yeniden sıraya girmemeli.
        var waiting = reservations.createReservation(2, copy.getBookId());
        loans.markFinePaid(4);
        try {
            loans.lend(4, barcode);
            throw new AssertionError("Kuyruk atlandı");
        } catch (BusinessException expected) {
            check(expected.getMessage().contains("sıradaki"), "Beklenmeyen ödünç hatası");
        }
        loans.lend(2, barcode);
        var done = dao.findById(waiting.getId()).orElseThrow();
        check(done.getStatus() == ReservationStatus.FULFILLED && done.getCopyId() == copy.getId(),
                "Bekleyen talep kapanmadı");
        loans.returnCopy(barcode, LocalDate.now(), false);
        check("AVAILABLE".equals(copies.findByBarcode(barcode).orElseThrow().getStatus()),
                "Kopya iade eden kişiye yeniden ayrıldı");
        check(db.getAutoCommit(), "Otomatik kayıt kapalı kaldı");
        System.out.println("Rezervasyon testleri geçti.");
    }
}
