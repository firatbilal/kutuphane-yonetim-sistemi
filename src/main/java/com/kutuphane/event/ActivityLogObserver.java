package com.kutuphane.event;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.*;
import java.time.LocalDateTime;

/** Günlük tutma sorumluluğunu işlem sınıflarından ayırır. */
public final class ActivityLogObserver implements LibraryObserver {
    @Override
    public synchronized void onEvent(LibraryEvent e) {
        try {
            Path dir = Files.createDirectories(Path.of("logs"));
            Files.writeString(dir.resolve("activity.log"),
                    "%s %s üye=%d kitap=%d kopya=%s%n".formatted(
                            LocalDateTime.now(), e.type(), e.memberId(), e.bookId(), e.copyId()),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ex) {
            throw new UncheckedIOException("Günlük yazılamadı.", ex);
        }
    }
}
