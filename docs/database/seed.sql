-- ============================================================
-- SEED DATA : Dummy Data Lengkap PT DW Car Rental AnimalLand
-- ============================================================

USE dw_car_rental;
GO

-- Bersihkan data lama jika menjalankan ulang (urutan child -> parent)
DELETE FROM dbo.pembayaran_transaksi;
DELETE FROM dbo.kondisi_mobil;
DELETE FROM dbo.transaksi_sewa;
DELETE FROM dbo.pegawai;
DELETE FROM dbo.member;
DELETE FROM dbo.mobil;
DELETE FROM dbo.jenis_mobil;
DELETE FROM dbo.cabang;
GO

-- Reset IDENTITY ke 0 agar ID mulai dari 1
DBCC CHECKIDENT ('dbo.pembayaran_transaksi', RESEED, 0);
DBCC CHECKIDENT ('dbo.kondisi_mobil', RESEED, 0);
DBCC CHECKIDENT ('dbo.transaksi_sewa', RESEED, 0);
DBCC CHECKIDENT ('dbo.pegawai', RESEED, 0);
DBCC CHECKIDENT ('dbo.member', RESEED, 0);
DBCC CHECKIDENT ('dbo.mobil', RESEED, 0);
DBCC CHECKIDENT ('dbo.jenis_mobil', RESEED, 0);
DBCC CHECKIDENT ('dbo.cabang', RESEED, 0);
GO

-- 1. Dummy Data Cabang (ID 1..2)
INSERT INTO dbo.cabang (nama_cabang, alamat, telepon) VALUES
    (N'Cabang AnimalLand Pusat', N'Jl. Raya AnimalLand No. 10, Bandung', N'022-87654321'),
    (N'Cabang AnimalLand Utara', N'Jl. Setiabudi No. 88, Bandung', N'022-87659988');
GO

-- 2. Dummy Data Jenis Mobil (ID 1..4)
INSERT INTO dbo.jenis_mobil (nama_jenis, kapasitas, tarif_sewa_per_hari, tarif_denda_per_hari) VALUES
    (N'City Car', 4, 275000.00, 100000.00),
    (N'MPV Keluarga', 7, 375000.00, 150000.00),
    (N'SUV', 5, 500000.00, 200000.00),
    (N'Minibus / Van', 12, 750000.00, 300000.00);
GO

-- 3. Dummy Data Mobil (ID 1..6)
-- ID 1 & 2: TERSEDIA (Cabang 1)
-- ID 3: DISEWA (Cabang 1, sedang dipakai di transaksi aktif ID 2)
-- ID 4: PERAWATAN (Cabang 1)
-- ID 5 & 6: TERSEDIA (Cabang 2)
INSERT INTO dbo.mobil (plat_nomor, merk, model, tahun, status, id_jenis, id_cabang) VALUES
    (N'D 1201 ABC', N'Toyota',     N'Agya GR Sport',  2023, N'TERSEDIA',  1, 1),
    (N'D 1402 DEF', N'Toyota',     N'Avanza G',       2024, N'TERSEDIA',  2, 1),
    (N'D 1603 GHI', N'Honda',      N'HR-V SE',        2023, N'DISEWA',    3, 1),
    (N'D 1804 JKL', N'Toyota',     N'HiAce Commuter', 2022, N'PERAWATAN', 4, 1),
    (N'D 2105 MNO', N'Daihatsu',   N'Xenia R',        2023, N'TERSEDIA',  2, 2),
    (N'D 2306 PQR', N'Mitsubishi', N'Xpander Sport',  2024, N'TERSEDIA',  2, 2);
GO

-- 4. Dummy Data Member (ID 1..4)
INSERT INTO dbo.member (nama, no_identitas, telepon, email, alamat, tgl_daftar) VALUES
    (N'Raka Pratama',   N'3273011205980001', N'081223344551', N'raka.pratama@example.com',  N'Jl. Ciumbuleuit No. 45, Bandung',    '2026-09-10'),
    (N'Siti Nurhaliza', N'3273022408990002', N'081334455662', N'siti.nur@example.com',      N'Jl. Dago Pakar No. 19, Bandung',     '2026-10-02'),
    (N'Bima Santoso',   N'3273031501970003', N'085667788993', N'bima.santoso@example.com',  N'Jl. Buah Batu No. 112, Bandung',    '2026-10-20'),
    (N'Nadia Kusuma',   N'3273040911000004', N'087778899004', NULL,                        N'Jl. Surya Sumantri No. 77, Bandung', '2026-11-05');
