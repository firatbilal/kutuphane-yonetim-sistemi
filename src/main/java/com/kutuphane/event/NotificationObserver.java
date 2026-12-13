package com.kutuphane.event;

import com.kutuphane.dao.circulation.NotificationDao;

/** Olaydaki Türkçe mesaj yalnızca ilgili üyenin gelen kutusuna eklenir. */
public final class NotificationObserver implements LibraryObserver {
    @Override public void onEvent(LibraryEvent e) {
        new NotificationDao().insert(e.memberId(), e.message());
    }
}
