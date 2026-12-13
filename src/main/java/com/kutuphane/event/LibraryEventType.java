package com.kutuphane.event;

/** Observer abonelikleri işlem türüne göre ayrılır. */
public enum LibraryEventType {
    BOOK_LENT, BOOK_RETURNED, RESERVATION_CREATED, RESERVATION_READY, RESERVATION_CANCELLED
}
