package com.kutuphane.service.user;

import com.kutuphane.config.SessionManager;
import com.kutuphane.config.SystemSettings;
import com.kutuphane.dao.user.SettingsDao;
import com.kutuphane.util.Validators;

import java.math.BigDecimal;

/**
 * Sistem ayarlarını doğrulayıp kaydeder. Yalnızca personel kullanabilir.
 */
public class SettingsService {

    private final SettingsDao settingsDao = new SettingsDao();

    /**
     * Ekrandan gelen dört değeri kontrol eder ve kaydeder.
     * Hepsi geçerliyse veritabanına yazılır, sonra SystemSettings (Singleton) yenilenir;
     * böylece uygulamanın her yeri yeni değerleri hemen kullanır.
     */
    public void updateSettings(String maxLoansText, String loanDaysText,
                               String dailyFineText, String holdDaysText) {
        SessionManager.getInstance().requireStaff();

        // Önce hepsi doğrulanır; biri hatalıysa hiçbiri kaydedilmez.
        int maxLoans = Validators.parseIntInRange(maxLoansText, "En fazla ödünç kitap sayısı", 1, 20);
        int loanDays = Validators.parseIntInRange(loanDaysText, "Ödünç süresi", 1, 90);
        BigDecimal dailyFine = Validators.parseDecimalInRange(dailyFineText, "Günlük gecikme cezası",
                BigDecimal.ZERO, new BigDecimal("1000"));
        int holdDays = Validators.parseIntInRange(holdDaysText, "Rezervasyon bekletme süresi", 1, 30);

        settingsDao.save(SystemSettings.MAX_LOANS, String.valueOf(maxLoans));
        settingsDao.save(SystemSettings.LOAN_DAYS, String.valueOf(loanDays));
        settingsDao.save(SystemSettings.DAILY_FINE, dailyFine.setScale(2).toPlainString());
        settingsDao.save(SystemSettings.RESERVATION_HOLD_DAYS, String.valueOf(holdDays));

        SystemSettings.getInstance().reload();
    }
}
