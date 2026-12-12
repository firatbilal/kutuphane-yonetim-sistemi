# Singleton ve Factory Desenleri

Bu belge, kullanıcı modülünde (sorumlu: Doğaç) uygulanan iki zorunlu tasarım desenini anlatır. Her desen için amaç, ilgili sınıflar, sınıflar arası ilişki ve desen kullanılmasaydı ortaya çıkacak sorun yazılmıştır.

---

## 1. Singleton

**Amaç:** Bir sınıftan uygulama boyunca yalnızca bir nesne oluşturulmasını ve bu nesneye her yerden aynı yoldan (`getInstance()`) erişilmesini sağlamak.

### Uygulandığı sınıflar

| Sınıf | Paket | Tek nesne neyi temsil ediyor? | Yazım biçimi |
| --- | --- | --- | --- |
| `DatabaseConnection` | `config` | Uygulamanın MySQL bağlantısı | Tembel (lazy), çift kontrollü kilit |
| `SystemSettings` | `config` | Sistem ayarları (en fazla ödünç, süre, ceza, bekletme) | Tembel (lazy), çift kontrollü kilit |
| `SessionManager` | `config` | Giriş yapmış kullanıcı (oturum) | Erken (eager) |
| `SceneNavigator` | `app` | Ekranlar arası geçiş | Erken (eager) |

### Nasıl çalışıyor?

Her Singleton sınıfında üç parça vardır:

1. **private yapıcı:** `private DatabaseConnection()`. Dışarıdan `new DatabaseConnection()` yazılamaz; derleyici hata verir.
2. **static alan:** Tek nesne sınıfın içinde saklanır: `private static volatile DatabaseConnection instance;`
3. **getInstance():** Nesne yoksa bir kez oluşturur, varsa aynısını döndürür.

```java
public static DatabaseConnection getInstance() {
    if (instance == null) {                         // 1. kontrol (hızlı yol)
        synchronized (DatabaseConnection.class) {
            if (instance == null) {                 // 2. kontrol (kilidi bekleyen ikinci thread için)
                instance = new DatabaseConnection();
            }
        }
    }
    return instance;
}
```

`SessionManager` ise daha kısa olan erken yazımı kullanır: `private static final SessionManager INSTANCE = new SessionManager();`. Nesne sınıf yüklenirken oluşturulur; Java bunu thread-safe yapar. Veritabanına ihtiyacı olmadığı için erken oluşturulmasının bir sakıncası yoktur. `DatabaseConnection` ve `SystemSettings` ise veritabanına bağlandıkları için ancak ilk ihtiyaç duyulduğunda (tembel) oluşturulur.

### İlişkiler

