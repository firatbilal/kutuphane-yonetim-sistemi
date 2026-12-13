package com.kutuphane.service.circulation;

import com.kutuphane.config.SessionManager;
import com.kutuphane.dao.circulation.NotificationDao;
import com.kutuphane.model.circulation.Notification;
import java.util.List;

/** Üye kimliği ekrandan serbestçe alınmaz. */
public class NotificationService {
    private final NotificationDao dao = new NotificationDao();

    public List<Notification> list() {
        return dao.list(SessionManager.getInstance().requireLogin().getId());
    }

    public int unreadCount() {
        return dao.unread(SessionManager.getInstance().requireLogin().getId());
    }

    public void markRead(int id) {
        dao.markRead(id, SessionManager.getInstance().requireLogin().getId());
    }
}
