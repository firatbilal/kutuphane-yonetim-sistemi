# State ve Strategy Desenleri

Bu belge katalog modülündeki State ve Strategy desenlerinin amacını ve çalışma akışını açıklar.

## State: fiziksel kopyanın durumu

Bir fiziksel kopyanın yapılabilecek işlemleri mevcut durumuna bağlıdır. State deseni bu kuralları ilgili durum sınıfında toplar. Desteklenmeyen işlemler `CopyState` içindeki varsayılan metotlar tarafından `IllegalStateTransitionException` ile reddedilir.

Durum hiyerarşisi `CopyState` soyut sınıfı ile `AvailableState`, `OnLoanState`, `ReservedState`, `LostState` ve `DamagedState` sınıflarından oluşur. `CopyStatus`, veritabanındaki `AVAILABLE`, `ON_LOAN`, `RESERVED`, `LOST` ve `DAMAGED` değerlerini uygun State nesnesine dönüştürür. `BookCopy` geçerli State nesnesini saklar ve `lend`, `giveBack`, `reserve`, `releaseReservation`, `markLost`, `markDamaged` ve `restore` işlemlerini ona yönlendirir. `CopyService` kopyayı yükler, State geçişini uygular ve yeni durumu DAO aracılığıyla kaydeder.

Mevcut geçiş akışı:

- `AvailableState`: `lend` ile ödünçte, `reserve` ile rezerve; ayrıca `markLost` ve `markDamaged` ile ilgili durumlara geçer.
- `OnLoanState`: `giveBack` ile uygun duruma, `markLost` ile kayıp, `markDamaged` ile hasarlı duruma geçer.
- `ReservedState`: `lend` ile ödünçte, `releaseReservation` ile uygun duruma; ayrıca kayıp veya hasarlı duruma geçer.
- `LostState` ve `DamagedState`: `restore` ile uygun duruma geçer.

Envanter ekranı yalnızca raftaki (`AVAILABLE`) kopyayı hasarlı/kayıp işaretleyebilir (`markDamagedOnShelf`, `markLostOnShelf`) ve hasarlı/kayıp kopyayı rafa döndürebilir (`restoreToShelf`). Ödünç, iade ve rezervasyon geçişleri yalnızca dolaşım işlemleri (`LoanOperation`, `ReturnOperation`, rezervasyon işlemleri) üzerinden yapılır; böylece kopya durumu ile ödünç/rezervasyon kayıtları her zaman tutarlı kalır. Geçersiz bir geçişte kullanıcıya Türkçe mesaj gösterilir (ör. "Durumu 'Hasarlı' olan kopya hasarlı işaretlenemez.").

State kullanılmasaydı geçiş koşulları servis ve arayüz kodlarında dallanmalara dağılır, her yeni durum veya işlem bu dalların birlikte güncellenmesini gerektirirdi. Bu durum geçersiz işlemlerin bir akışta gözden kaçması ve durum kurallarının tutarsızlaşması riskini artırırdı.

## Strategy: kitap arama ölçütü

Arama alanı değiştiğinde kullanılacak WHERE koşulu ve parametre hazırlama biçimi değişir. Strategy deseni bu davranışları ayrı sınıflara ayırır. `SearchStrategy` arayüzünü `TitleSearch`, `AuthorSearch`, `IsbnSearch` ve `CategorySearch` uygular. `BookSearchContext` seçili Strategy nesnesini tutar ve parametre hazırlama çağrısını ona yönlendirir. `BookService.search` arama ölçütünü Strategy’ye çevirir; `BookDao` Strategy’nin WHERE koşulunu ve hazırlanmış parametreyi PreparedStatement ile sorguya verir.

`TitleSearch` ve `AuthorSearch` `LIKE` ile `%metin%` parametresi kullanır. `IsbnSearch` tam eşleşme, `CategorySearch` kategori eşitliği uygular. Kullanıcı metni SQL’e eklenmez; `?` parametresine bağlanır.

Strategy kullanılmasaydı bütün arama türleri tek metotta koşullu dallara dönüşür, yeni bir arama alanı o metotta değişiklik gerektirirdi. Ayrı Strategy sınıfları her arama kuralını kendi içinde tutar ve seçilen davranışın Context üzerinden değiştirilebilmesini sağlar.
