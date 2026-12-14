# Kütüphane Yönetim Sistemi | Tasarım desenleri

**Ders** Yazılım Mimarisi ve Tasarımı · **Proje** PRJ-1

## Akif’in sunum notları

### Observer

“Bir kitap iade edildiğinde birden fazla iş yapılması gerekiyor. İade işlemi, sıradaki üyeyi bulma, bildirim yazma ve günlük tutma ayrıntılarını bilirse her yeni ihtiyaçta iade kodu değişir. Bu yüzden ReturnOperation başarılı iadeden sonra BOOK_RETURNED olayını yayınlıyor. LibraryEventBus yalnızca bu olaya abone olan gözlemcilerin onEvent metodunu çağırıyor.”

- **Yayıncı ve abonelikler** — LibraryEventBus olay türüne göre abone kümeleri tutar. CirculationModule.registerObservers() açılışta çalışır. Aynı gözlemci nesnesi iki kez eklenmez.
- **Olay** — LibraryEvent, türü, üye, kitap ve kopya kimliklerini ve Türkçe mesajı taşır. LibraryEventType beş olay türünü tanımlar.
- **Kuyruk** — ReservationQueueObserver, ReservationService üzerinden uygun kopyayı en eski WAITING talebine ayırır. Aynı anda gelen taleplerde küçük id önce gelir. Hasarlı kopya atlanır.
- **İkinci olay** — READY ve ready_date kaydedildikten sonra RESERVATION_READY, sıradaki üyenin kimliğiyle yayınlanır. NotificationObserver bu üyeye bildirim yazar. ActivityLogObserver her olayı logs/activity.log dosyasına ekler.
- **Ödünleşim** — Olaylar eşzamanlı ve commit sonrasında yayınlanır. Bir abonenin hatası diğerlerini engellemez. Bildirim yazarken MySQL kilit hatası verirse kayıt bir kez daha denenir. Devam eden hatalar günlüğe yazılır ve kullanıcıya uyarı gösterilir. Kalıcı olay kuyruğu yoktur.

### Template Method

“Ödünç, iade ve rezervasyonda kurallar farklı olsa da transaction sırası aynı. CirculationOperation içindeki final execute metodu sırayı sabitliyor. Alt sınıflar validate, perform ve save adımlarını dolduruyor. Böylece bir işlemde rollback veya bağlantıyı eski durumuna getirme adımını unutma riskini azaltıyoruz.”

| Sınıf | validate | perform | save |
| --- | --- | --- | --- |
| LoanOperation | Yetki, üye, ceza, gecikme, limit ve kopya | Tarihleri belirle, kopyayı ödünç ver | Ödüncü yaz, varsa rezervasyonu tamamla |
| ReturnOperation | Aktif ödünç ve tarih | Gecikmeyi hesapla, kopya durumunu değiştir | İade ve cezayı kaydet |
| ReservationOperation | Üyelik, kitap, tekrar ve üyedeki kitap | Bekleyen talebi oluştur | Rezervasyonu ekle |
| CancelReservationOperation | Sahiplik veya personel yetkisi, durum | Ayrılan kopyayı serbest bırak | İptali kaydet; iptal edilen talep hazır (READY) ise — süre sonu, üye ya da personel iptali fark etmeksizin — kopyayı varsa sıradaki üyeye aynı işlemde ata |

**Hata örneği** — CopyService.lend başarılı olup LoanDao.insert başarısız olursa rollback kopyayı eski durumuna döndürür. BOOK_LENT yayınlanmaz. finally otomatik kaydı açar. Ortak Connection kapatılmaz.

**Sınır** — Kesinleşen bir iade, sonraki gözlemcinin hatasıyla geri alınamaz. Kopya ayırma ve READY güncellemesi ayrı bir transaction içinde birlikte yapılır. Bildirim yazılamazsa READY kaydı kalabilir.

## Altı desen için ortak rapor şablonu

Her desenin altına sorumlu ekip üyesi, ilgili sınıf diyagramı, bir ekran görüntüsü ve test sonucu eklenebilir.

| Desen | Sorumlu | Amaç ve sınıflar | Desen olmasaydı |
| --- | --- | --- | --- |
| Singleton | Doğaç | DatabaseConnection, SystemSettings ve SessionManager ortak bağlantı, ayar ve oturum sağlar. | Servisler farklı oturumlar veya bağlantılar kullanabilir, transaction bütünlüğü bozulabilir. |
| Factory | Doğaç | UserFactory.create rol bilgisine göre Member veya Staff oluşturur. | Rol seçen koşullar kullanıcı üreten her yerde tekrarlanır. |
| State | Fırat | BookCopy işlemi CopyState nesnesine devreder. AvailableState ve ReservedState ödünç verildiğinde OnLoanState döndürür. | Her işlemde tüm durumlar yeniden kontrol edilir ve geçersiz geçiş riski artar. |
| Strategy | Fırat | BookSearchContext ve SearchStrategy arama ölçütünü ayırır. TitleSearch ve IsbnSearch farklı eşleştirmeler uygular. | Her yeni arama ölçütü ana sorgu koduna yeni koşullar ekler. |
| Observer | Akif | LibraryEventBus, LibraryObserver abonelerini olay türüne göre çağırır. | İade kodu günlük, bildirim ve kuyruk sınıflarına doğrudan bağımlı olur. |
| Template Method | Akif | CirculationOperation.execute dört işlemde ortak transaction sırasını korur. | Her işlem bağlantıyı yönetme ve hata kurtarma kodunu tekrarlar. |

### Her desen için doldurulacak bölüm

1. **Problem** — Hangi gereksinim bu deseni gerekli kıldı?
2. **Roller** — Hangi sınıf hangi rolü üstlendi?
3. **Akış** — Örnek bir kullanıcı eyleminde hangi metotlar çağrıldı?
4. **Kanıt** — Kod yolu, diyagram ve test sonucu.
5. **Değerlendirme** — Desen olmadan hangi değişiklik zorlaşırdı? Desenin maliyeti nedir?

## Sınıfta gösterim

Yeni örnek veritabanında personel olarak FIRAT-9786052222222-01 barkodunu bugün iade alın. Mehmet'in üç günlük gecikmesi 5 TL günlük ücretle 15 TL tutar. Ayşe’nin WAITING talebi READY olur. Ayşe ile giriş yapıp bildirim ve rezervasyonu gösterin. Personel ekranında aynı kopyayı Ayşe’ye ödünç verin. Rezervasyon FULFILLED olur. Ardından FIRAT-9786055555555-02 barkodunu da Ayşe’ye verin. Mevcut ödüncüyle birlikte sayı üçe ulaşır. FIRAT-9786054444444-01 ile limit hatasını gösterin.

Diyagram dosyası `docs/diagrams/personel-odunc-verir.puml` içinde yer alır.
