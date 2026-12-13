package com.kutuphane.ui.circulation;

import com.kutuphane.config.*;
import com.kutuphane.exception.*;
import com.kutuphane.model.circulation.*;
import com.kutuphane.service.circulation.*;
import com.kutuphane.service.catalog.*;
import com.kutuphane.util.AlertUtil;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.time.LocalDate;

public class NotificationsViewController {
    @FXML private ListView<Notification> rows;
    @FXML private Label unread;
    private final NotificationService service = new NotificationService();

    @FXML private void initialize() {
        SessionManager.getInstance().requireLogin();
        rows.setPlaceholder(new Label("Henüz bildirim yok."));
        rows.setCellFactory(view -> new ListCell<>() {
            @Override protected void updateItem(Notification n, boolean empty) {
                super.updateItem(n, empty);
                setWrapText(true);
                setText(empty || n == null ? null : (n.isRead() ? "Okundu" : "● Yeni")
                        + "     " + n.getCreatedAt().toString().replace('T',' ') + "\n" + n.getMessage());
            }
        });
        refresh();
    }

    @FXML private void refresh() {
        run(() -> {
            rows.getItems().setAll(service.list());
            unread.setText(service.unreadCount() + " okunmamış bildirim");
        });
    }

    @FXML private void read() {
        run(() -> {
            var n = rows.getSelectionModel().getSelectedItem();
            if (n == null) throw new BusinessException("Bildirim seçiniz.");
            service.markRead(n.getId());
            refresh();
        });
    }

    // Ekranda yalnızca kullanıcıya uygun hata açıklaması gösterilir.
    private void run(Runnable action) {
        try {
            action.run();
        } catch (BusinessException e) {
            AlertUtil.error(e.getMessage());
        } catch (DataAccessException e) {
            AlertUtil.error(AlertUtil.friendlyMessage(e));
        } catch (NumberFormatException e) {
            AlertUtil.error("Geçerli bir numara giriniz.");
        }
    }
}
