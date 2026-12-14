package com.kutuphane.service.circulation.operation;

import com.kutuphane.config.*;
import com.kutuphane.event.*;
import com.kutuphane.exception.*;
import com.kutuphane.service.catalog.BookService;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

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

    private static final DateTimeFormatter TR_DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    /** Bildirimlerde kitap numarası yerine tırnak içinde kitap adı gösterilir. */
    protected String bookTitle(int bookId) {
        return new BookService().findById(bookId).map(b -> "\"" + b.getTitle() + "\"").orElse("Kitap");
    }

    protected String trDate(LocalDate date) {
        return date == null ? "—" : date.format(TR_DATE);
    }

    protected void requireMemberOrStaff(int memberId) {
        var session = SessionManager.getInstance();
        if (session.requireLogin().getId() != memberId) session.requireStaff();
    }
}
