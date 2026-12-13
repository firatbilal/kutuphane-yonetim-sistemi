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
-- FIRAT: kitap ve kopya örnek verileri
-- ---------------------------------------------------------------------
INSERT INTO books (isbn, title, author, publisher, publish_year, category, description) VALUES
    ('9786051111111', 'Kıyıdaki Ev', 'Aylin Yalçın', 'Mavi Kitap', 2018, 'Roman', 'Bir sahil kasabasında geçen aile romanı.'),
    ('9786052222222', 'Gökyüzünün Haritası', 'Cem Arda', 'Bilim Ufku', 2021, 'Bilim', 'Astronomi ve evren üzerine giriş kitabı.'),
    ('9786053333333', 'Anadolu’da İzler', 'Nehir Aksoy', 'Tarih Yolu', 2016, 'Tarih', 'Anadolu uygarlıklarına kısa bir bakış.'),
    ('9786054444444', 'Düşünmenin Yolları', 'Mert Ekin', 'Agora', 2020, 'Felsefe', 'Temel felsefe sorularına giriş.'),
    ('9786055555555', 'Bir Hayatın Notları', 'Selin Demir', 'Portre', 2015, 'Biyografi', 'Bir bilim insanının yaşam öyküsü.'),
    ('9786056666666', 'Minik Kaşifler', 'Ece Güneş', 'Çınar Çocuk', 2022, 'Çocuk', 'Çocuklar için doğa ve keşif öyküleri.'),
    ('9786057777777', 'Zihni Anlamak', 'Barış Er', 'İç Dünya', 2019, 'Psikoloji', 'Günlük yaşamdan psikoloji konuları.'),
    ('9786058888888', 'Kodun Temelleri', 'Deniz Kaya', 'Tekno Yayın', 2023, 'Teknoloji', 'Programlama kavramlarına başlangıç.'),
    ('9786059999999', 'Sessiz Mısralar', 'Duru Işık', 'Şiir Evi', 2017, 'Şiir', 'Çağdaş şiirlerden seçmeler.'),
    ('9786050000000', 'Renk ve Biçim', 'Ozan Toprak', 'Atölye', 2024, 'Sanat', 'Görsel sanatlara ve tasarıma giriş.')
ON DUPLICATE KEY UPDATE
    title = VALUES(title),
    author = VALUES(author),
    publisher = VALUES(publisher),
    publish_year = VALUES(publish_year),
    category = VALUES(category),
    description = VALUES(description);

INSERT IGNORE INTO book_copies (book_id, barcode, shelf_location, status)
SELECT books.id, sample.barcode, sample.shelf_location, sample.status
FROM (
    SELECT '9786051111111' AS isbn, 'FIRAT-9786051111111-01' AS barcode, 'A-1 / Roman' AS shelf_location, 'AVAILABLE' AS status
    UNION ALL SELECT '9786051111111', 'FIRAT-9786051111111-02', 'A-1 / Roman', 'AVAILABLE'
    UNION ALL SELECT '9786052222222', 'FIRAT-9786052222222-01', 'B-2 / Bilim', 'AVAILABLE'
    UNION ALL SELECT '9786052222222', 'FIRAT-9786052222222-02', 'B-2 / Bilim', 'LOST'
    UNION ALL SELECT '9786053333333', 'FIRAT-9786053333333-01', 'C-1 / Tarih', 'AVAILABLE'
    UNION ALL SELECT '9786053333333', 'FIRAT-9786053333333-02', 'C-1 / Tarih', 'DAMAGED'
    UNION ALL SELECT '9786054444444', 'FIRAT-9786054444444-01', 'D-3 / Felsefe', 'AVAILABLE'
    UNION ALL SELECT '9786054444444', 'FIRAT-9786054444444-02', 'D-3 / Felsefe', 'AVAILABLE'
    UNION ALL SELECT '9786055555555', 'FIRAT-9786055555555-01', 'E-2 / Biyografi', 'LOST'
    UNION ALL SELECT '9786055555555', 'FIRAT-9786055555555-02', 'E-2 / Biyografi', 'AVAILABLE'
    UNION ALL SELECT '9786056666666', 'FIRAT-9786056666666-01', 'F-1 / Çocuk', 'DAMAGED'
    UNION ALL SELECT '9786056666666', 'FIRAT-9786056666666-02', 'F-1 / Çocuk', 'AVAILABLE'
    UNION ALL SELECT '9786057777777', 'FIRAT-9786057777777-01', 'G-4 / Psikoloji', 'AVAILABLE'
    UNION ALL SELECT '9786057777777', 'FIRAT-9786057777777-02', 'G-4 / Psikoloji', 'AVAILABLE'
    UNION ALL SELECT '9786058888888', 'FIRAT-9786058888888-01', 'H-2 / Teknoloji', 'LOST'
    UNION ALL SELECT '9786058888888', 'FIRAT-9786058888888-02', 'H-2 / Teknoloji', 'DAMAGED'
    UNION ALL SELECT '9786059999999', 'FIRAT-9786059999999-01', 'I-1 / Şiir', 'AVAILABLE'
    UNION ALL SELECT '9786059999999', 'FIRAT-9786059999999-02', 'I-1 / Şiir', 'AVAILABLE'
    UNION ALL SELECT '9786050000000', 'FIRAT-9786050000000-01', 'J-3 / Sanat', 'AVAILABLE'
    UNION ALL SELECT '9786050000000', 'FIRAT-9786050000000-02', 'J-3 / Sanat', 'AVAILABLE'
) AS sample
JOIN books ON books.isbn = sample.isbn;

