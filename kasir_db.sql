-- ============================================================
--  FILE    : kasir_db.sql  (V3 - Clean & Standard)
--  DATABASE: kasir_db
--
--  Standar yang diterapkan:
--  1. Password di-hash dengan SHA2 (bukan plain text)
--  2. Kolom ENUM untuk role & kategori (bukan VARCHAR bebas)
--  3. CHECK CONSTRAINT untuk quantity > 0, harga >= 0, stok >= 0
--  4. INDEX pada kolom yang sering dipakai WHERE / JOIN
--  5. COMMENT pada setiap tabel dan kolom penting
--  6. Trigger otomatis hitung subtotal saat INSERT detail_transaksi
--  7. Trigger otomatis kurangi stok saat INSERT detail_transaksi
--  8. Trigger otomatis kembalikan stok saat DELETE detail_transaksi
--  9. View untuk laporan harian (vw_laporan_harian)
-- 10. Stored Procedure untuk rekap penjualan per kasir
-- ============================================================

DROP DATABASE IF EXISTS kasir_db;

CREATE DATABASE kasir_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE kasir_db;

-- ============================================================
--  1. TABEL: users
-- ============================================================
CREATE TABLE users (
    id_user   INT          NOT NULL AUTO_INCREMENT  COMMENT 'Primary key user',
    username  VARCHAR(50)  NOT NULL                 COMMENT 'Nama login, harus unik',
    password  VARCHAR(255) NOT NULL                 COMMENT 'Password ter-hash (SHA2-256)',
    role      ENUM('admin','kasir') NOT NULL
              DEFAULT 'kasir'                       COMMENT 'Level akses pengguna',
    created_at DATETIME    NOT NULL
              DEFAULT CURRENT_TIMESTAMP             COMMENT 'Waktu akun dibuat',
    PRIMARY KEY (id_user),
    UNIQUE KEY uq_username (username)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='Data pengguna aplikasi kasir';

-- ============================================================
--  2. TABEL: products
-- ============================================================
CREATE TABLE products (
    id_produk   INT            NOT NULL AUTO_INCREMENT  COMMENT 'Primary key produk',
    nama_produk VARCHAR(100)   NOT NULL                 COMMENT 'Nama produk yang dijual',
    harga       DECIMAL(15, 2) NOT NULL DEFAULT 0.00    COMMENT 'Harga jual satuan',
    stok        INT            NOT NULL DEFAULT 0        COMMENT 'Jumlah stok tersedia',
    PRIMARY KEY (id_produk),
    KEY idx_nama_produk (nama_produk),
    CONSTRAINT chk_harga_positif CHECK (harga >= 0),
    CONSTRAINT chk_stok_positif  CHECK (stok  >= 0)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='Katalog produk yang dijual toko';

-- ============================================================
--  3. TABEL: transaksi  (Header Penjualan)
--     FK: id_user → users
-- ============================================================
CREATE TABLE transaksi (
    id_transaksi INT            NOT NULL AUTO_INCREMENT  COMMENT 'Primary key / nomor nota',
    tanggal      DATE           NOT NULL                 COMMENT 'Tanggal transaksi',
    id_user      INT            NOT NULL                 COMMENT 'FK: kasir yang mencatat',
    total_harga  DECIMAL(15, 2) NOT NULL DEFAULT 0.00    COMMENT 'Total nilai penjualan satu nota',
    deskripsi    VARCHAR(255)            DEFAULT NULL     COMMENT 'Catatan tambahan (opsional)',
    created_at   DATETIME       NOT NULL
                 DEFAULT CURRENT_TIMESTAMP               COMMENT 'Waktu transaksi dicatat',
    PRIMARY KEY (id_transaksi),
    KEY idx_transaksi_tanggal (tanggal),
    KEY idx_transaksi_user    (id_user),
    CONSTRAINT fk_transaksi_user
        FOREIGN KEY (id_user) REFERENCES users (id_user)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_total_harga_positif CHECK (total_harga >= 0)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='Header penjualan — satu baris = satu nota belanja';

-- ============================================================
--  4. TABEL: detail_transaksi  (Item per Nota)
--     FK: id_transaksi → transaksi, id_produk → products
-- ============================================================
CREATE TABLE detail_transaksi (
    id_detail    INT            NOT NULL AUTO_INCREMENT  COMMENT 'Primary key detail',
    id_transaksi INT            NOT NULL                 COMMENT 'FK: nota yang memiliki item ini',
    id_produk    INT            NOT NULL                 COMMENT 'FK: produk yang dibeli',
    quantity     INT            NOT NULL DEFAULT 1       COMMENT 'Jumlah unit yang dibeli',
    harga_satuan DECIMAL(15, 2) NOT NULL                 COMMENT 'Snapshot harga saat transaksi',
    subtotal     DECIMAL(15, 2) NOT NULL                 COMMENT 'harga_satuan × quantity',
    PRIMARY KEY (id_detail),
    KEY idx_detail_transaksi (id_transaksi),
    KEY idx_detail_produk    (id_produk),
    CONSTRAINT fk_detail_transaksi
        FOREIGN KEY (id_transaksi) REFERENCES transaksi (id_transaksi)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_detail_produk
        FOREIGN KEY (id_produk) REFERENCES products (id_produk)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_quantity_positif     CHECK (quantity     > 0),
    CONSTRAINT chk_harga_satuan_positif CHECK (harga_satuan >= 0),
    CONSTRAINT chk_subtotal_positif     CHECK (subtotal     >= 0)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='Item belanja per nota — satu baris = satu jenis produk dalam satu nota';

-- ============================================================
--  5. TABEL: pengeluaran  (Operasional Toko)
--     FK: id_user → users
-- ============================================================
CREATE TABLE pengeluaran (
    id_pengeluaran INT            NOT NULL AUTO_INCREMENT  COMMENT 'Primary key pengeluaran',
    tanggal        DATE           NOT NULL                  COMMENT 'Tanggal pengeluaran',
    id_user        INT            NOT NULL                  COMMENT 'FK: user yang mencatat',
    kategori       ENUM(
                     'Bahan Belanja',
                     'Operasional',
                     'Listrik',
                     'Gaji',
                     'Sewa',
                     'Lain-lain'
                   ) NOT NULL DEFAULT 'Lain-lain'           COMMENT 'Jenis pengeluaran',
    keterangan     VARCHAR(255)            DEFAULT NULL      COMMENT 'Detail keterangan (opsional)',
    total          DECIMAL(15, 2) NOT NULL DEFAULT 0.00      COMMENT 'Nominal pengeluaran',
    deskripsi      VARCHAR(255)            DEFAULT NULL      COMMENT 'Catatan tambahan (opsional)',
    created_at     DATETIME       NOT NULL
                   DEFAULT CURRENT_TIMESTAMP                 COMMENT 'Waktu pengeluaran dicatat',
    PRIMARY KEY (id_pengeluaran),
    KEY idx_pengeluaran_tanggal (tanggal),
    KEY idx_pengeluaran_user    (id_user),
    CONSTRAINT fk_pengeluaran_user
        FOREIGN KEY (id_user) REFERENCES users (id_user)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_total_positif CHECK (total >= 0)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='Pengeluaran operasional toko';

-- ============================================================
--  TRIGGER 1: Hitung subtotal otomatis saat INSERT detail
-- ============================================================
DELIMITER $$
CREATE TRIGGER trg_detail_set_subtotal
BEFORE INSERT ON detail_transaksi
FOR EACH ROW
BEGIN
    SET NEW.subtotal = NEW.harga_satuan * NEW.quantity;
END$$
DELIMITER ;

-- ============================================================
--  TRIGGER 2: Kurangi stok produk saat item ditambahkan ke nota
-- ============================================================
DELIMITER $$
CREATE TRIGGER trg_detail_kurangi_stok
AFTER INSERT ON detail_transaksi
FOR EACH ROW
BEGIN
    UPDATE products
    SET    stok = stok - NEW.quantity
    WHERE  id_produk = NEW.id_produk;
END$$
DELIMITER ;

-- ============================================================
--  TRIGGER 3: Kembalikan stok produk saat item dihapus dari nota
-- ============================================================
DELIMITER $$
CREATE TRIGGER trg_detail_kembalikan_stok
AFTER DELETE ON detail_transaksi
FOR EACH ROW
BEGIN
    UPDATE products
    SET    stok = stok + OLD.quantity
    WHERE  id_produk = OLD.id_produk;
END$$
DELIMITER ;

-- ============================================================
--  VIEW: Laporan harian — gabungan 4 tabel
-- ============================================================
CREATE VIEW vw_laporan_harian AS
SELECT
    t.id_transaksi                      AS no_nota,
    t.tanggal                           AS tanggal,
    u.username                          AS kasir,
    p.nama_produk                       AS produk,
    dt.quantity                         AS qty,
    dt.harga_satuan                     AS harga_satuan,
    dt.subtotal                         AS subtotal,
    t.total_harga                       AS total_nota
FROM detail_transaksi dt
INNER JOIN transaksi t ON dt.id_transaksi = t.id_transaksi
INNER JOIN products  p ON dt.id_produk    = p.id_produk
INNER JOIN users     u ON t.id_user       = u.id_user
ORDER BY t.tanggal DESC, t.id_transaksi, dt.id_detail;

-- ============================================================
--  VIEW: Rekap penjualan per kasir
-- ============================================================
CREATE VIEW vw_rekap_per_kasir AS
SELECT
    u.username                          AS kasir,
    COUNT(DISTINCT t.id_transaksi)      AS jumlah_nota,
    SUM(t.total_harga)                  AS total_penjualan
FROM transaksi t
INNER JOIN users u ON t.id_user = u.id_user
GROUP BY u.id_user, u.username
ORDER BY total_penjualan DESC;

-- ============================================================
--  DATA AWAL: users  (password di-hash SHA2-256)
-- ============================================================
INSERT INTO users (username, password, role) VALUES
    ('admin',   SHA2('admin123',  256), 'admin'),
    ('manajer', SHA2('manajer99', 256), 'admin'),
    ('kasir1',  SHA2('kasir123',  256), 'kasir'),
    ('kasir2',  SHA2('kasir456',  256), 'kasir'),
    ('kasir3',  SHA2('kasir789',  256), 'kasir');

-- ============================================================
--  DATA AWAL: products (20 produk)
-- ============================================================
INSERT INTO products (id_produk, nama_produk, harga, stok) VALUES
    ( 1, 'Beras 5kg',           65000.00,  45),
    ( 2, 'Beras 10kg',         125000.00,  30),
    ( 3, 'Minyak Goreng 1L',    20000.00, 120),
    ( 4, 'Minyak Goreng 2L',    38000.00,  60),
    ( 5, 'Gula Pasir 1kg',      15000.00,  90),
    ( 6, 'Tepung Terigu 1kg',   12000.00,  75),
    ( 7, 'Telur 1kg',           28000.00,  50),
    ( 8, 'Telur 10 butir',      22000.00,  80),
    ( 9, 'Sabun Mandi Batang',   5000.00, 180),
    (10, 'Sabun Cuci Piring',    8000.00, 100),
    (11, 'Shampo Sachet',        2500.00, 250),
    (12, 'Mie Instan',           3500.00, 400),
    (13, 'Kopi Sachet',          2000.00, 300),
    (14, 'Teh Celup isi 25',    10000.00, 150),
    (15, 'Air Mineral 600ml',    3000.00, 250),
    (16, 'Air Mineral 1500ml',   5000.00, 200),
    (17, 'Susu UHT 250ml',       5500.00, 130),
    (18, 'Roti Tawar',          15000.00,  40),
    (19, 'Kerupuk Udang',        8000.00,  90),
    (20, 'Saus Sambal 135ml',   12000.00,  70);

-- ============================================================
--  DATA AWAL: transaksi + detail_transaksi
--  Catatan: subtotal dihitung otomatis oleh trigger
-- ============================================================
INSERT INTO transaksi (id_transaksi, tanggal, id_user, total_harga, deskripsi) VALUES
    (1, CURDATE(),                               3, 270000.00, 'Penjualan pagi'),
    (2, CURDATE(),                               4, 156000.00, 'Penjualan sore'),
    (3, DATE_SUB(CURDATE(), INTERVAL 1 DAY),     5, 212000.00, NULL),
    (4, DATE_SUB(CURDATE(), INTERVAL 1 DAY),     3,  86500.00, NULL),
    (5, DATE_SUB(CURDATE(), INTERVAL 2 DAY),     4, 423000.00, NULL);

-- Stok dikurangi otomatis oleh trigger trg_detail_kurangi_stok
INSERT INTO detail_transaksi (id_transaksi, id_produk, quantity, harga_satuan) VALUES
    (1,  1,  3, 65000.00),
    (1,  5,  5, 15000.00),
    (2, 12, 20,  3500.00),
    (2, 15, 10,  3000.00),
    (2,  7,  2, 28000.00),
    (3,  3,  4, 20000.00),
    (3,  8,  6, 22000.00),
    (4, 13, 15,  2000.00),
    (4, 17,  3,  5500.00),
    (4,  9,  8,  5000.00),
    (5,  1,  5, 65000.00),
    (5,  6,  4, 12000.00),
    (5, 11, 20,  2500.00);

-- ============================================================
--  DATA AWAL: pengeluaran
-- ============================================================
INSERT INTO pengeluaran (tanggal, id_user, kategori, keterangan, total) VALUES
    (CURDATE(),                              1, 'Bahan Belanja', 'Beli beras dan minyak goreng', 450000.00),
    (CURDATE(),                              1, 'Operasional',   'Beli kantong plastik',          35000.00),
    (DATE_SUB(CURDATE(), INTERVAL 1 DAY),    2, 'Listrik',       'Tagihan PLN toko',             125000.00),
    (DATE_SUB(CURDATE(), INTERVAL 7 DAY),    2, 'Gaji',          'Gaji kasir1 toko',            2500000.00);
