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
import com.kutuphane.service.user.MemberService;
import com.kutuphane.model.user.Member;
import java.util.List;

public class LendViewController {
    @FXML private TextField search, barcode;
    @FXML private ComboBox<String> members;
    @FXML private Label summary, book, result;
    private List<Member> matches = List.of();
    private final LoanService service = new LoanService();

    @FXML private void initialize() {
        SessionManager.getInstance().requireStaff();
        barcode.textProperty().addListener((o,a,b) -> book.setText(""));
    }

    @FXML private void find() {
        run(() -> {
            members.getItems().clear();
            summary.setText("");
            matches = new MemberService().search(search.getText().strip());
            for (var m : matches) members.getItems().add(m.getUserNo() + " • " + m.getFullName());
            if (matches.isEmpty()) throw new BusinessException("Üye bulunamadı.");
            members.getSelectionModel().selectFirst();
        });
    }

    private int selected() {
        int index = members.getSelectionModel().getSelectedIndex();
        if (index < 0) throw new BusinessException("Üye seçiniz.");
        return matches.get(index).getId();
    }

    @FXML private void details() {
        if (members.getSelectionModel().isEmpty()) return;
        run(() -> {
            int id = selected();
            summary.setText("Aktif ödünç  %d / %d     Gecikmiş  %d     Borç  %s TL".formatted(
                    service.countActiveLoans(id), SystemSettings.getInstance().getMaxLoans(),
                    service.getOverdueLoans(id).size(), service.getUnpaidFineTotal(id)));
        });
    }

    @FXML private void inspect() {
        run(() -> {
            var c = new CopyService().findByBarcode(barcode.getText().strip())
                    .orElseThrow(() -> new BusinessException("Barkod bulunamadı."));
            var title = new BookService().findById(c.getBookId()).orElseThrow(
                    () -> new BusinessException("Kitap bulunamadı.")).getTitle();
            book.setText(title + " • " + c.getState().getStatus().getDisplayName());
        });
    }

    @FXML private void lend() {
        result.setText("");
        run(() -> {
            var loan = service.lend(selected(), barcode.getText().strip());
            result.setText("Ödünç verildi. Son iade tarihi " + loan.getDueDate());
            barcode.clear();
            details();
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
