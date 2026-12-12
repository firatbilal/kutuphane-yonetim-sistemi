-- =====================================================================
-- KÜTÜPHANE YÖNETİM SİSTEMİ - VERİTABANI ŞEMASI (schema.sql)
-- Ekibin "Ortak teknik sözleşme"sindeki tabloların tamamı burada.
-- Tablo veya kolon değişikliği gerekirse önce Doğaç'a haber verin.
--
-- NASIL ÇALIŞTIRILIR (MySQL Workbench):
--   File > Open SQL Script... > bu dosyayı seçin > şimşek simgesine basın.
--
-- DİKKAT: Bu dosya tabloları SİLİP yeniden oluşturur; içindeki veriler gider.
-- Ardından örnek veriler için seed.sql dosyasını çalıştırın.
-- =====================================================================

-- Türkçe karakterlerin (ş, ğ, ı, ü, ö, ç) doğru kaydedilmesi için
SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS kutuphane
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_turkish_ci;

USE kutuphane;

-- Tablolar, birbirine bağlı oldukları için ters sırayla silinir
DROP TABLE IF EXISTS notifications;
DROP TABLE IF EXISTS reservations;
DROP TABLE IF EXISTS loans;
DROP TABLE IF EXISTS book_copies;
DROP TABLE IF EXISTS books;
DROP TABLE IF EXISTS settings;
DROP TABLE IF EXISTS users;

-- ---------------------------------------------------------------------
-- DOĞAÇ: kullanıcılar ve sistem ayarları
-- ---------------------------------------------------------------------
CREATE TABLE users (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    user_no       VARCHAR(20)  NOT NULL UNIQUE,        -- üyeler U0001, personel P0001
    username      VARCHAR(50)  NOT NULL UNIQUE,
    email         VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(64)  NOT NULL,               -- SHA-256 özeti, düz şifre değil
    first_name    VARCHAR(50)  NOT NULL,
    last_name     VARCHAR(50)  NOT NULL,
    phone         VARCHAR(20),
    role          ENUM('MEMBER','STAFF') NOT NULL,
    active        BOOLEAN NOT NULL DEFAULT TRUE,       -- silmek yerine pasifleştirme
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE settings (
    setting_key   VARCHAR(50)  PRIMARY KEY,            -- MAX_LOANS, LOAN_DAYS, DAILY_FINE, RESERVATION_HOLD_DAYS
    setting_value VARCHAR(100) NOT NULL
);

-- ---------------------------------------------------------------------
-- FIRAT: katalog (kitap kaydı) ve fiziksel kopyalar
-- ---------------------------------------------------------------------
CREATE TABLE books (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    isbn         VARCHAR(20)  NOT NULL UNIQUE,
    title        VARCHAR(200) NOT NULL,
    author       VARCHAR(150) NOT NULL,
    publisher    VARCHAR(150),
    publish_year INT,
    category     VARCHAR(80)  NOT NULL,
    description  TEXT
);

CREATE TABLE book_copies (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    book_id        INT NOT NULL,
    barcode        VARCHAR(30) NOT NULL UNIQUE,
    shelf_location VARCHAR(50),                        -- ör. "A-3 / Roman"
    status         ENUM('AVAILABLE','ON_LOAN','RESERVED','LOST','DAMAGED') NOT NULL DEFAULT 'AVAILABLE',
    FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE RESTRICT
);

-- ---------------------------------------------------------------------
-- AKİF: ödünç, rezervasyon ve bildirimler
-- ---------------------------------------------------------------------
CREATE TABLE loans (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    copy_id      INT NOT NULL,
    member_id    INT NOT NULL,
    staff_id     INT NOT NULL,
    loan_date    DATE NOT NULL,
    due_date     DATE NOT NULL,
    return_date  DATE NULL,                            -- NULL = kitap hâlâ üyede
    overdue_days INT NOT NULL DEFAULT 0,
    fine_amount  DECIMAL(8,2) NOT NULL DEFAULT 0,
    fine_paid    BOOLEAN NOT NULL DEFAULT FALSE,
    FOREIGN KEY (copy_id)   REFERENCES book_copies(id),
    FOREIGN KEY (member_id) REFERENCES users(id),
    FOREIGN KEY (staff_id)  REFERENCES users(id)
);

CREATE TABLE reservations (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    book_id      INT NOT NULL,
    member_id    INT NOT NULL,
    copy_id      INT NULL,                             -- kopya ayrılınca dolar
    request_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ready_date   DATE NULL,
    status       ENUM('WAITING','READY','FULFILLED','CANCELLED') NOT NULL DEFAULT 'WAITING',
    FOREIGN KEY (book_id)   REFERENCES books(id),
    FOREIGN KEY (member_id) REFERENCES users(id),
    FOREIGN KEY (copy_id)   REFERENCES book_copies(id)
);

CREATE TABLE notifications (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    user_id    INT NOT NULL,
    message    VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_read    BOOLEAN NOT NULL DEFAULT FALSE,
    FOREIGN KEY (user_id) REFERENCES users(id)
);
