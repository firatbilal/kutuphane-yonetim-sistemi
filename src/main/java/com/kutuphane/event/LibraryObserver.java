package com.kutuphane.event;

/** Observer deseni, yayıncının somut gözlemcileri tanıma gereksinimini kaldırır. */
@FunctionalInterface
public interface LibraryObserver {
    void onEvent(LibraryEvent e);
}
