package com.kutuphane.event;

import java.util.Objects;

/** Değişmez olay sayesinde tüm gözlemciler aynı bilgiyi alır. Sırada henüz kopya olmayabilir. */
public record LibraryEvent(LibraryEventType type, int memberId, int bookId, Integer copyId, String message) {
    public LibraryEvent {
        Objects.requireNonNull(type);
        Objects.requireNonNull(message);
        if (type == LibraryEventType.BOOK_RETURNED) {
            Objects.requireNonNull(copyId, "İade için kopya gereklidir.");
        }
    }
}
