-- ============================================================
-- SCHEMA : Basis Data PT DW Car Rental AnimalLand (SQL Server)
-- Versi  : Lengkap (termasuk pembayaran pada transaksi & log)
-- ============================================================

IF DB_ID(N'dw_car_rental') IS NULL
BEGIN
    CREATE DATABASE dw_car_rental;
END
GO

USE dw_car_rental;
GO

-- Hapus tabel jika sudah ada (urutan child -> parent)
IF OBJECT_ID(N'dbo.pembayaran_transaksi', N'U') IS NOT NULL DROP TABLE dbo.pembayaran_transaksi;
IF OBJECT_ID(N'dbo.kondisi_mobil', N'U') IS NOT NULL DROP TABLE dbo.kondisi_mobil;
IF OBJECT_ID(N'dbo.transaksi_sewa', N'U') IS NOT NULL DROP TABLE dbo.transaksi_sewa;
IF OBJECT_ID(N'dbo.pegawai', N'U') IS NOT NULL DROP TABLE dbo.pegawai;
IF OBJECT_ID(N'dbo.member', N'U') IS NOT NULL DROP TABLE dbo.member;
IF OBJECT_ID(N'dbo.mobil', N'U') IS NOT NULL DROP TABLE dbo.mobil;
IF OBJECT_ID(N'dbo.jenis_mobil', N'U') IS NOT NULL DROP TABLE dbo.jenis_mobil;
IF OBJECT_ID(N'dbo.cabang', N'U') IS NOT NULL DROP TABLE dbo.cabang;
GO

-- 1. Tabel Cabang
CREATE TABLE dbo.cabang (
    id_cabang    INT IDENTITY(1,1) NOT NULL,
    nama_cabang  VARCHAR(100)        NOT NULL,
    alamat       VARCHAR(255)        NOT NULL,
    telepon      VARCHAR(20)         NULL,
    CONSTRAINT PK_cabang PRIMARY KEY CLUSTERED (id_cabang ASC)
);
GO

-- 2. Tabel Jenis Mobil
CREATE TABLE dbo.jenis_mobil (
    id_jenis              INT IDENTITY(1,1) NOT NULL,
    nama_jenis            VARCHAR(50)         NOT NULL,
    kapasitas             INT                 NOT NULL,
    tarif_sewa_per_hari   DECIMAL(12,2)       NOT NULL,
    tarif_denda_per_hari  DECIMAL(12,2)       NOT NULL,
    CONSTRAINT PK_jenis_mobil PRIMARY KEY CLUSTERED (id_jenis ASC),
    CONSTRAINT UQ_jenis_mobil_nama UNIQUE (nama_jenis),
    CONSTRAINT CK_jenis_mobil_kapasitas CHECK (kapasitas > 0),
    CONSTRAINT CK_jenis_mobil_tarif_sewa CHECK (tarif_sewa_per_hari >= 0),
    CONSTRAINT CK_jenis_mobil_tarif_denda CHECK (tarif_denda_per_hari >= 0)
);
GO

-- 3. Tabel Mobil
CREATE TABLE dbo.mobil (
    id_mobil    INT IDENTITY(1,1) NOT NULL,
    plat_nomor  VARCHAR(15)         NOT NULL,
    merk        VARCHAR(50)         NOT NULL,
    model       VARCHAR(50)         NOT NULL,
    tahun       INT                 NULL,
    status      VARCHAR(20)         NOT NULL CONSTRAINT DF_mobil_status DEFAULT ('TERSEDIA'),
    id_jenis    INT                 NOT NULL,
    id_cabang   INT                 NOT NULL,
    CONSTRAINT PK_mobil PRIMARY KEY CLUSTERED (id_mobil ASC),
    CONSTRAINT UQ_mobil_plat_nomor UNIQUE (plat_nomor),
    CONSTRAINT FK_mobil_jenis_mobil FOREIGN KEY (id_jenis)
        REFERENCES dbo.jenis_mobil (id_jenis),
    CONSTRAINT FK_mobil_cabang FOREIGN KEY (id_cabang)
        REFERENCES dbo.cabang (id_cabang),
    CONSTRAINT CK_mobil_status CHECK (status IN ('TERSEDIA', 'DISEWA', 'PERAWATAN')),
    CONSTRAINT CK_mobil_tahun CHECK (tahun IS NULL OR (tahun >= 1990 AND tahun <= 2100))
);
GO

