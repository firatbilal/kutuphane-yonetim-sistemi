package com.kutuphane.exception;

/**
 * Kullanıcının girdiği veri geçersiz olduğunda fırlatılır.
 * Örnekler: boş ad alanı, hatalı e-posta biçimi, 6 karakterden kısa şifre.
 */
public class ValidationException extends BusinessException {

    public ValidationException(String message) {
        super(message);
    }
}
