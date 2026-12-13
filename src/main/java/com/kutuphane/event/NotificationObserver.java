package com.kutuphane.event;

import com.kutuphane.dao.circulation.NotificationDao;
import com.kutuphane.exception.DataAccessException;
import java.sql.SQLException;

/** Olaydaki Türkçe mesaj yalnızca ilgili üyenin gelen kutusuna eklenir. */
public final class NotificationObserver implements LibraryObserver {
    @Override public void onEvent(LibraryEvent e) {
        var dao = new NotificationDao();
        try {
            dao.insert(e.memberId(), e.message());
        } catch (DataAccessException ex) {
            // Yalnızca MySQL'in geri aldığı kilit hatalarını bir kez yeniden dene.
            // Bağlantı kesintisinde kayıt sonucu belirsizdir, çift bildirim üretme.
            if (!(ex.getCause() instanceof SQLException sql)
                    || (sql.getErrorCode() != 1213 && sql.getErrorCode() != 1205)) throw ex;
            dao.insert(e.memberId(), e.message());
        }
    }
}