-- 4. Tabel Member
CREATE TABLE dbo.member (
    id_member     INT IDENTITY(1,1) NOT NULL,
    nama          VARCHAR(100)        NOT NULL,
    no_identitas  VARCHAR(30)         NOT NULL,
    telepon       VARCHAR(20)         NOT NULL,
    email         VARCHAR(100)        NULL,
    alamat        VARCHAR(255)        NULL,
    tgl_daftar    DATE                NOT NULL CONSTRAINT DF_member_tgl_daftar DEFAULT (CAST(GETDATE() AS DATE)),
    CONSTRAINT PK_member PRIMARY KEY CLUSTERED (id_member ASC),
    CONSTRAINT UQ_member_no_identitas UNIQUE (no_identitas)
);
GO

-- 5. Tabel Pegawai
CREATE TABLE dbo.pegawai (
    id_pegawai     INT IDENTITY(1,1) NOT NULL,
    nama           VARCHAR(100)        NOT NULL,
    username       VARCHAR(50)         NOT NULL,
    password_hash  VARCHAR(255)        NOT NULL,
    role           VARCHAR(20)         NOT NULL,
    id_cabang      INT                 NOT NULL,
    CONSTRAINT PK_pegawai PRIMARY KEY CLUSTERED (id_pegawai ASC),
    CONSTRAINT UQ_pegawai_username UNIQUE (username),
    CONSTRAINT FK_pegawai_cabang FOREIGN KEY (id_cabang)
        REFERENCES dbo.cabang (id_cabang),
    CONSTRAINT CK_pegawai_role CHECK (role IN ('ADMIN', 'PETUGAS'))
);
GO

-- 6. Tabel Transaksi Sewa
CREATE TABLE dbo.transaksi_sewa (
    id_transaksi          INT IDENTITY(1,1) NOT NULL,
    id_member             INT                 NOT NULL,
    id_mobil              INT                 NOT NULL,
    id_pegawai            INT                 NOT NULL,
    tgl_pinjam            DATETIME            NOT NULL,
    tgl_rencana_kembali   DATETIME            NOT NULL,
    tgl_kembali_aktual    DATETIME            NULL,
    total_sewa            DECIMAL(12,2)       NOT NULL CONSTRAINT DF_transaksi_total_sewa DEFAULT (0),
    denda                 DECIMAL(12,2)       NOT NULL CONSTRAINT DF_transaksi_denda DEFAULT (0),
    metode_pembayaran     VARCHAR(20)         NULL,
    status_pembayaran     VARCHAR(20)         NOT NULL CONSTRAINT DF_transaksi_status_pembayaran DEFAULT ('BELUM_BAYAR'),
    tgl_bayar             DATETIME            NULL,
    status                VARCHAR(20)         NOT NULL CONSTRAINT DF_transaksi_status DEFAULT ('BERJALAN'),
    CONSTRAINT PK_transaksi_sewa PRIMARY KEY CLUSTERED (id_transaksi ASC),
    CONSTRAINT FK_transaksi_member FOREIGN KEY (id_member)
        REFERENCES dbo.member (id_member),
    CONSTRAINT FK_transaksi_mobil FOREIGN KEY (id_mobil)
        REFERENCES dbo.mobil (id_mobil),
    CONSTRAINT FK_transaksi_pegawai FOREIGN KEY (id_pegawai)
        REFERENCES dbo.pegawai (id_pegawai),
    CONSTRAINT CK_transaksi_status CHECK (status IN ('BERJALAN', 'SELESAI')),
    CONSTRAINT CK_transaksi_status_pembayaran CHECK (status_pembayaran IN ('BELUM_BAYAR', 'DP', 'LUNAS')),
    CONSTRAINT CK_transaksi_metode_pembayaran CHECK (
        metode_pembayaran IS NULL OR metode_pembayaran IN ('TUNAI', 'TRANSFER', 'QRIS', 'EWALLET')
    ),
    CONSTRAINT CK_transaksi_rentang_tanggal CHECK (tgl_rencana_kembali >= tgl_pinjam),
    CONSTRAINT CK_transaksi_total_sewa CHECK (total_sewa >= 0),
    CONSTRAINT CK_transaksi_denda CHECK (denda >= 0)
);
GO

