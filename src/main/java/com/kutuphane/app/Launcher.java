package com.kutuphane.app;

/**
 * UYGULAMAYI BU DOSYADAN ÇALIŞTIRIN (IntelliJ'de main metodunun yanındaki yeşil üçgen).
 *
 * Neden ayrı bir sınıf? Modül (module-info.java) kullanmayan projelerde, Application'dan
 * türeyen sınıf doğrudan çalıştırılınca Java "JavaFX runtime components are missing"
 * hatası verir. Application'dan türemeyen bu küçük sınıf üzerinden başlatmak sorunu çözer.
 */
public class Launcher {

    public static void main(String[] args) {
        MainApp.main(args);
    }
}
