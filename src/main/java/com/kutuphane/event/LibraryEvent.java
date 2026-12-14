package com.kutuphane.event;

import java.util.Objects;
import com.kutuphane.config.SystemSettings;
import com.kutuphane.model.circulation.Reservation;

/** Değişmez olay sayesinde tüm gözlemciler aynı bilgiyi alır. Sırada henüz kopya olmayabilir. */
public record LibraryEvent(LibraryEventType type, int memberId, int bookId, Integer copyId, String message) {
    /** Elle atama, iade, iptal ve süre sonu aynı bildirimi üretir. Üye kitap numarasını bilmez, adını görür. */
    public static LibraryEvent ready(Reservation row, int copyId, String bookTitle) {
        return new LibraryEvent(LibraryEventType.RESERVATION_READY, row.getMemberId(),
                row.getBookId(), copyId, "Rezerve ettiğiniz " + bookTitle + " kitabı hazır. "
                + SystemSettings.getInstance().getReservationHoldDays() + " gün içinde kütüphaneden alınız.");
    }

    public LibraryEvent {
        Objects.requireNonNull(type);
        Objects.requireNonNull(message);
        if (type == LibraryEventType.BOOK_RETURNED) {
            Objects.requireNonNull(copyId, "İade için kopya gereklidir.");
        }
    }
}
