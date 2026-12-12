# Kütüphane Yönetim Sistemi

Kırklareli Üniversitesi, Yazılım Mühendisliği Bölümü, **Yazılım Mimarisi ve Tasarımı** dersi dönem projesi (PRJ-1).

Kütüphane üyelerinin kitap arama, ödünç alma, iade ve rezervasyon işlemlerini; kütüphane personelinin ise kitap, kopya, üye ve ödünç işlemlerini yönetebildiği Java masaüstü uygulaması.

## Ekip

| Üye | GitHub | Sorumluluk alanı | Tasarım desenleri |
| --- | --- | --- | --- |
| Doğaç | [github.com/dogac-software](https://github.com/dogac-software) | Kullanıcılar, giriş, rol bazlı yetki, üye yönetimi, sistem ayarları, altyapı | Singleton, Factory |
| Fırat | [github.com/firatbilal](https://github.com/firatbilal) | Kitap kataloğu, fiziksel kopyalar, envanter, kitap arama | State, Strategy |
| Akif | [github.com/AKIF_KULLANICI_ADI](https://github.com/AKIF_KULLANICI_ADI) | Ödünç verme, iade, gecikme cezası, rezervasyon, bildirimler | Observer, Template Method |

## Özellikler

### Üye
- Kullanıcı adı, e-posta veya üye numarası ve şifre ile giriş
- Kendi profilini görüntüleme; e-posta, telefon ve şifre güncelleme
- Kitap adı, yazar, ISBN veya kategoriye göre arama; toplam, ödünçteki ve uygun kopya sayısı ile raf bilgisi
- Kendi ödünçlerini, son iade tarihlerini, gecikmelerini ve cezalarını görüntüleme
- Rezervasyon oluşturma ve iptal etme, bildirimleri görüntüleme

### Personel
- Üye kaydı oluşturma, listeleme, arama, güncelleme, pasifleştirme ve silme
- Kitap ve kopya kayıtlarını yönetme, kopya durumlarını (Rafta, Ödünçte, Rezerve, Kayıp, Hasarlı) güncelleme
- Ödünç verme (üye uygunluğu, en fazla kitap sayısı ve kopya müsaitliği kontrolüyle) ve iade alma (gecikme günü ve ceza hesabıyla)
- Rezervasyonları yönetme, uygun kopyayla ilişkilendirme
- Sistem ayarları: en fazla ödünç kitap sayısı, ödünç süresi, günlük gecikme cezası, rezervasyon bekletme süresi

## Kullanıcı rolleri ve yetkiler

| İşlem | Üye | Personel |
| --- | --- | --- |
| Giriş / çıkış, kitap arama | ✓ | ✓ |
| Kendi profilini ve iletişim bilgilerini güncelleme | ✓ | |
| Kendi ödünç, rezervasyon ve bildirimlerini görme | ✓ | |
| Üye yönetimi (ekle, listele, güncelle, pasifleştir, sil) | | ✓ |
| Kitap ve kopya yönetimi, envanter | | ✓ |
| Ödünç verme, iade alma, rezervasyon yönetimi | | ✓ |
| Sistem ayarları | | ✓ |

Menü, giriş yapan kullanıcının rolüne göre oluşturulur. Ayrıca her personel ekranı açılırken `SessionManager.requireStaff()` ile yetki kontrolü yapılır; üyeler yalnızca kendi kayıtlarına erişebilir.

## Kullanılan teknolojiler

| Konu | Teknoloji |
| --- | --- |
| Dil | Java 17 |
| Arayüz | JavaFX 21 + FXML |
| Veritabanı | MySQL 8 (ilişkisel), JDBC (`PreparedStatement`) |
| Derleme | Maven |
| Şifre saklama | SHA-256 özeti |

## Uygulama mimarisi

Katmanlı mimari kullanılır. Her katman yalnızca bir altındaki katmanı çağırır:

```
Ekran (FXML + Controller)  ->  Servis (iş kuralları)  ->  DAO (SQL)  ->  MySQL
```

| Paket | İçerik |
| --- | --- |
| `app` | Başlangıç (`Launcher`, `MainApp`), ekran geçişleri (`SceneNavigator`), ekran yolları (`ViewPaths`) |
| `config` | Singleton sınıfları: `DatabaseConnection`, `SystemSettings`, `SessionManager` |
| `model` | Veri sınıfları (`User`, `Member`, `Staff`, ...) |
| `dao` | Veritabanı erişimi; tüm DAO'lar abstract `BaseDao<T>` sınıfından türer |
| `service` | İş kuralları ve doğrulamalar |
| `factory` | `UserFactory` |
| `ui` | Ekran controller'ları |
| `exception`, `util` | Hata sınıfları ve yardımcılar |
| `src/main/resources/fxml` | Ekran tasarımları |
| `src/main/resources/db` | `schema.sql` (tablolar) ve `seed.sql` (örnek veriler) |

## Tasarım desenleri

| Desen | Uygulandığı sınıflar | Amacı |
| --- | --- | --- |
| Singleton | `DatabaseConnection`, `SystemSettings`, `SessionManager` | Bağlantı, ayarlar ve oturumun uygulamada tek nesne olması |
| Factory | `UserFactory` | Rol bilgisine göre doğru kullanıcı nesnesini (`Member` / `Staff`) üretmek |
| State | `CopyState` ve kopya durum sınıfları | Kopyanın durumuna göre izin verilen işlemleri yönetmek |
| Observer | `LibraryEventBus`, gözlemci sınıfları | İade gibi olaylarda rezervasyon kuyruğunu ve bildirimleri haberdar etmek |
| Strategy (ek) | `SearchStrategy` ve arama sınıfları | Kitap arama ölçütünü çalışma anında seçmek |
| Template Method (ek) | `CirculationOperation` ve işlem sınıfları | Ödünç, iade ve rezervasyon işlemlerinin ortak iskeleti |

Ayrıntılı açıklamalar: [`docs/desenler`](docs/desenler)

Abstract class'lar: `User`, `BaseDao<T>`, `CopyState`, `CirculationOperation`.

## Kurulum ve çalıştırma

### Gerekenler
- JDK 17 (IntelliJ IDEA içinden indirilebilir)
- MySQL Server 8.x ve MySQL Workbench
- IntelliJ IDEA (veya Maven)

### 1. Veritabanını oluşturun
MySQL Workbench'te **File > Open SQL Script** ile sırayla açıp şimşek simgesiyle çalıştırın:
1. `src/main/resources/db/schema.sql` (veritabanını ve tabloları oluşturur)
2. `src/main/resources/db/seed.sql` (örnek kullanıcıları ve ayarları ekler)

### 2. Bağlantı ayarını yapın
Proje kök klasöründeki `db.properties.example` dosyasını kopyalayın, kopyanın adını `db.properties` yapın ve `db.password` satırına kendi MySQL şifrenizi yazın. Bu dosya `.gitignore`'da olduğu için GitHub'a yüklenmez.

### 3. Uygulamayı çalıştırın
- **IntelliJ:** Projeyi açın, Maven bağımlılıklarının inmesini bekleyin, `src/main/java/com/kutuphane/app/Launcher.java` dosyasını açıp yeşil üçgenle çalıştırın.
- **Komut satırı:** Proje klasöründe `mvn javafx:run`

### Hazır giriş bilgileri

| Rol | Kullanıcı adı | Şifre |
| --- | --- | --- |
| Personel | `admin` | `admin123` |
| Üye | `ayse`, `mehmet`, `zeynep` | `uye123` |

## Dokümantasyon

| Belge | Yer |
| --- | --- |
| Use-Case diyagramı | [`docs/diagrams/use-case.png`](docs/diagrams/use-case.png) |
| ER diyagramı | `docs/diagrams/` |
| Class diyagramı | `docs/diagrams/` |
| Sequence diyagramı | `docs/diagrams/` |
| Tasarım desenleri açıklaması | [`docs/desenler`](docs/desenler) |
