package com.kutuphane.app;

import com.kutuphane.util.AlertUtil;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.function.Consumer;

/**
 * Ekranlar arasında geçişi yöneten sınıf (o da bir Singleton).
 *
 *  - showLogin() / showMain(): pencerenin tamamını değiştirir.
 *  - show(fxmlYolu): ana penceredeki orta alana (contentArea) bir ekran yükler.
 *  - openDialog(...): form gibi küçük bir pencereyi ayrı açar ve kapanmasını bekler.
 *
 * Ekip arkadaşlarının ekranı henüz projede yoksa uygulama çökmez; orta alanda
 * "Bu ekran henüz eklenmedi" yazısı görünür.
 */
public final class SceneNavigator {

    private static final SceneNavigator INSTANCE = new SceneNavigator();
    private static final String CSS = "/css/app.css";

    private Stage stage;
    private StackPane contentArea;

    private SceneNavigator() {
    }

    public static SceneNavigator getInstance() {
        return INSTANCE;
    }

    /** MainApp, uygulama açılırken ana pencereyi buraya verir. */
    public void init(Stage primaryStage) {
        this.stage = primaryStage;
    }

    /** Giriş ekranını gösterir (açılışta ve çıkış yapınca). */
    public void showLogin() {
        Parent root = loadRoot(ViewPaths.LOGIN);
        if (root != null) {
            setScene(root);
        }
    }

    /** Ana ekranı (sol menü + orta alan) gösterir. Giriş başarılı olunca çağrılır. */
    public void showMain() {
        Parent root = loadRoot(ViewPaths.MAIN);
        if (root != null) {
            setScene(root);
        }
    }

    /** MainController, orta alanı buraya kaydeder. */
    public void setContentArea(StackPane contentArea) {
        this.contentArea = contentArea;
    }

    /**
     * Ana penceredeki orta alana bir ekran yükler ve o ekranın controller'ını döndürür.
     * Örnek: MemberDetailController c = SceneNavigator.getInstance().show(ViewPaths.MEMBER_DETAIL);
     *        c.setMemberId(5);
     */
    public <T> T show(String fxmlPath) {
        if (contentArea == null) {
            throw new IllegalStateException("Ana ekran henüz açılmadı.");
        }
        URL url = getClass().getResource(fxmlPath);
        if (url == null) {
            contentArea.getChildren().setAll(createPlaceholder(fxmlPath));
            return null;
        }
        try {
            FXMLLoader loader = new FXMLLoader(url);
            Parent view = loader.load();
            contentArea.getChildren().setAll(view);
            return loader.getController();
        } catch (IOException | RuntimeException e) {
            // Ör. üye, personel ekranını açmaya çalışırsa controller AuthorizationException fırlatır.
            AlertUtil.showException(e);
            return null;
        }
    }

    /**
     * Ayrı bir pencere (diyalog) açar ve kullanıcı kapatana kadar bekler.
     * initializer: pencere görünmeden önce controller'a veri vermek için (ör. düzenlenecek üye).
     * Pencere kapandıktan sonra controller döndürülür (ör. "kaydedildi mi?" diye sormak için).
     */
    public <T> T openDialog(String fxmlPath, String title, Consumer<T> initializer) {
        try {
            FXMLLoader loader = new FXMLLoader(requireResource(fxmlPath));
            Parent root = loader.load();
            T controller = loader.getController();
            if (initializer != null) {
                initializer.accept(controller);
            }
            Stage dialog = new Stage();
            dialog.initOwner(stage);
            dialog.initModality(Modality.WINDOW_MODAL); // diyalog açıkken ana pencere tıklanamaz
            dialog.setTitle(title);
            dialog.setResizable(false);
            Scene scene = new Scene(root);
            applyCss(scene);
            dialog.setScene(scene);
            dialog.showAndWait();
            return controller;
        } catch (IOException | RuntimeException e) {
            AlertUtil.showException(e);
            return null;
        }
    }

    // ------------------------------------------------------------------

    private Parent loadRoot(String fxmlPath) {
        try {
            return FXMLLoader.load(requireResource(fxmlPath));
        } catch (IOException | RuntimeException e) {
            AlertUtil.showException(e);
            return null;
        }
    }

    private void setScene(Parent root) {
        Scene scene = new Scene(root);
        applyCss(scene);
        stage.setScene(scene);
        stage.sizeToScene();
        stage.centerOnScreen();
    }

    private void applyCss(Scene scene) {
        URL css = getClass().getResource(CSS);
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }
    }

    private URL requireResource(String fxmlPath) {
        URL url = getClass().getResource(fxmlPath);
        if (url == null) {
            throw new IllegalStateException("Ekran dosyası bulunamadı: " + fxmlPath);
        }
        return url;
    }

    private VBox createPlaceholder(String fxmlPath) {
        Label title = new Label("Bu ekran henüz eklenmedi");
        title.getStyleClass().add("page-title");
        Label detail = new Label("Ekip arkadaşının modülü birleştirildiğinde burada görünecek.");
        detail.getStyleClass().add("muted");
        Label path = new Label(fxmlPath);
        path.getStyleClass().add("muted");
        VBox box = new VBox(8, title, detail, path);
        box.setAlignment(Pos.CENTER);
        return box;
    }
}
