package com.kutuphane.ui.user;

import com.kutuphane.config.SessionManager;
import com.kutuphane.config.SystemSettings;
import com.kutuphane.exception.BusinessException;
import com.kutuphane.service.user.SettingsService;
import com.kutuphane.util.AlertUtil;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;

/**
 * SettingsView.fxml ekranının controller'ı (yalnızca personel).
 * Kutulara, SystemSettings (Singleton) nesnesindeki güncel değerler yazılır.
 */
public class SettingsController {

    @FXML
    private TextField maxLoansField;
    @FXML
    private TextField loanDaysField;
    @FXML
    private TextField dailyFineField;
    @FXML
    private TextField holdDaysField;

    private final SettingsService settingsService = new SettingsService();

    @FXML
    private void initialize() {
        SessionManager.getInstance().requireStaff();
        showCurrentValues();
    }

    private void showCurrentValues() {
        SystemSettings settings = SystemSettings.getInstance();
        maxLoansField.setText(String.valueOf(settings.getMaxLoans()));
        loanDaysField.setText(String.valueOf(settings.getLoanDays()));
        dailyFineField.setText(settings.getDailyFine().toPlainString());
        holdDaysField.setText(String.valueOf(settings.getReservationHoldDays()));
    }

    @FXML
    private void handleSave() {
        try {
            settingsService.updateSettings(maxLoansField.getText(), loanDaysField.getText(),
                    dailyFineField.getText(), holdDaysField.getText());
            showCurrentValues();
            AlertUtil.info("Ayarlar kaydedildi. Bundan sonraki ödünç ve iade işlemlerinde yeni değerler kullanılacak.");
        } catch (BusinessException e) {
            AlertUtil.error(e.getMessage());
        }
    }

    @FXML
    private void handleReset() {
        showCurrentValues();
    }
}
