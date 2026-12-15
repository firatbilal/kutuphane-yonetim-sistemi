-- =====================================================================
-- TEST SENARYOLARI (isteğe bağlı ek veri)
-- Uygulamanın tüm kurallarını elle deneyebilmek için hazırlanmış örnekler.
--
-- ÇALIŞTIRMA SIRASI (MySQL Command Line Client):
--   source .../src/main/resources/db/schema.sql
--   source .../src/main/resources/db/seed.sql
--   source .../src/main/resources/db/test-senaryolari.sql
--
-- * seed.sql'deki kayıtlara (admin, ayse, mehmet, zeynep ve FIRAT-... kopyaları)
--   dokunulmaz; sunum senaryosu aynen çalışır.
-- * Tarihler bugüne göre hesaplanır; dosyayı denemeyi yapacağınız gün yükleyin.
-- * İki kez çalıştırılamaz (aynı kullanıcı/barkod). Baştan başlamak için üç
--   dosyayı sırayla yeniden çalıştırın.
-- * Kitaplar ve ISBN'ler deneme amaçlı, uydurmadır.
-- * Tüm yeni üyelerin şifresi: uye123   (personel: admin / admin123)
--
-- NE DENENEBİLİR? (ayarlar varsayılan: limit 3, 14 gün, 5 TL/gün, bekletme 3 gün)
-- ---------------------------------------------------------------------
--  Üye (kullanıcı adı)   Durumu                         Denenecek kural
--  ali   (U0004)  Hiç kaydı yok                  Ödünç alabilir; SİLİNEBİLİR.
--  elif  (U0005)  3 aktif ödünç (limit dolu)     4. ödünç → "Ödünç limiti dolu."
--                 - TEST-9786061000001-01 bugün teslim → iade: 0 gün, 0 TL
--                 - TEST-9786061000002-01 yarın teslim (sırada 3 kişi bekliyor)
--                 - TEST-9786061000004-01 7 gün sonra teslim
--                 Pasifleştir → "iade etmediği kitap" uyarısı.
--  burak (U0006)  10 gün gecikmiş kitap          Ödünç → "Gecikmiş kitap var."
--                 TEST-9786061000001-02 iade → 10 gün, 50 TL ceza.
--  selin (U0007)  25 TL ödenmemiş eski ceza      Ödünç → "Ödenmemiş ceza var."
--                 Üye detayı > Geçmiş > Ceza Ödendi → sonra ödünç alabilir.
--  can   (U0008)  PASİF üye                      Giriş → "Hesabınız pasif"; ödünç → "Üyelik pasif."
--                 Üyeler ekranında Aktifleştir → giriş yapabilir.
--  deniz (U0009)  Sadece geçmiş (zamanında iade) Sil → engellenir; Pasifleştir → olur.
--  ece   (U0010)  Bekleyen rezervasyon (sıra 1)  Pasifleştir → "aktif rezervasyonu var".
--  oya   (U0011)  Sıra 2 + kopyası olmayan kitaba rezervasyon
--  emre  (U0012)  Sıra 3
--  kaan  (U0013)  SÜRESİ DOLMUŞ hazır rezervasyon (4 gün önce hazırlandı)
--  nil   (U0014)  kaan'ın arkasında bekliyor
--
--  KUYRUK (Observer): elif'in TEST-9786061000002-01 kopyasını İade Al
--     → kopya otomatik ece'ye ayrılır (Hazır) + ece'ye bildirim.
--     ece rezervasyonunu iptal ederse → kopya oya'ya geçer, sonra emre'ye.
--     Kopya ece'ye ayrılmışken ali'ye vermeye çalış → "Kopya bu üyeye ayrılmamış."
--  SÜRE SONU: Rezervasyonlar > "Süresi Dolanları İptal Et"
--     → kaan iptal, TEST-9786061000003-01 kopyası nil'e ayrılır (Hazır).
--
--  KİTAP / KOPYA (State, silme kuralları)
--  "Yıldız Atlası"      4 kopya: Ödünçte, Kayıp, Hasarlı, Rafta → Envanter'de durumlar;
--                       Hasarlı/Kayıp kopyayı "Kullanıma döndür"; raftakini hasarlı işaretle.
--  "Kayıp Şehir"        Kopyası yok ama rezervasyonu var → Sil → "rezervasyon kayıtları" uyarısı.
--  "Deneme Baskısı"     Kopyası ve kaydı yok → SİLİNEBİLİR.
--  "Sabah Treni"        Kopyası var → Sil → "Kopyaları bulunan kitap silinemez."
--  Arama: Kategori "Roman", Yazar "Ada", ISBN "978-606-100-0004" (tireli) dene.
-- =====================================================================

