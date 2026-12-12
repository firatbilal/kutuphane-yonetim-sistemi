package com.kutuphane.util;

import com.kutuphane.exception.BusinessException;
import com.kutuphane.exception.DataAccessException;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.Region;

import java.util.Optional;

/**
 * Kullanıcıya hata, bilgi ve onay pencereleri gösterir.
 *
 * Tüm ekranlar aynı görünümde ve Türkçe düğmelerle ("Tamam", "Evet", "Hayır")
 * mesaj göstersin diye bu yardımcı sınıf kullanılır.
 */
public final class AlertUtil {

    private static final ButtonType OK = new ButtonType("Tamam", ButtonBar.ButtonData.OK_DONE);
    private static final ButtonType YES = new ButtonType("Evet", ButtonBar.ButtonData.YES);
    private static final ButtonType NO = new ButtonType("Hayır", ButtonBar.ButtonData.NO);

    private AlertUtil() {
    }

    public static void error(String message) {
        show(Alert.AlertType.ERROR, "Hata", message);
    }

    public static void warning(String message) {
        show(Alert.AlertType.WARNING, "Uyarı", message);
    }

    public static void info(String message) {
        show(Alert.AlertType.INFORMATION, "Bilgi", message);
    }

    /** "Evet / Hayır" sorusu sorar. Kullanıcı "Evet" derse true döner. */
    public static boolean confirm(String message) {
        Alert alert = create(Alert.AlertType.CONFIRMATION, "Onay", message);
        alert.getButtonTypes().setAll(YES, NO);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == YES;
    }

    /** Beklenmeyen bir hatayı kullanıcının anlayacağı bir mesajla gösterir. */
    public static void showException(Throwable error) {
        error.printStackTrace(); // Ayrıntılar IntelliJ'in alttaki "Run" penceresinde görünür.
        error(friendlyMessage(error));
    }

    /**
     * Hatanın içindeki ilk anlamlı mesajı bulur.
     * JavaFX bazı hataları başka hataların içine sarar; bu metot zinciri baştan sona dolaşır.
     */
    public static String friendlyMessage(Throwable error) {
        Throwable current = error;
        Throwable root = error;
        while (current != null) {
            if (current instanceof BusinessException || current instanceof DataAccessException) {
                return current.getMessage();
            }
            root = current;
            current = current.getCause();
        }
        String detail = root.getMessage() == null ? "" : ": " + root.getMessage();
        return "Beklenmeyen bir hata oluştu (" + root.getClass().getSimpleName() + detail + ")";
    }

    private static void show(Alert.AlertType type, String title, String message) {
        Alert alert = create(type, title, message);
        alert.getButtonTypes().setAll(OK);
        alert.showAndWait();
    }

    private static Alert create(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        // Uzun mesajların "..." ile kesilmemesi için pencere yüksekliği içeriğe göre ayarlanır.
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        return alert;
    }
}