- `SystemSettings`, ayarları `SettingsDao` ile okur. `SettingsDao` de `BaseDao` üzerinden `DatabaseConnection.getInstance()` bağlantısını kullanır.
- Tüm DAO sınıfları (Fırat'ın ve Akif'in DAO'ları dahil) aynı `DatabaseConnection` nesnesini kullanır.
- `SessionManager.getInstance().requireStaff()` her personel ekranının açılışında çağrılır (rol bazlı yetki).
- Akif'in ödünç ve ceza hesapları `SystemSettings.getInstance().getMaxLoans()`, `getLoanDays()`, `getDailyFine()` değerlerini kullanır.

### Desen kullanılmasaydı

- Her DAO kendi bağlantısını açar; aynı anda çok sayıda bağlantı oluşur, bağlantı ayarları (adres, kullanıcı, şifre) birçok yerde tekrar okunur.
- Bir ödünç işleminin parçaları (kopya durumu + ödünç kaydı) farklı bağlantılara dağılır; tek bir veritabanı işlemi (transaction) olarak yönetilemez.
- Ayarlar her ekranda ayrı okunur; personel ayarı değiştirdiğinde bazı ekranlar eski değeri kullanmaya devam edebilir.
- Giriş yapan kullanıcı her ekrana parametre olarak taşınmak zorunda kalır.

### Sunumda gösterilecekler

1. `DatabaseConnection` sınıfında `private` yapıcıyı gösterip başka bir sınıfta `new DatabaseConnection()` yazmayı deneyin: IntelliJ hata verir.
2. Sistem Ayarları ekranında en fazla ödünç sayısını değiştirin: `SettingsService` kaydettikten sonra `SystemSettings.getInstance().reload()` çağırır ve uygulamanın her yeri yeni değeri hemen kullanır.
3. Üye olarak giriş yapıp personel ekranı açılmaya çalışıldığında `SessionManager.requireStaff()` hata mesajı gösterir.

---

## 2. Factory

**Amaç:** Nesne oluşturma işini tek bir sınıfta toplamak ve elde yalnızca bir bilgi (rol) varken doğru türde nesnenin (Member ya da Staff) oluşturulmasını sağlamak.

### Uygulandığı sınıflar

| Sınıf | Görevi |
| --- | --- |
| `UserFactory` (`factory` paketi) | Rol bilgisine göre `Member` veya `Staff` nesnesi üretir; yeni kullanıcıya `U0001` / `P0001` biçiminde numara verir |
| `User` (abstract) | Üretilen nesnelerin ortak türü |
| `Member`, `Staff` | Üretilen somut sınıflar |
| `Role` (enum) | Hangi nesnenin üretileceğini belirleyen bilgi |

### Nasıl çalışıyor?

`if-else` veya `switch` kullanılmaz. Her rol, kendi nesnesini üreten bir fonksiyonla (`Supplier`) bir kayıt tablosuna eklenir:

```java
private static final Map<Role, Supplier<User>> CREATORS = new EnumMap<>(Role.class);

static {
    register(Role.MEMBER, Member::new, "U");
    register(Role.STAFF, Staff::new, "P");
}

public static User create(Role role) {
    return CREATORS.get(role).get();   // MEMBER -> new Member(), STAFF -> new Staff()
}
```

Yeni bir rol (örneğin Yönetici) eklemek için yalnızca `register(Role.ADMIN, Admin::new, "Y");` satırını eklemek yeterlidir. Fabrikayı kullanan kodların hiçbiri değişmez.

### Kullanıldığı yerler

| Yer | Ne için? |
| --- | --- |
| `UserDao.mapRow()` | Veritabanından okunan satırdaki `role` yazısına göre doğru nesneyi üretmek |
| `MemberService.createMember()` | Yeni üye nesnesi ve sıradaki üye numarası (ör. `U0004`) |
| `AuthService.login()` | (UserDao üzerinden) giriş yapan kişinin doğru türde nesne olarak gelmesi |

### Factory ve polimorfizm birlikte

Fabrika doğru türde nesne ürettiği için, kodun geri kalanı nesnenin türünü sormak zorunda kalmaz. Örneğin ana ekrandaki rol bazlı menü yalnızca şunu yapar:

```java
for (MenuItemDef item : user.getMenuItems()) { ... }
```

`user` bir `Member` ise üye menüsü, `Staff` ise personel menüsü gelir; kodda `if (rol == STAFF)` yoktur.

### Desen kullanılmasaydı

- `new Member()` / `new Staff()` ve "hangi rol?" kontrolü giriş, listeleme ve kayıt gibi birçok yere dağılırdı.
- Yeni bir rol eklemek bu yerlerin hepsini bulup değiştirmeyi gerektirirdi; birinin unutulması hataya yol açardı.
- Kullanıcı numarası verme kuralı (U/P ön eki, 4 hane) birden fazla yerde tekrar yazılırdı.

### Sunumda gösterilecekler

1. `UserFactory` sınıfındaki kayıt tablosunu (`register(...)` satırları) gösterin.
2. `UserDao.mapRow()` içinde `UserFactory.create(rs.getString("role"))` satırını gösterin.
3. Personel olarak yeni üye ekleyin: üye numarası otomatik olarak verilir (ör. `U0004`).
4. `admin` ve `ayse` ile ayrı ayrı giriş yapıp menülerin farklı olduğunu gösterin.

---

## Sık sorulabilecek sorular

**Singleton'ın dezavantajı nedir?** Uygulama genelinde paylaşılan bir durum oluşturur; birim testlerde yerine sahte nesne koymak zorlaşır. Bu projede bağlantı, ayarlar ve oturum gerçekten tek olması gereken şeyler olduğu için uygun bir seçimdir.

**`volatile` neden var?** Bir thread'in oluşturduğu nesnenin diğer thread'ler tarafından yarım oluşturulmuş hâlde görülmesini engeller; çift kontrollü kilit yazımının doğru çalışması için gereklidir.

**Factory ile Abstract Factory farkı nedir?** Factory tek bir ürün ailesinden (kullanıcılar) doğru türü üretir. Abstract Factory ise birbiriyle uyumlu birden fazla ürünü (ör. bir temanın hem düğmesini hem penceresini) birlikte üreten fabrikaların arayüzüdür. Bu projede tek bir ürün ailesi olduğu için Factory yeterlidir.

**Abstract class neden kullanıldı, interface değil?** `User` ortak alanlar (ad, e-posta, şifre özeti...) ve ortak bir metot (`getFullName()`) içerir. Interface alan tutamaz; ortak durum ve davranışı paylaşmak için abstract class uygundur. Aynı şekilde `BaseDao<T>` ortak JDBC kodunu bir kez yazar, alt sınıflar yalnızca `getTableName()` ve `mapRow()` metotlarını doldurur.
