package com.kutuphane.exception;

import java.sql.SQLIntegrityConstraintViolationException;

/**
 * Veritabanı işlemi başarısız olduğunda fırlatılır (bağlantı kopması, SQL hatası vb.).
 *
 * JDBC'nin SQLException'ı "checked" bir hatadır; her metotta try-catch ister.
 * DAO sınıfları SQLException'ı bu sınıfa sarar, böylece üst katmanlar temiz kalır.
 */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Hata bir bütünlük kısıtından mı kaynaklandı?
     * Örnek: başka tabloda kaydı olan bir üyeyi silmeye çalışmak (yabancı anahtar)
     * veya aynı kullanıcı adını ikinci kez eklemek (UNIQUE).
     */
    public boolean isConstraintViolation() {
        return getCause() instanceof SQLIntegrityConstraintViolationException;
    }
}
