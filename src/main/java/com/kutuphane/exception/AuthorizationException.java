package com.kutuphane.exception;

/**
 * Kullanıcının yetkisi olmayan bir ekrana veya işleme erişmeye çalıştığında fırlatılır.
 * Örnek: bir üyenin personel ekranı olan "Üyeler" listesini açmaya çalışması.
 */
public class AuthorizationException extends BusinessException {

    public AuthorizationException(String message) {
        super(message);
    }
}
