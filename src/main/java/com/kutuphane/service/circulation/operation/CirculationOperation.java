package com.kutuphane.service.circulation.operation;

import com.kutuphane.config.*;
import com.kutuphane.event.*;
import com.kutuphane.exception.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Template Method: alt sınıflar adımları doldurur, sıralamayı değiştiremez. */
public abstract class CirculationOperation {
    protected final List<LibraryEvent> events = new ArrayList<>();

    public final void execute() {
        synchronized (DatabaseConnection.getInstance()) {
            events.clear();
            try {
                Connection connection = DatabaseConnection.getInstance().getConnection();
                if (!connection.getAutoCommit()) throw new BusinessException("Başka bir işlem sürüyor.");
                connection.setAutoCommit(false);
                try {
                    try {
                        validate();
                        perform();
                        save();
                        connection.commit();
                    } catch (RuntimeException | SQLException ex) {
                        try {
                            connection.rollback();
                        } catch (SQLException failure) {
                            ex.addSuppressed(failure);
                        }
                        throw ex;
                    }
                    // Aboneler kendi işlemlerine başlayabilsin. Kesinleşen kayıt geri alınamaz.
                    connection.setAutoCommit(true);
                    publishEvents();
                } finally {
                    connection.setAutoCommit(true);
                }
            } catch (BusinessException ex) {
                throw ex;
            } catch (SQLException | RuntimeException ex) {
                throw new BusinessException("İşlem tamamlanamadı. Kayıtları kontrol edin.", ex);
            }
        }
    }

    protected abstract void validate();
    protected abstract void perform();
    protected abstract void save();

    protected void publishEvents() {
        events.forEach(LibraryEventBus.getInstance()::publish);
    }

    protected void requireMemberOrStaff(int memberId) {
        var session = SessionManager.getInstance();
        if (session.requireLogin().getId() != memberId) session.requireStaff();
    }
}
