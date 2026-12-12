package com.kutuphane.ui.user;

import com.kutuphane.config.SessionManager;
import com.kutuphane.exception.BusinessException;
import com.kutuphane.model.user.Member;
import com.kutuphane.service.user.MemberService;
import com.kutuphane.util.AlertUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * MemberFormView.fxml ekranının controller'ı.
 * setMember(...) çağrılmazsa "yeni üye", çağrılırsa "düzenleme" modunda çalışır.
 */
public class MemberFormController {

    @FXML
    private Label titleLabel;
    @FXML
    private TextField firstNameField;
    @FXML
    private TextField lastNameField;
    @FXML
    private TextField usernameField;
    @FXML
    private TextField emailField;
    @FXML
    private TextField phoneField;
    @FXML
    private Label passwordLabel;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label passwordHintLabel;
    @FXML
    private Label errorLabel;

    private final MemberService memberService = new MemberService();

    /** null ise yeni üye ekleniyor, değilse bu üye düzenleniyor. */
    private Member editingMember;
    private boolean saved;

    @FXML
    private void initialize() {
        SessionManager.getInstance().requireStaff();
        errorLabel.setText("");
        passwordHintLabel.setText("Üye bu kullanıcı adı ve şifreyle giriş yapacak. Şifre en az 6 karakter olmalı.");
    }

    /** Düzenleme modu: formu seçilen üyenin bilgileriyle doldurur. */
    public void setMember(Member member) {
        this.editingMember = member;
        titleLabel.setText("Üyeyi Düzenle (" + member.getUserNo() + ")");
        firstNameField.setText(member.getFirstName());
        lastNameField.setText(member.getLastName());
        usernameField.setText(member.getUsername());
        emailField.setText(member.getEmail());
        phoneField.setText(member.getPhone() == null ? "" : member.getPhone());
        passwordLabel.setText("Yeni şifre");
        passwordHintLabel.setText("Şifreyi değiştirmek istemiyorsanız boş bırakın.");
    }

    @FXML
    private void handleSave() {
        try {
            if (editingMember == null) {
                Member created = memberService.createMember(firstNameField.getText(), lastNameField.getText(),
                        usernameField.getText(), emailField.getText(), phoneField.getText(), passwordField.getText());
                AlertUtil.info("Üye kaydedildi. Üye numarası: " + created.getUserNo());
            } else {
                memberService.updateMember(editingMember.getId(), firstNameField.getText(), lastNameField.getText(),
                        usernameField.getText(), emailField.getText(), phoneField.getText(), passwordField.getText());
                AlertUtil.info("Üye bilgileri güncellendi.");
            }
            saved = true;
            closeWindow();
        } catch (BusinessException e) {
            // Form kapanmaz; kullanıcı hatayı görüp düzeltir.
            errorLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        closeWindow();
    }

    /** Liste ekranı, pencere kapandıktan sonra "kaydedildi mi?" diye sorar. */
    public boolean isSaved() {
        return saved;
    }

    private void closeWindow() {
        Stage stage = (Stage) titleLabel.getScene().getWindow();
        stage.close();
    }
}