-- ---------------------------------------------------------------------
-- AKİF: ödünç, rezervasyon ve bildirim örnek verilerini bu satırın altına ekleyecek
-- ---------------------------------------------------------------------

-- Otomatik artan kimlikler değişse de aynı barkod ve kullanıcılar seçilir.
START TRANSACTION;
SET @staff = (SELECT id FROM users WHERE username='admin');
SET @ayse = (SELECT id FROM users WHERE username='ayse');
SET @mehmet = (SELECT id FROM users WHERE username='mehmet');
SET @zeynep = (SELECT id FROM users WHERE username='zeynep');
SET @c1 = (SELECT id FROM book_copies WHERE barcode='FIRAT-9786051111111-01');
SET @c2 = (SELECT id FROM book_copies WHERE barcode='FIRAT-9786052222222-01');
SET @c3 = (SELECT id FROM book_copies WHERE barcode='FIRAT-9786053333333-01');
SET @c4 = (SELECT id FROM book_copies WHERE barcode='FIRAT-9786054444444-01');
SET @c5 = (SELECT id FROM book_copies WHERE barcode='FIRAT-9786055555555-02');

INSERT INTO loans(copy_id,member_id,staff_id,loan_date,due_date,return_date,overdue_days,fine_amount) VALUES
(@c1,@ayse,@staff,CURDATE()-INTERVAL 4 DAY,CURDATE()+INTERVAL 10 DAY,NULL,0,0),
(@c2,@mehmet,@staff,CURDATE()-INTERVAL 17 DAY,CURDATE()-INTERVAL 3 DAY,NULL,0,0),
(@c3,@zeynep,@staff,CURDATE()-INTERVAL 2 DAY,CURDATE()+INTERVAL 12 DAY,NULL,0,0),
(@c4,@zeynep,@staff,CURDATE()-INTERVAL 20 DAY,CURDATE()-INTERVAL 6 DAY,CURDATE()-INTERVAL 4 DAY,2,10.00);
UPDATE book_copies SET status='ON_LOAN' WHERE id IN (@c1,@c2,@c3);
UPDATE book_copies SET status='RESERVED' WHERE id=@c5;

INSERT INTO reservations(book_id,member_id,copy_id,request_date,ready_date,status) VALUES
((SELECT book_id FROM book_copies WHERE id=@c2),@ayse,NULL,NOW()-INTERVAL 2 DAY,NULL,'WAITING'),
((SELECT book_id FROM book_copies WHERE id=@c5),@ayse,@c5,NOW()-INTERVAL 1 DAY,CURDATE(),'READY');
INSERT INTO notifications(user_id,message) VALUES
(@ayse,'Rezerve ettiğiniz biyografi kitabı hazır. 3 gün içinde alınız.');
COMMIT;

