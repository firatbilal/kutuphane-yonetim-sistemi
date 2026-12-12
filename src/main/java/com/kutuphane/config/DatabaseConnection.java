package com.kutuphane.config;

import com.kutuphane.exception.DataAccessException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * ===================== SINGLETON DESENİ (1/3) =====================
 *
 * Uygulamanın veritabanı bağlantısını yöneten TEK nesne.
 *
 * Problem: Her DAO sınıfı kendi bağlantısını açsaydı, aynı anda çok sayıda bağlantı
 * açılır, ayarlar (adres, kullanıcı, şifre) her yerde tekrar okunur ve bir işlemin
 * parçaları farklı bağlantılara dağılırdı.
 *
 * Çözüm (Singleton):
 *   1) Yapıcı metot (constructor) private'tır  -> dışarıdan "new DatabaseConnection()" yazılamaz.
 *   2) Tek nesne, sınıfın içindeki static "instance" alanında saklanır.
 *   3) Herkes nesneye DatabaseConnection.getInstance() ile ulaşır; hep aynı nesneyi alır.
 *
 * Buradaki yazım "tembel (lazy) + çift kontrollü kilit (double-checked locking)":
 * nesne ilk ihtiyaç duyulduğunda oluşturulur ve aynı anda iki iş parçacığı (thread)
 * gelse bile yalnızca bir kez oluşturulur.
 * ===================================================================
 */
public final class DatabaseConnection {

    private static final String CONFIG_FILE = "db.properties";

    /** volatile: tüm iş parçacıkları bu alanın en güncel değerini görür. */
    private static volatile DatabaseConnection instance;

    private final String url;
    private final String user;
    private final String password;
    private Connection connection;

    /** private: bu sınıfın dışından nesne oluşturulamaz. */
    private DatabaseConnection() {
        Properties properties = loadProperties();
        this.url = requireProperty(properties, "db.url");
        this.user = requireProperty(properties, "db.user");
        this.password = properties.getProperty("db.password", "");
    }

    /** Tek nesneye erişmenin tek yolu. */
    public static DatabaseConnection getInstance() {
        if (instance == null) {                          // 1. kontrol: nesne varsa kilide hiç girme (hızlı)
            synchronized (DatabaseConnection.class) {
                if (instance == null) {                  // 2. kontrol: kilidi bekleyen ikinci thread tekrar oluşturmasın
                    instance = new DatabaseConnection();
                }
            }
        }
        return instance;
    }

    /**
     * Açık bir bağlantı döndürür. Bağlantı hiç açılmamışsa veya kopmuşsa yenisini açar.
     * Not: Bu bağlantıyı KAPATMAYIN (try-with-resources içine koymayın);
     * uygulama boyunca ortak kullanılır ve uygulama kapanırken close() ile kapatılır.
     */
    public synchronized Connection getConnection() {
        try {
            if (connection == null || connection.isClosed() || !connection.isValid(2)) {
                connection = DriverManager.getConnection(url, user, password);
            }
            return connection;
        } catch (SQLException e) {
            throw new DataAccessException(
                    "Veritabanına bağlanılamadı. MySQL çalışıyor mu ve db.properties dosyasındaki "
                            + "şifre doğru mu? (Ayrıntı: " + e.getMessage() + ")", e);
        }
    }

    /**
     * Uygulama kapanırken MainApp çağırır. Nesne hiç oluşturulmamışsa (ör. giriş yapılmadan
     * kapatıldıysa) yeni nesne oluşturmaz, hiçbir şey yapmaz.
     */
    public static void shutdown() {
        if (instance != null) {
            instance.close();
        }
    }

    /** Bağlantıyı kapatır. */
    public synchronized void close() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException ignored) {
                // Kapanırken oluşan hata önemsizdir.
            }
            connection = null;
        }
    }

    /** db.properties dosyasını önce proje klasöründe, sonra resources içinde arar. */
    private static Properties loadProperties() {
        Properties properties = new Properties();
        Path file = Path.of(CONFIG_FILE);
        try {
            if (Files.exists(file)) {
                try (InputStream in = Files.newInputStream(file)) {
                    properties.load(in);
                }
                return properties;
            }
            try (InputStream in = DatabaseConnection.class.getResourceAsStream("/" + CONFIG_FILE)) {
                if (in != null) {
                    properties.load(in);
                    return properties;
                }
            }
        } catch (IOException e) {
            throw new DataAccessException("db.properties dosyası okunamadı: " + e.getMessage(), e);
        }
        throw new DataAccessException(
                "db.properties dosyası bulunamadı. Aranan yer: " + file.toAbsolutePath()
                        + "\nProje klasöründeki db.properties.example dosyasını kopyalayıp adını "
                        + "db.properties yapın ve MySQL şifrenizi yazın.", null);
    }

    private static String requireProperty(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new DataAccessException("db.properties dosyasında '" + key + "' satırı eksik.", null);
        }
        return value.trim();
    }
}