-- 7. Tabel Kondisi Mobil
CREATE TABLE dbo.kondisi_mobil (
    id_kondisi    INT IDENTITY(1,1) NOT NULL,
    id_transaksi  INT                 NOT NULL,
    tipe_catatan  VARCHAR(10)         NOT NULL,
    deskripsi     VARCHAR(255)        NOT NULL,
    path_foto     VARCHAR(255)        NOT NULL,
    waktu_catat   DATETIME            NOT NULL CONSTRAINT DF_kondisi_waktu_catat DEFAULT (GETDATE()),
    CONSTRAINT PK_kondisi_mobil PRIMARY KEY CLUSTERED (id_kondisi ASC),
    CONSTRAINT FK_kondisi_transaksi_sewa FOREIGN KEY (id_transaksi)
        REFERENCES dbo.transaksi_sewa (id_transaksi),
    CONSTRAINT CK_kondisi_tipe_catatan CHECK (tipe_catatan IN ('SEBELUM', 'SESUDAH'))
);
GO

-- 8. Tabel Riwayat / Detail Pembayaran Transaksi
CREATE TABLE dbo.pembayaran_transaksi (
    id_pembayaran      INT IDENTITY(1,1) NOT NULL,
    id_transaksi       INT                 NOT NULL,
    id_pegawai         INT                 NOT NULL,
    jenis_pembayaran   VARCHAR(20)         NOT NULL,
    metode_pembayaran  VARCHAR(20)         NOT NULL,
    nominal            DECIMAL(12,2)       NOT NULL,
    waktu_bayar        DATETIME            NOT NULL CONSTRAINT DF_pembayaran_waktu_bayar DEFAULT (GETDATE()),
    keterangan         VARCHAR(255)        NULL,
    CONSTRAINT PK_pembayaran_transaksi PRIMARY KEY CLUSTERED (id_pembayaran ASC),
    CONSTRAINT FK_pembayaran_transaksi_sewa FOREIGN KEY (id_transaksi)
        REFERENCES dbo.transaksi_sewa (id_transaksi),
    CONSTRAINT FK_pembayaran_pegawai FOREIGN KEY (id_pegawai)
        REFERENCES dbo.pegawai (id_pegawai),
    CONSTRAINT CK_pembayaran_jenis CHECK (jenis_pembayaran IN ('SEWA', 'DENDA', 'PELUNASAN')),
    CONSTRAINT CK_pembayaran_metode CHECK (metode_pembayaran IN ('TUNAI', 'TRANSFER', 'QRIS', 'EWALLET')),
    CONSTRAINT CK_pembayaran_nominal CHECK (nominal > 0)
);
GO

-- Index pendukung foreign key, status, dan pelaporan pembayaran
CREATE NONCLUSTERED INDEX IX_mobil_id_jenis ON dbo.mobil (id_jenis);
CREATE NONCLUSTERED INDEX IX_mobil_id_cabang_status ON dbo.mobil (id_cabang, status);
CREATE NONCLUSTERED INDEX IX_pegawai_id_cabang ON dbo.pegawai (id_cabang);
CREATE NONCLUSTERED INDEX IX_transaksi_id_member ON dbo.transaksi_sewa (id_member);
CREATE NONCLUSTERED INDEX IX_transaksi_id_mobil_status ON dbo.transaksi_sewa (id_mobil, status);
CREATE NONCLUSTERED INDEX IX_transaksi_id_pegawai ON dbo.transaksi_sewa (id_pegawai);
CREATE NONCLUSTERED INDEX IX_transaksi_status_pembayaran ON dbo.transaksi_sewa (status_pembayaran, tgl_bayar);
CREATE NONCLUSTERED INDEX IX_kondisi_id_transaksi ON dbo.kondisi_mobil (id_transaksi);
CREATE NONCLUSTERED INDEX IX_pembayaran_id_transaksi ON dbo.pembayaran_transaksi (id_transaksi);
CREATE NONCLUSTERED INDEX IX_pembayaran_id_pegawai ON dbo.pembayaran_transaksi (id_pegawai);
GO