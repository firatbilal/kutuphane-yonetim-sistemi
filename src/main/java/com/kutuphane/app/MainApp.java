package com.kutuphane.app;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * GEÇİCİ SÜRÜM (Adım 1): Yalnızca Java ve JavaFX'in çalıştığını görmek için.
 * 4. adımda bu dosya, giriş ekranını açan gerçek sürümüyle değiştirilecek.
 */
public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        Label title = new Label("Kurulum başarılı!");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
        Label info = new Label("Java " + System.getProperty("java.version")
                + " ve JavaFX " + System.getProperty("javafx.runtime.version") + " çalışıyor.");

        VBox root = new VBox(10, title, info);
        root.setAlignment(Pos.CENTER);

        stage.setTitle("Kütüphane Yönetim Sistemi");
        stage.setScene(new Scene(root, 440, 200));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