SET NAMES utf8mb4;
USE kutuphane;

START TRANSACTION;

-- ---------------------------------------------------------------------
-- Üyeler (şifre: uye123)
-- ---------------------------------------------------------------------
INSERT INTO users (user_no, username, email, password_hash, first_name, last_name, phone, role, active) VALUES
    ('U0004', 'ali',   'ali.can@ornek.com',     '909432891ecf4613f9f114aa14fe04e5df547a8f0acadcc51fcd8fb52509f071', 'Ali',   'Can',   '05351110001', 'MEMBER', TRUE),
    ('U0005', 'elif',  'elif.sahin@ornek.com',  '909432891ecf4613f9f114aa14fe04e5df547a8f0acadcc51fcd8fb52509f071', 'Elif',  'Şahin', '05351110002', 'MEMBER', TRUE),
    ('U0006', 'burak', 'burak.oz@ornek.com',    '909432891ecf4613f9f114aa14fe04e5df547a8f0acadcc51fcd8fb52509f071', 'Burak', 'Öz',    '05351110003', 'MEMBER', TRUE),
    ('U0007', 'selin', 'selin.ak@ornek.com',    '909432891ecf4613f9f114aa14fe04e5df547a8f0acadcc51fcd8fb52509f071', 'Selin', 'Ak',    '05351110004', 'MEMBER', TRUE),
    ('U0008', 'can',   'can.yurt@ornek.com',    '909432891ecf4613f9f114aa14fe04e5df547a8f0acadcc51fcd8fb52509f071', 'Can',   'Yurt',  '05351110005', 'MEMBER', FALSE),
    ('U0009', 'deniz', 'deniz.ay@ornek.com',    '909432891ecf4613f9f114aa14fe04e5df547a8f0acadcc51fcd8fb52509f071', 'Deniz', 'Ay',    '05351110006', 'MEMBER', TRUE),
    ('U0010', 'ece',   'ece.su@ornek.com',      '909432891ecf4613f9f114aa14fe04e5df547a8f0acadcc51fcd8fb52509f071', 'Ece',   'Su',    '05351110007', 'MEMBER', TRUE),
    ('U0011', 'oya',   'oya.gul@ornek.com',     '909432891ecf4613f9f114aa14fe04e5df547a8f0acadcc51fcd8fb52509f071', 'Oya',   'Gül',   '05351110008', 'MEMBER', TRUE),
    ('U0012', 'emre',  'emre.tas@ornek.com',    '909432891ecf4613f9f114aa14fe04e5df547a8f0acadcc51fcd8fb52509f071', 'Emre',  'Taş',   '05351110009', 'MEMBER', TRUE),
    ('U0013', 'kaan',  'kaan.er@ornek.com',     '909432891ecf4613f9f114aa14fe04e5df547a8f0acadcc51fcd8fb52509f071', 'Kaan',  'Er',    '05351110010', 'MEMBER', TRUE),
    ('U0014', 'nil',   'nil.ece@ornek.com',     '909432891ecf4613f9f114aa14fe04e5df547a8f0acadcc51fcd8fb52509f071', 'Nil',   'Ece',   '05351110011', 'MEMBER', TRUE);

-- ---------------------------------------------------------------------
-- Kitaplar (deneme amaçlı, uydurma)
-- ---------------------------------------------------------------------
INSERT INTO books (isbn, title, author, publisher, publish_year, category, description) VALUES
    ('9786061000001', 'Sabah Treni',        'Ada Yıldırım', 'Deneme Yayın', 2019, 'Roman',  'Ödünç/iade ve gecikme cezası denemeleri için.'),
    ('9786061000002', 'Kuyruktaki Kitap',   'Ada Yıldırım', 'Deneme Yayın', 2021, 'Roman',  'Tek kopyası ödünçte, üç kişilik rezervasyon sırası var.'),
    ('9786061000003', 'Mavi Defter',        'Kerem Ilgaz',  'Deneme Yayın', 2020, 'Deneme', 'Süresi dolmuş hazır rezervasyon denemesi için.'),
    ('9786061000004', 'Yıldız Atlası',      'Tuna Bulut',   'Deneme Yayın', 2022, 'Bilim',  'Her durumda bir kopyası var: ödünçte, kayıp, hasarlı, rafta.'),
    ('9786061000005', 'Kayıp Şehir',        'Lale Erdem',   'Deneme Yayın', 2018, 'Tarih',  'Kopyası yok ama rezervasyonu var: silinemez.'),
    ('9786061000006', 'Deneme Baskısı',     'Umut Kara',    'Deneme Yayın', 2024, 'Deneme', 'Hiç kaydı yok: silinebilir.'),
    ('9786061000007', 'Eski Defterler',     'Lale Erdem',   'Deneme Yayın', 2015, 'Tarih',  'Geçmiş (iade edilmiş) ödünç kayıtları için.');