GO

-- 5. Dummy Data Pegawai (ID 1..3)
-- password_hash menggunakan contoh hash BCrypt placeholder untuk keperluan dummy
INSERT INTO dbo.pegawai (nama, username, password_hash, role, id_cabang) VALUES
    (N'Andi Wijaya',   N'admin_pusat',   N'$2a$10$7EqJtq98hPqGU7oUUR6.O.5m2q6v1X9x9uQ8y0Z2W4e6R8t0Y2u4K', N'ADMIN',   1),
    (N'Dewi Lestari',  N'petugas_pusat', N'$2a$10$9KpLtq98hPqGU7oUUR6.O.8n3r7w2Y0z1A3x5C7v9B1n3M5k7J9h', N'PETUGAS', 1),
    (N'Fajar Nugroho', N'petugas_utara', N'$2a$10$2LmNtq98hPqGU7oUUR6.O.1p4s8x3Z1a2B4c6D8e0F2g4H6j8K0l', N'PETUGAS', 2);
GO

-- 6. Dummy Data Transaksi Sewa (ID 1..2)
-- Transaksi 1: SELESAI & LUNAS (sewa 2 hari @375.000 = 750.000 + denda telat 1 hari 150.000 = total 900.000)
-- Transaksi 2: BERJALAN & DP (sewa 3 hari @500.000 = 1.500.000, baru bayar DP 500.000 via TRANSFER)
INSERT INTO dbo.transaksi_sewa (
    id_member, id_mobil, id_pegawai,
    tgl_pinjam, tgl_rencana_kembali, tgl_kembali_aktual,
    total_sewa, denda, metode_pembayaran, status_pembayaran, tgl_bayar, status
) VALUES
    (
        1, 2, 2,
        '2026-11-20 09:00:00', '2026-11-22 09:00:00', '2026-11-23 08:30:00',
        750000.00, 150000.00, N'QRIS', N'LUNAS', '2026-11-23 08:35:00', N'SELESAI'
    ),
    (
        2, 3, 2,
        '2026-12-12 10:00:00', '2026-12-15 10:00:00', NULL,
        1500000.00, 0.00, N'TRANSFER', N'DP', '2026-12-12 09:55:00', N'BERJALAN'
    );
GO

-- 7. Dummy Data Kondisi Mobil (ID 1..3)
INSERT INTO dbo.kondisi_mobil (id_transaksi, tipe_catatan, deskripsi, path_foto, waktu_catat) VALUES
    (1, N'SEBELUM', N'Bodi mulus, ban tebal, AC dingin, bahan bakar penuh',   N'/uploads/kondisi/trx1_sebelum.jpg', '2026-11-20 08:50:00'),
    (1, N'SESUDAH',  N'Bodi bersih, ada baret halus di bumper belakang kiri', N'/uploads/kondisi/trx1_sesudah.jpg', '2026-11-23 08:35:00'),
    (2, N'SEBELUM', N'Kondisi prima saat serah terima, ban cadangan lengkap', N'/uploads/kondisi/trx2_sebelum.jpg', '2026-12-12 09:50:00');
GO

-- 8. Dummy Data Riwayat Pembayaran Transaksi (ID 1..3)
-- Transaksi 1: bayar sewa 750.000 + bayar denda 150.000 (total 900.000 -> LUNAS)
-- Transaksi 2: bayar DP 500.000 dari total sewa 1.500.000 (sisa 1.000.000 -> DP)
INSERT INTO dbo.pembayaran_transaksi (
    id_transaksi, id_pegawai, jenis_pembayaran, metode_pembayaran, nominal, waktu_bayar, keterangan
) VALUES
    (1, 2, N'SEWA',  N'QRIS',     750000.00, '2026-11-20 09:05:00', N'Pembayaran biaya sewa 2 hari (QRIS-20261120-001)'),
    (1, 2, N'DENDA', N'TUNAI',    150000.00, '2026-11-23 08:35:00', N'Denda keterlambatan 1 hari saat pengembalian'),
    (2, 2, N'SEWA',  N'TRANSFER', 500000.00, '2026-12-12 09:55:00', N'Uang muka / DP sewa 3 hari (TRF-BCA-88912)');
GO