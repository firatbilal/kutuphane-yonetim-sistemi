package com.kutuphane.model.circulation;

import java.time.LocalDateTime;

/** notifications.is_read alanı read özelliğine eşlenir. */
public class Notification {
    private int id;
    private int userId;
    private String message;
    private LocalDateTime createdAt;
    private boolean read;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }
}
