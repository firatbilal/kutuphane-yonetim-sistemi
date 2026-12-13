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
import javafx.beans.property.SimpleStringProperty;
import java.util.function.Function;

public class MyReservationsViewController {
    @FXML private TableView<Reservation> rows;
    @FXML private Label result;
    private final ReservationService service = new ReservationService();
    private final BookService books = new BookService();
    @FXML private TextField title;
    @FXML private ComboBox<String> matches;
    private java.util.List<com.kutuphane.model.catalog.BookSearchResult> found = java.util.List.of();
    private final java.util.Map<Integer,String> titles = new java.util.HashMap<>();
    private final java.util.Map<Integer,String> positions = new java.util.HashMap<>();
    private final String[] labels = {"Bekliyor", "Hazır", "Teslim edildi", "İptal edildi"};

    @FXML private void initialize() {
        SessionManager.getInstance().requireLogin();
        column("Kitap", r -> titles.get(r.getBookId()), 210);
        column("Durum", r -> labels[r.getStatus().ordinal()], 110);
        column("Sıra", r -> positions.getOrDefault(r.getId(), "—"), 65);
        column("Talep zamanı", r -> r.getRequestDate().toString().replace('T',' '), 175);
        column("Hazır tarihi", r -> r.getReadyDate() == null ? "—" : r.getReadyDate().toString(), 110);
        rows.setPlaceholder(new Label("Rezervasyon yok."));
        refresh();
    }

    private void column(String name, Function<Reservation,String> value, int width) {
        TableColumn<Reservation,String> col = new TableColumn<>(name);
        col.setPrefWidth(width);
        col.setCellValueFactory(c -> new SimpleStringProperty(value.apply(c.getValue())));
        rows.getColumns().add(col);
    }

    @FXML private void refresh() {
        run(() -> {
            var data = service.list(SessionManager.getInstance().requireLogin().getId());
            titles.clear();
            positions.clear();
            for (var r : data) {
                titles.computeIfAbsent(r.getBookId(), id -> books.findById(id).map(b -> b.getTitle()).orElse("—"));
                if (r.getStatus() == ReservationStatus.WAITING)
                    positions.put(r.getId(), Integer.toString(service.position(r.getId())));
            }
            rows.getItems().setAll(data);
        });
    }

    private int selected() {
        var row = rows.getSelectionModel().getSelectedItem();
        if (row == null) throw new BusinessException("Rezervasyon seçiniz.");
        return row.getId();
    }

    @FXML private void cancel() {
        run(() -> {
            int id = selected();
            if (AlertUtil.confirm("Seçilen rezervasyon iptal edilsin mi?")) {
                service.cancel(id);
                rows.fireEvent(new javafx.event.Event(NotificationsViewController.UNREAD_CHANGED));
                result.setText("Rezervasyon iptal edildi.");
                refresh();
            }
        });
    }

    @FXML private void search() {
        run(() -> {
            matches.getItems().clear();
            found = books.search("Başlık", title.getText().strip());
            for (var item : found) matches.getItems().add(item.getBook().getTitle() + " • " + item.getBook().getIsbn());
            if (found.isEmpty()) throw new BusinessException("Kitap bulunamadı.");
            matches.getSelectionModel().selectFirst();
        });
    }

    @FXML private void create() {
        run(() -> {
            int index = matches.getSelectionModel().getSelectedIndex();
            if (index < 0) throw new BusinessException("Kitap seçiniz.");
            service.createReservation(SessionManager.getInstance().requireLogin().getId(),
                    found.get(index).getBook().getId());
            result.setText("Rezervasyon sıraya alındı.");
            rows.fireEvent(new javafx.event.Event(NotificationsViewController.UNREAD_CHANGED));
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
