package com.kutuphane.service.circulation;

import java.math.BigDecimal;

/**
 * =====================================================================
 * GEÇİCİ (STUB) DOSYA - Bu dosyanın asıl sahibi AKİF.
 *
 * Doğaç'ın MemberService sınıfı, bir üyeyi silmeden/pasifleştirmeden önce
 * "üyenin elinde kitap veya ödenmemiş cezası var mı?" diye bu metotları çağırır.
 * Akif'in ödünç modülü henüz hazır olmadığı için şimdilik sabit değer döndürüyorlar.
 *
 * AKİF İÇİN NOT:
 *   - Bu dosyanın içini kendi kodunla değiştir (yeni dosya açma, bunu düzenle).
 *   - Aşağıdaki iki metodun adını, parametresini ve dönüş türünü DEĞİŞTİRME.
 *   - Parametresiz public yapıcı (new LoanService()) kalsın.
 *   - Sözleşmedeki diğer metotları (getActiveLoans, getLoanHistory, ...) sen ekleyeceksin.
 * =====================================================================
 */
public class LoanService {

    /** Üyenin henüz iade etmediği kitap sayısı. (Geçici: her zaman 0) */
    public int countActiveLoans(int memberId) {
        return 0;
    }

    /** Üyenin ödenmemiş toplam cezası (TL). (Geçici: her zaman 0) */
    public BigDecimal getUnpaidFineTotal(int memberId) {
        return BigDecimal.ZERO;
    }
}
