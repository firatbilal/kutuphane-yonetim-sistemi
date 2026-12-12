package com.kutuphane.app;

import com.kutuphane.config.DatabaseConnection;
import com.kutuphane.service.circulation.CirculationModule;
import com.kutuphane.util.AlertUtil;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * JavaFX uygulamasının ana sınıfı. start() metodu, pencere açılırken bir kez çalışır.
 * IntelliJ'de çalıştırmak için bu dosyayı değil, Launcher.java'yı çalıştırın.
 */
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Ekranlardaki beklenmeyen hatalar uygulamayı sessizce bozmasın; kullanıcıya mesaj olarak gösterilsin.
        Thread.currentThread().setUncaughtExceptionHandler((thread, error) -> AlertUtil.showException(error));

        // Akif'in Observer gözlemcileri uygulama açılırken bir kez abone edilir.
        CirculationModule.registerObservers();

        primaryStage.setTitle("Kütüphane Yönetim Sistemi");
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(420);

        SceneNavigator navigator = SceneNavigator.getInstance();
        navigator.init(primaryStage);
        navigator.showLogin();
        primaryStage.show();
    }

    /** Pencere kapanırken çalışır: veritabanı bağlantısını kapatır. */
    @Override
    public void stop() {
        DatabaseConnection.shutdown();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
