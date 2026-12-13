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
import javafx.scene.control.cell.PropertyValueFactory;

public class MyLoansViewController {
    @FXML private TableView<LoanView> active, overdue, history;
    @FXML private Label total;
    private final LoanService service = new LoanService();
    private int memberId;

    @FXML private void initialize() {
        memberId = SessionManager.getInstance().requireLogin().getId();
        for (var table : java.util.List.of(active, overdue, history)) {
            table.setPlaceholder(new Label("Bu listede kayıt yok."));
            column(table, "Kitap", "bookTitle", 185);
            column(table, "Barkod", "barcode", 185);
            column(table, "Ödünç", "loanDate", 102);
            column(table, "Son iade", "dueDate", 102);
            column(table, "İade", "returnDate", 102);
            column(table, "Gün", "overdueDays", 58);
            column(table, "Ceza (TL)", "fineAmount", 88);
            if (table == history) {
                TableColumn<LoanView,String> paid = new TableColumn<>("Ödeme");
                paid.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                        c.getValue().getFineAmount().signum() == 0 ? "—" :
                        c.getValue().isFinePaid() ? "Ödendi" : "Bekliyor"));
                table.getColumns().add(paid);
            }
        }
        refresh();
    }

    private void column(TableView<LoanView> table, String title, String property, int width) {
        TableColumn<LoanView,Object> col = new TableColumn<>(title);
        col.setCellValueFactory(new PropertyValueFactory<>(property));
        col.setPrefWidth(width);
        table.getColumns().add(col);
    }

    @FXML private void refresh() {
        run(() -> {
            active.getItems().setAll(service.getActiveLoans(memberId));
            overdue.getItems().setAll(service.getOverdueLoans(memberId));
            history.getItems().setAll(service.getLoanHistory(memberId));
            total.setText("Ödenmemiş ceza  " + service.getUnpaidFineTotal(memberId) + " TL");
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
