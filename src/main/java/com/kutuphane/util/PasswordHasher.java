package com.kutuphane.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Şifreleri SHA-256 ile özetler (hash).
 *
 * Neden? Veritabanında şifreler düz metin olarak durursa, veritabanını gören herkes
 * şifreleri de görür. Özet tek yönlüdür: "admin123" -> "240be518..." hesaplanır ama
 * "240be518..." değerinden "admin123" geri bulunamaz.
 * Girişte, kullanıcının yazdığı şifrenin özeti alınıp veritabanındaki özetle karşılaştırılır.
 */
public final class PasswordHasher {

    private PasswordHasher() {
        // Yardımcı sınıf: nesnesi oluşturulmaz, metotları static'tir.
    }

    /** Verilen şifrenin 64 karakterlik SHA-256 özetini döndürür. */
    public static String hash(String plainPassword) {
        String text = plainPassword == null ? "" : plainPassword;
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(text.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 her Java sürümünde bulunur; buraya düşülmez.
            throw new IllegalStateException("SHA-256 algoritması bulunamadı", e);
        }
    }

    /** Yazılan şifre, kayıtlı özetle eşleşiyor mu? */
    public static boolean matches(String plainPassword, String storedHash) {
        if (storedHash == null) {
            return false;
        }
        byte[] expected = storedHash.toLowerCase().getBytes(StandardCharsets.UTF_8);
        byte[] actual = hash(plainPassword).getBytes(StandardCharsets.UTF_8);
        // MessageDigest.isEqual, karşılaştırmayı her zaman aynı sürede yapar (güvenli karşılaştırma).
        return MessageDigest.isEqual(expected, actual);
    }
}
