package com.kutuphane.event;

import com.kutuphane.service.circulation.ReservationService;

/** Observer iade olayına tepki verir. Atamayı servis kendi transaction'ında yürütür. */
public final class ReservationQueueObserver implements LibraryObserver {
    @Override public void onEvent(LibraryEvent e) {
        if (e.type() == LibraryEventType.BOOK_RETURNED)
            new ReservationService().assignReturnedCopy(e.bookId(), e.copyId());
    }
}