INSERT INTO book_copies (book_id, barcode, shelf_location, status)
SELECT books.id, t.barcode, t.shelf, t.status
FROM (
    SELECT '9786061000001' AS isbn, 'TEST-9786061000001-01' AS barcode, 'T-1 / Roman' AS shelf, 'ON_LOAN' AS status
    UNION ALL SELECT '9786061000001', 'TEST-9786061000001-02', 'T-1 / Roman',  'ON_LOAN'
    UNION ALL SELECT '9786061000001', 'TEST-9786061000001-03', 'T-1 / Roman',  'AVAILABLE'
    UNION ALL SELECT '9786061000002', 'TEST-9786061000002-01', 'T-1 / Roman',  'ON_LOAN'
    UNION ALL SELECT '9786061000003', 'TEST-9786061000003-01', 'T-2 / Deneme', 'RESERVED'
    UNION ALL SELECT '9786061000004', 'TEST-9786061000004-01', 'T-3 / Bilim',  'ON_LOAN'
    UNION ALL SELECT '9786061000004', 'TEST-9786061000004-02', 'T-3 / Bilim',  'LOST'
    UNION ALL SELECT '9786061000004', 'TEST-9786061000004-03', 'T-3 / Bilim',  'DAMAGED'
    UNION ALL SELECT '9786061000004', 'TEST-9786061000004-04', 'T-3 / Bilim',  'AVAILABLE'
    UNION ALL SELECT '9786061000007', 'TEST-9786061000007-01', 'T-4 / Tarih',  'AVAILABLE'
    UNION ALL SELECT '9786061000007', 'TEST-9786061000007-02', 'T-4 / Tarih',  'AVAILABLE'
) AS t
JOIN books ON books.isbn = t.isbn;

-- ---------------------------------------------------------------------
-- Kimlikleri değişkenlere al (otomatik artan değerler değişse de doğru kayıt seçilir)
-- ---------------------------------------------------------------------
SET @staff = (SELECT id FROM users WHERE username='admin');
SET @elif  = (SELECT id FROM users WHERE username='elif');
SET @burak = (SELECT id FROM users WHERE username='burak');
SET @selin = (SELECT id FROM users WHERE username='selin');
SET @deniz = (SELECT id FROM users WHERE username='deniz');
SET @ece   = (SELECT id FROM users WHERE username='ece');
SET @oya   = (SELECT id FROM users WHERE username='oya');
SET @emre  = (SELECT id FROM users WHERE username='emre');
SET @kaan  = (SELECT id FROM users WHERE username='kaan');
SET @nil   = (SELECT id FROM users WHERE username='nil');

SET @b_kuyruk = (SELECT id FROM books WHERE isbn='9786061000002');
SET @b_mavi   = (SELECT id FROM books WHERE isbn='9786061000003');
SET @b_kayip  = (SELECT id FROM books WHERE isbn='9786061000005');

SET @sabah1 = (SELECT id FROM book_copies WHERE barcode='TEST-9786061000001-01');
SET @sabah2 = (SELECT id FROM book_copies WHERE barcode='TEST-9786061000001-02');
SET @kuyruk = (SELECT id FROM book_copies WHERE barcode='TEST-9786061000002-01');
SET @mavi   = (SELECT id FROM book_copies WHERE barcode='TEST-9786061000003-01');
SET @atlas1 = (SELECT id FROM book_copies WHERE barcode='TEST-9786061000004-01');
SET @eski1  = (SELECT id FROM book_copies WHERE barcode='TEST-9786061000007-01');
SET @eski2  = (SELECT id FROM book_copies WHERE barcode='TEST-9786061000007-02');

