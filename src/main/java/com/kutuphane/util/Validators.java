package com.kutuphane.util;

import com.kutuphane.exception.ValidationException;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Kullanıcıdan gelen verileri kontrol eden yardımcı metotlar.
 *
 * Her metot ya temizlenmiş (boşlukları alınmış) değeri döndürür
 * ya da kullanıcıya gösterilecek Türkçe bir mesajla ValidationException fırlatır.
 * Böylece aynı kontrol kodu her ekranda tekrar tekrar yazılmaz.
 */
public final class Validators {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9._]{3,30}$");
    private static final Pattern DIGITS = Pattern.compile("^\\d+$");

    private Validators() {
    }

    /** Alan boş olamaz ve en fazla maxLength karakter olabilir. */
    public static String requireText(String value, String fieldName, int maxLength) {
        String text = value == null ? "" : value.trim();
        if (text.isEmpty()) {
            throw new ValidationException(fieldName + " boş bırakılamaz.");
        }
        if (text.length() > maxLength) {
            throw new ValidationException(fieldName + " en fazla " + maxLength + " karakter olabilir.");
        }
        return text;
    }

    /** E-posta biçimini kontrol eder ve küçük harfe çevirir. */
    public static String requireEmail(String value) {
        // Locale.ROOT önemli: Türkçe ayarlı bilgisayarda "I".toLowerCase() noktasız "ı" olur.
        String email = requireText(value, "E-posta", 100).toLowerCase(Locale.ROOT);
        if (!EMAIL.matcher(email).matches()) {
            throw new ValidationException("Geçerli bir e-posta adresi girin (ör. ad.soyad@ornek.com).");
        }
        return email;
    }

    /** Kullanıcı adı: 3-30 karakter; harf, rakam, nokta ve alt çizgi. */
    public static String requireUsername(String value) {
        String username = requireText(value, "Kullanıcı adı", 30);
        if (!USERNAME.matcher(username).matches()) {
            throw new ValidationException(
                    "Kullanıcı adı 3-30 karakter olmalı ve yalnızca İngilizce harf, rakam, nokta (.) "
                            + "ve alt çizgi (_) içermelidir.");
        }
        return username;
    }

    /**
     * Telefon isteğe bağlıdır: boşsa null döner.
     * Doluysa boşluk, tire ve parantezler atılır; geriye 10 veya 11 rakam kalmalıdır.
     */
    public static String normalizePhone(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String phone = value.replaceAll("[\\s()-]", "");
        if (!DIGITS.matcher(phone).matches() || phone.length() < 10 || phone.length() > 11) {
            throw new ValidationException("Telefon numarası 10 veya 11 rakamdan oluşmalıdır (ör. 05321234567).");
        }
        return phone;
    }

    /** Şifre en az 6 karakter olmalıdır. */
    public static void requirePassword(String password) {
        if (password == null || password.length() < 6) {
            throw new ValidationException("Şifre en az 6 karakter olmalıdır.");
        }
    }

    /** Metni tam sayıya çevirir ve [min, max] aralığında olduğunu kontrol eder. */
    public static int parseIntInRange(String text, String fieldName, int min, int max) {
        String value = requireText(text, fieldName, 10);
        int number;
        try {
            number = Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new ValidationException(fieldName + " bir tam sayı olmalıdır.");
        }
        if (number < min || number > max) {
            throw new ValidationException(fieldName + " " + min + " ile " + max + " arasında olmalıdır.");
        }
        return number;
    }

    /** Metni ondalıklı sayıya çevirir (virgül de kabul edilir: 5,50) ve aralığı kontrol eder. */
    public static BigDecimal parseDecimalInRange(String text, String fieldName, BigDecimal min, BigDecimal max) {
        String value = requireText(text, fieldName, 15).replace(',', '.');
        BigDecimal number;
        try {
            number = new BigDecimal(value);
        } catch (NumberFormatException e) {
            throw new ValidationException(fieldName + " bir sayı olmalıdır (ör. 5 veya 5,50).");
        }
        if (number.compareTo(min) < 0 || number.compareTo(max) > 0) {
            throw new ValidationException(fieldName + " " + min.toPlainString() + " ile "
                    + max.toPlainString() + " arasında olmalıdır.");
        }
        if (number.scale() > 2) {
            throw new ValidationException(fieldName + " en fazla 2 ondalık basamak içerebilir.");
        }
        return number;
    }
}
