package com.kutuphane.ui.user;

import com.kutuphane.config.SessionManager;
import com.kutuphane.exception.BusinessException;
import com.kutuphane.model.user.User;
import com.kutuphane.service.user.AuthService;
import com.kutuphane.service.user.MemberService;
import com.kutuphane.util.AlertUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.time.format.DateTimeFormatter;

/**
 * ProfileView.fxml ekranının controller'ı.
 * Her zaman OTURUMDAKİ kullanıcının bilgilerini gösterir; başka birinin id'sini almaz.
 * Böylece "üye yalnızca kendi profilini görür" kuralı sağlanır.
 */
public class ProfileController {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    @FXML
    private Label userNoLabel;
    @FXML
    private Label fullNameLabel;
    @FXML
    private Label usernameLabel;
    @FXML
    private Label roleLabel;
    @FXML
    private Label createdAtLabel;
    @FXML
    private TextField emailField;
    @FXML
    private TextField phoneField;
    @FXML
    private PasswordField currentPasswordField;
    @FXML
    private PasswordField newPasswordField;
    @FXML
    private PasswordField repeatPasswordField;

    private final MemberService memberService = new MemberService();
    private final AuthService authService = new AuthService();

    @FXML
    private void initialize() {
        showUser(SessionManager.getInstance().requireLogin());
    }

    private void showUser(User user) {
        userNoLabel.setText(user.getUserNo());
        fullNameLabel.setText(user.getFullName());
        usernameLabel.setText(user.getUsername());
        roleLabel.setText(user.getRole().getDisplayName());
        createdAtLabel.setText(user.getCreatedAt() == null ? "-" : user.getCreatedAt().format(DATE_FORMAT));
        emailField.setText(user.getEmail());
        phoneField.setText(user.getPhone() == null ? "" : user.getPhone());
    }

    @FXML
    private void handleSaveContact() {
        try {
            memberService.updateOwnContactInfo(emailField.getText(), phoneField.getText());
            showUser(SessionManager.getInstance().getCurrentUser());
            AlertUtil.info("İletişim bilgileriniz güncellendi.");
        } catch (BusinessException e) {
            AlertUtil.error(e.getMessage());
        }
    }

    @FXML
    private void handleChangePassword() {
        try {
            authService.changePassword(currentPasswordField.getText(), newPasswordField.getText(),
                    repeatPasswordField.getText());
            currentPasswordField.clear();
            newPasswordField.clear();
            repeatPasswordField.clear();
            AlertUtil.info("Şifreniz değiştirildi. Bir sonraki girişte yeni şifrenizi kullanın.");
        } catch (BusinessException e) {
            AlertUtil.error(e.getMessage());
        }
    }
}
