package com.kutuphane.service.circulation;

import com.kutuphane.event.*;

/** Uygulama açılışında Observer aboneliklerini tek noktada kurar. */
public final class CirculationModule {
    private static final ActivityLogObserver LOG = new ActivityLogObserver();
    private static final NotificationObserver NOTIFICATIONS = new NotificationObserver();
    private static final ReservationQueueObserver QUEUE = new ReservationQueueObserver();

    private CirculationModule() {
    }

    public static void registerObservers() {
        var bus = LibraryEventBus.getInstance();
        for (var type : LibraryEventType.values()) {
            bus.subscribe(type, LOG);
            bus.subscribe(type, NOTIFICATIONS);
        }
        bus.subscribe(LibraryEventType.BOOK_RETURNED, QUEUE);
    }
}
