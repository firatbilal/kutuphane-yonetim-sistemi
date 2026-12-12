package com.kutuphane.exception;

/**
 * İş kuralı ihlali hatası.
 *
 * Örnekler: "Kullanıcı bilgileri hatalı", "Bu e-posta zaten kayıtlı",
 * "Ödünçteki kopya tekrar ödünç verilemez".
 *
 * Mesajı doğrudan kullanıcıya gösterilecek şekilde, Türkçe ve anlaşılır yazılır.
 * RuntimeException'dan türediği için her metotta "throws" yazmak gerekmez.
 * ValidationException ve AuthorizationException bu sınıftan türer; böylece ekranlarda
 * tek bir "catch (BusinessException e)" üçünü birden yakalar.
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
