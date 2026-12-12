package com.kutuphane.ui.user;

import com.kutuphane.app.SceneNavigator;
import com.kutuphane.exception.BusinessException;
import com.kutuphane.exception.DataAccessException;
import com.kutuphane.service.user.AuthService;
import com.kutuphane.util.AlertUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * LoginView.fxml ekranının controller'ı.
 * Controller yalnızca ekranla ilgilenir: kutulardaki yazıyı alır, servisi çağırır,
 * sonucu ekranda gösterir. Şifre kontrolü gibi iş kuralları AuthService'tedir.
 */
public class LoginController {

    // Bu alanlar FXML'deki fx:id="loginField" vb. ile otomatik doldurulur.
    @FXML
    private TextField loginField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label errorLabel;

    private final AuthService authService = new AuthService();

    /** Ekran yüklendikten hemen sonra JavaFX tarafından otomatik çağrılır. */
    @FXML
    private void initialize() {
        errorLabel.setText("");
    }

    /** "Giriş Yap" düğmesine basılınca (veya Enter'a basılınca) çalışır. */
    @FXML
    private void handleLogin() {
        try {
            authService.login(loginField.getText(), passwordField.getText());
            SceneNavigator.getInstance().showMain();
        } catch (BusinessException e) {
            // Hatalı şifre, boş alan, pasif hesap...
            errorLabel.setText(e.getMessage());
            passwordField.clear();
        } catch (DataAccessException e) {
            // MySQL kapalı, db.properties yok veya şifre yanlış...
            AlertUtil.error(e.getMessage());
        }
    }
}
