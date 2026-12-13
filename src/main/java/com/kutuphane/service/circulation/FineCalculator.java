package com.kutuphane.service.circulation;

import com.kutuphane.config.SystemSettings;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Önizlemede ve kesin iadede aynı hesap kullanılır. Son gün cezasızdır. */
public class FineCalculator {
    public int overdueDays(LocalDate due, LocalDate returned) {
        return Math.toIntExact(Math.max(0, ChronoUnit.DAYS.between(due, returned)));
    }

    public BigDecimal calculate(LocalDate due, LocalDate returned) {
        return SystemSettings.getInstance().getDailyFine()
                .multiply(BigDecimal.valueOf(overdueDays(due, returned)));
    }
}
