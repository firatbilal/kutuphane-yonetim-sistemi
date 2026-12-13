package com.kutuphane.event;

import java.util.EnumMap;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArraySet;

/** Observer deseninin Subject rolü. Tüm işlemler aynı aboneliklere ulaşır. */
public final class LibraryEventBus {
    private static final LibraryEventBus INSTANCE = new LibraryEventBus();
    private final EnumMap<LibraryEventType, CopyOnWriteArraySet<LibraryObserver>> observers =
            new EnumMap<>(LibraryEventType.class);

    private LibraryEventBus() {
        for (var type : LibraryEventType.values()) {
            observers.put(type, new CopyOnWriteArraySet<>());
        }
    }

    public static LibraryEventBus getInstance() { return INSTANCE; }

    public void subscribe(LibraryEventType type, LibraryObserver o) {
        observers.get(type).add(Objects.requireNonNull(o));
    }

    public void unsubscribe(LibraryEventType type, LibraryObserver o) {
        observers.get(type).remove(o);
    }

    public void publish(LibraryEvent event) {
        // İşlem kesinleşti. Bir gözlemcinin hatası diğer aboneleri engellememeli.
        for (var observer : observers.get(event.type())) {
            try {
                observer.onEvent(event);
            } catch (RuntimeException ex) {
                System.getLogger(getClass().getName()).log(System.Logger.Level.ERROR,
                        event.type() + " işlenemedi. Gözlemci " + observer.getClass().getName(), ex);
            }
        }
    }
}
