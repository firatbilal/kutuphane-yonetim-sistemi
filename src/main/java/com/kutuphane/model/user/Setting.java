package com.kutuphane.model.user;

/**
 * settings tablosundaki bir satır: ayarın adı (key) ve değeri (value).
 * Örnek: key = "MAX_LOANS", value = "3".
 *
 * "record", yalnızca veri taşıyan küçük sınıfları kısa yazmanın Java 16+ yoludur.
 * Java bizim yerimize yapıcıyı ve key(), value() okuma metotlarını oluşturur.
 */
public record Setting(String key, String value) {
}
