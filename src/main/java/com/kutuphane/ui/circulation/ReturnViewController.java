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

public class ReturnViewController {
    @FXML private TextField barcode;
    @FXML private DatePicker date;
    @FXML private CheckBox damaged;
    @FXML private Label details, amount;
    @FXML private Button pay, submit;
    private final LoanService service = new LoanService();
    private LoanView current;
    private int returnedId;

    @FXML private void initialize() {
        SessionManager.getInstance().requireStaff();
        date.setValue(LocalDate.now());
        barcode.textProperty().addListener((o,a,b) -> clear());
        date.valueProperty().addListener((o,a,b) -> preview());
    }

    private void clear() {
        current = null;
        details.setText("");
        amount.setText("");
        pay.setDisable(true);
        submit.setDisable(true);
        damaged.setSelected(false);
    }

    @FXML private void find() {
        clear();
        run(() -> {
            current = service.preview(barcode.getText().strip());
            details.setText("%s • %s%nÖdünç tarihi %s     Son iade %s".formatted(
                    current.getMemberName(), current.getBookTitle(), current.getLoanDate(), current.getDueDate()));
            preview();
        });
    }

    private void preview() {
        if (current == null) return;
        var day = date.getValue();
        boolean invalid = day == null || day.isBefore(current.getLoanDate()) || day.isAfter(LocalDate.now());
        submit.setDisable(invalid);
        var calc = new FineCalculator();
        amount.setText(invalid ? "Geçerli bir iade tarihi seçin." :
                calc.overdueDays(current.getDueDate(), day) + " gün gecikme • "
                + calc.calculate(current.getDueDate(), day) + " TL");
    }

    @FXML private void receive() {
        run(() -> {
            var l = service.returnCopy(barcode.getText().strip(), date.getValue(), damaged.isSelected());
            current = null;
            returnedId = l.getId();
            submit.setDisable(true);
            amount.setText("İade alındı • " + l.getOverdueDays() + " gün • " + l.getFineAmount() + " TL");
            pay.setDisable(l.getFineAmount().signum() == 0);
        });
    }

    @FXML private void paid() {
        run(() -> {
            service.markFinePaid(returnedId);
            pay.setDisable(true);
            amount.setText("Ceza ödendi.");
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
