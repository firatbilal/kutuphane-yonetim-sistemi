package com.kutuphane.dao.circulation;

import com.kutuphane.dao.BaseDao;
import com.kutuphane.exception.*;
import com.kutuphane.model.circulation.*;
import java.sql.*;
import java.time.*;
import java.util.List;

/** Okundu güncellemesinde bildirim sahibi de denetlenir. */
public class NotificationDao extends BaseDao<Notification> {
    @Override protected String getTableName() { return "notifications"; }

    @Override protected Notification mapRow(ResultSet rs) throws SQLException {
        Notification n = new Notification();
        n.setId(rs.getInt("id"));
        n.setUserId(rs.getInt("user_id"));
        n.setMessage(rs.getString("message"));
        n.setRead(rs.getBoolean("is_read"));
        n.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));
        return n;
    }

    public void insert(int id, String message) {
        executeInsert("INSERT INTO notifications(user_id,message) VALUES(?,?)", id, message);
    }

    public List<Notification> list(int id) {
        return queryList("SELECT * FROM notifications WHERE user_id=? ORDER BY created_at DESC,id DESC", id);
    }

    public void markRead(int id, int userId) {
        executeUpdate("UPDATE notifications SET is_read=TRUE WHERE id=? AND user_id=?", id, userId);
    }

    public int unread(int userId) {
        return queryInt("SELECT COUNT(*) FROM notifications WHERE user_id=? AND is_read=FALSE", userId);
    }
}
