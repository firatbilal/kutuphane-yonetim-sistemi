package com.kutuphane.ui.user;

import com.kutuphane.app.SceneNavigator;
import com.kutuphane.config.SessionManager;
import com.kutuphane.model.user.MenuItemDef;
import com.kutuphane.model.user.User;
import com.kutuphane.service.user.AuthService;
import com.kutuphane.util.AlertUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * MainView.fxml ekranının controller'ı: rol bazlı menüyü oluşturur.
 */
public class MainController {

    @FXML
    private Label welcomeLabel;
    @FXML
    private VBox menuBox;
    @FXML
    private StackPane contentArea;

    private Button activeButton;

    @FXML
    private void initialize() {
        User user = SessionManager.getInstance().requireLogin();
        welcomeLabel.setText("Hoş geldin, " + user.getFullName() + " (" + user.getRole().getDisplayName() + ")");

        SceneNavigator.getInstance().setContentArea(contentArea);

        // ROL BAZLI MENÜ: Burada "if (rol == STAFF)" yok!
        // user nesnesi Member ise Member.getMenuItems(), Staff ise Staff.getMenuItems() çalışır (polimorfizm).
        for (MenuItemDef item : user.getMenuItems()) {
            Button button = new Button(item.title());
            button.getStyleClass().add("menu-button");
            button.setMaxWidth(Double.MAX_VALUE);
            button.setOnAction(event -> openPage(button, item));
            menuBox.getChildren().add(button);
        }

        // Giriş yapınca menüdeki ilk ekran otomatik açılır.
        if (!menuBox.getChildren().isEmpty()) {
            ((Button) menuBox.getChildren().get(0)).fire();
        }
    }

    private void openPage(Button button, MenuItemDef item) {
        if (activeButton != null) {
            activeButton.getStyleClass().remove("menu-button-active");
        }
        button.getStyleClass().add("menu-button-active");
        activeButton = button;
        SceneNavigator.getInstance().show(item.fxmlPath());
    }

    @FXML
    private void handleLogout() {
        if (AlertUtil.confirm("Çıkış yapmak istediğinize emin misiniz?")) {
            new AuthService().logout();
            SceneNavigator.getInstance().showLogin();
        }
    }
}
