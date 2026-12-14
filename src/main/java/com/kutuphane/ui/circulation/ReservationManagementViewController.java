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

public class ReservationManagementViewController {
    @FXML private TableView<Reservation> rows;
    @FXML private Label result;
    private final ReservationService service = new ReservationService();
    private final BookService books = new BookService();
    @FXML private ComboBox<String> filter;
    @FXML private TextField barcode;
    private final java.util.Map<Integer,String> titles = new java.util.HashMap<>();
    private final java.util.Map<Integer,String> memberNames = new java.util.HashMap<>();
    private final java.util.Map<Integer,String> barcodes = new java.util.HashMap<>();
    private final CopyService copies = new CopyService();
    private final com.kutuphane.service.user.MemberService members = new com.kutuphane.service.user.MemberService();
    private final java.util.Map<Integer,String> positions = new java.util.HashMap<>();
    private final String[] labels = {"Bekliyor", "Hazır", "Teslim edildi", "İptal edildi"};

    @FXML private void initialize() {
        SessionManager.getInstance().requireStaff();
        filter.getItems().add("Tüm durumlar");
        filter.getItems().addAll(labels);
        filter.getSelectionModel().selectFirst();
        filter.setOnAction(e -> refresh());
        column("Üye", r -> memberNames.getOrDefault(r.getMemberId(), "—"), 170);
        column("Kitap", r -> titles.get(r.getBookId()), 210);
        column("Durum", r -> labels[r.getStatus().ordinal()], 110);
        column("Kopya barkodu", r -> r.getCopyId() == null ? "—" : barcodes.getOrDefault(r.getCopyId(), "—"), 170);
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
            int index = filter.getSelectionModel().getSelectedIndex();
            var data = service.list(index <= 0 ? null : ReservationStatus.values()[index-1]);
            titles.clear();
            positions.clear();
            memberNames.clear();
            barcodes.clear();
            for (var r : data) {
                titles.computeIfAbsent(r.getBookId(), id -> books.findById(id).map(b -> b.getTitle()).orElse("—"));
                // Personel iç numara (2) yerine üye numarası ve adını görsün: U0001 • Ayşe Yılmaz
                memberNames.computeIfAbsent(r.getMemberId(), id -> members.findById(id)
                        .map(m -> m.getUserNo() + " • " + m.getFullName()).orElse("—"));
                if (r.getCopyId() != null)
                    barcodes.computeIfAbsent(r.getCopyId(), id -> copies.findById(id).map(c -> c.getBarcode()).orElse("—"));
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
                result.setText("Rezervasyon iptal edildi.");
                refresh();
            }
        });
    }

    @FXML private void assign() {
        run(() -> {
            var copy = new CopyService().findByBarcode(barcode.getText().strip())
                    .orElseThrow(() -> new BusinessException("Kopya bulunamadı."));
            service.assignCopy(selected(), copy.getId());
            result.setText("Kopya ayrıldı.");
            refresh();
        });
    }

    @FXML private void expire() {
        run(() -> {
            if (AlertUtil.confirm("Süresi dolan hazır rezervasyonlar iptal edilsin mi?")) {
                result.setText(service.cancelExpired() + " rezervasyon iptal edildi.");
                refresh();
            }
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