-- ---------------------------------------------------------------------
-- Ödünçler
-- ---------------------------------------------------------------------
INSERT INTO loans (copy_id, member_id, staff_id, loan_date, due_date, return_date, overdue_days, fine_amount, fine_paid) VALUES
    -- elif: 3 aktif ödünç (limit dolu)
    (@sabah1, @elif,  @staff, CURDATE() - INTERVAL 14 DAY, CURDATE(),                  NULL, 0, 0, FALSE),
    (@kuyruk, @elif,  @staff, CURDATE() - INTERVAL 13 DAY, CURDATE() + INTERVAL 1 DAY, NULL, 0, 0, FALSE),
    (@atlas1, @elif,  @staff, CURDATE() - INTERVAL 7 DAY,  CURDATE() + INTERVAL 7 DAY, NULL, 0, 0, FALSE),
    -- burak: 10 gün gecikmiş, hâlâ üyede
    (@sabah2, @burak, @staff, CURDATE() - INTERVAL 24 DAY, CURDATE() - INTERVAL 10 DAY, NULL, 0, 0, FALSE),
    -- selin: geç iade, 5 gün x 5 TL = 25 TL ÖDENMEMİŞ
    (@eski1,  @selin, @staff, CURDATE() - INTERVAL 40 DAY, CURDATE() - INTERVAL 26 DAY, CURDATE() - INTERVAL 21 DAY, 5, 25.00, FALSE),
    -- selin: daha eski geç iade, 15 TL ÖDENMİŞ (geçmişte görünür)
    (@eski2,  @selin, @staff, CURDATE() - INTERVAL 80 DAY, CURDATE() - INTERVAL 66 DAY, CURDATE() - INTERVAL 63 DAY, 3, 15.00, TRUE),
    -- deniz: zamanında iade, cezasız (sadece geçmiş)
    (@eski2,  @deniz, @staff, CURDATE() - INTERVAL 30 DAY, CURDATE() - INTERVAL 16 DAY, CURDATE() - INTERVAL 18 DAY, 0, 0, FALSE);

-- ---------------------------------------------------------------------
-- Rezervasyonlar
-- ---------------------------------------------------------------------
INSERT INTO reservations (book_id, member_id, copy_id, request_date, ready_date, status) VALUES
    -- Kuyruktaki Kitap: tek kopya elif'te, sırada 3 kişi
    (@b_kuyruk, @ece,  NULL,  NOW() - INTERVAL 3 DAY, NULL, 'WAITING'),
    (@b_kuyruk, @oya,  NULL,  NOW() - INTERVAL 2 DAY, NULL, 'WAITING'),
    (@b_kuyruk, @emre, NULL,  NOW() - INTERVAL 1 DAY, NULL, 'WAITING'),
    -- Mavi Defter: kaan'ın hazır rezervasyonunun süresi doldu (bekletme 3 gün), nil sırada
    (@b_mavi,   @kaan, @mavi, NOW() - INTERVAL 6 DAY, CURDATE() - INTERVAL 4 DAY, 'READY'),
    (@b_mavi,   @nil,  NULL,  NOW() - INTERVAL 5 DAY, NULL, 'WAITING'),
    -- Kayıp Şehir: kopyası yok, oya bekliyor (kitap silinemez)
    (@b_kayip,  @oya,  NULL,  NOW() - INTERVAL 1 DAY, NULL, 'WAITING'),
    -- Geçmiş: iptal edilmiş ve karşılanmış talepler (Rezervasyonlar ekranında filtrelenebilir)
    (@b_kuyruk, @deniz, NULL,   NOW() - INTERVAL 40 DAY, NULL, 'CANCELLED'),
    ((SELECT id FROM books WHERE isbn='9786061000007'), @deniz, @eski2, NOW() - INTERVAL 33 DAY, CURDATE() - INTERVAL 31 DAY, 'FULFILLED');

-- ---------------------------------------------------------------------
-- Bildirimler (okunmuş ve okunmamış)
-- ---------------------------------------------------------------------
INSERT INTO notifications (user_id, message, is_read) VALUES
    (@elif,  '"Sabah Treni" (TEST-9786061000001-01) ödünç verildi. Son iade tarihi bugün.', TRUE),
    (@elif,  '"Kuyruktaki Kitap" için 3 kişi sırada bekliyor; lütfen zamanında iade ediniz.', FALSE),
    (@burak, '"Sabah Treni" kitabının iade süresi geçti. Gecikme cezası işlemeye devam ediyor.', FALSE),
    (@selin, '"Eski Defterler" iade alındı. Gecikme cezası 25.00 TL (5 gün).', FALSE),
    (@kaan,  'Rezerve ettiğiniz "Mavi Defter" kitabı hazır. 3 gün içinde kütüphaneden alınız.', FALSE),
    (@ece,   '"Kuyruktaki Kitap" için rezervasyonunuz sıraya alındı.', TRUE);

COMMIT;
