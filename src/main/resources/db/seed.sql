-- =====================================================================
-- KÜTÜPHANE YÖNETİM SİSTEMİ - ÖRNEK VERİLER (seed.sql)
-- schema.sql'den SONRA çalıştırın.
--
-- Hazır giriş bilgileri:
--   Personel : admin  / admin123
--   Üyeler   : ayse   / uye123
--              mehmet / uye123
--              zeynep / uye123
-- (Şifreler veritabanında SHA-256 özeti olarak durur, düz metin olarak değil.)
-- =====================================================================

-- Türkçe karakterlerin (ş, ğ, ı, ü, ö, ç) doğru kaydedilmesi için
SET NAMES utf8mb4;

USE kutuphane;

-- ---------------------------------------------------------------------
-- DOĞAÇ: sistem ayarları ve kullanıcılar
-- ---------------------------------------------------------------------
INSERT INTO settings (setting_key, setting_value) VALUES
    ('MAX_LOANS', '3'),               -- bir üyenin aynı anda alabileceği en fazla kitap
    ('LOAN_DAYS', '14'),              -- ödünç süresi (gün)
    ('DAILY_FINE', '5.00'),           -- günlük gecikme cezası (TL)
    ('RESERVATION_HOLD_DAYS', '3');   -- hazır rezervasyonun bekletileceği gün sayısı

INSERT INTO users (user_no, username, email, password_hash, first_name, last_name, phone, role) VALUES
    ('P0001', 'admin',  'admin@kutuphane.com',
     '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Kütüphane', 'Personeli', '02881234567', 'STAFF'),
    ('U0001', 'ayse',   'ayse.yilmaz@ornek.com',
     '909432891ecf4613f9f114aa14fe04e5df547a8f0acadcc51fcd8fb52509f071', 'Ayşe',   'Yılmaz', '05321112233', 'MEMBER'),
    ('U0002', 'mehmet', 'mehmet.demir@ornek.com',
     '909432891ecf4613f9f114aa14fe04e5df547a8f0acadcc51fcd8fb52509f071', 'Mehmet', 'Demir',  '05332223344', 'MEMBER'),
    ('U0003', 'zeynep', 'zeynep.kaya@ornek.com',
     '909432891ecf4613f9f114aa14fe04e5df547a8f0acadcc51fcd8fb52509f071', 'Zeynep', 'Kaya',   '05343334455', 'MEMBER');

-- ---------------------------------------------------------------------
-- FIRAT: kitap ve kopya örnek verilerini bu satırın altına ekleyecek
-- ---------------------------------------------------------------------


-- ---------------------------------------------------------------------
-- AKİF: ödünç, rezervasyon ve bildirim örnek verilerini bu satırın altına ekleyecek
-- ---------------------------------------------------------------------

