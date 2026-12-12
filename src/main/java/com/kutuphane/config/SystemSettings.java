package com.kutuphane.config;

import com.kutuphane.dao.user.SettingsDao;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * ===================== SINGLETON DESENİ (2/3) =====================
 *
 * Sistem ayarlarının (en fazla ödünç sayısı, ödünç süresi, günlük ceza,
 * rezervasyon bekletme süresi) uygulama içindeki TEK kopyası.
 *
 * Problem: Ayarlar her ekranda ayrı ayrı veritabanından okunsaydı hem gereksiz sorgu
 * yapılır hem de bir ekran eski, diğeri yeni değeri kullanabilirdi.
 *
 * Çözüm: Ayarlar bir kez yüklenir, herkes SystemSettings.getInstance() ile aynı nesneyi
 * kullanır. Personel ayarları değiştirince reload() çağrılır ve tüm sistem yeni
 * değerleri görür (Akif'in ödünç ve ceza hesapları dahil).
 * ===================================================================
 */
public final class SystemSettings {

    public static final String MAX_LOANS = "MAX_LOANS";
    public static final String LOAN_DAYS = "LOAN_DAYS";
    public static final String DAILY_FINE = "DAILY_FINE";
    public static final String RESERVATION_HOLD_DAYS = "RESERVATION_HOLD_DAYS";

    private static volatile SystemSettings instance;

    private final SettingsDao settingsDao = new SettingsDao();
    private Map<String, String> values = new HashMap<>();

    private SystemSettings() {
        reload();
    }

    public static SystemSettings getInstance() {
        if (instance == null) {
            synchronized (SystemSettings.class) {
                if (instance == null) {
                    instance = new SystemSettings();
                }
            }
        }
        return instance;
    }

    /** Ayarları veritabanından yeniden okur. Ayarlar ekranı kaydettikten sonra çağırır. */
    public synchronized void reload() {
        values = new HashMap<>(settingsDao.findAllAsMap());
    }

    /** Bir üyenin aynı anda ödünç alabileceği en fazla kitap sayısı. */
    public int getMaxLoans() {
        return getInt(MAX_LOANS, 3);
    }

    /** Ödünç süresi (gün). */
    public int getLoanDays() {
        return getInt(LOAN_DAYS, 14);
    }

    /** Gecikilen her gün için ceza (TL). */
    public BigDecimal getDailyFine() {
        try {
            return new BigDecimal(values.getOrDefault(DAILY_FINE, "5.00"));
        } catch (NumberFormatException e) {
            return new BigDecimal("5.00");
        }
    }

    /** Hazır olan rezervasyonun kaç gün bekletileceği. */
    public int getReservationHoldDays() {
        return getInt(RESERVATION_HOLD_DAYS, 3);
    }

    /** Değer veritabanında yoksa veya bozuksa varsayılan değer kullanılır. */
    private int getInt(String key, int defaultValue) {
        try {
            return Integer.parseInt(values.getOrDefault(key, String.valueOf(defaultValue)).trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
