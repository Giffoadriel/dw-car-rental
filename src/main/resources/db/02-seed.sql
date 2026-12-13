-- ============================================================
-- 02-seed.sql : Dummy Data Master & Transaksi (PostgreSQL)
-- ============================================================

-- 1. Cabang (ID 1..3)
INSERT INTO cabang (nama_cabang, alamat, telepon) VALUES
('Cabang Pusat', 'Jl. Dago No. 1', '022-111111'),
('Cabang Utara', 'Jl. Ciumbuleuit No. 8', '022-222222'),
('Cabang Selatan', 'Jl. Riau No. 15', '022-333333');

-- 2. Jenis Mobil (ID 1..3)
INSERT INTO jenis_mobil (nama_jenis, kapasitas, tarif_sewa_per_hari, tarif_denda_per_hari) VALUES
('MPV', 7, 350000.00, 100000.00),
('City Car', 5, 300000.00, 90000.00),
('SUV', 7, 500000.00, 150000.00)
ON CONFLICT (nama_jenis) DO NOTHING;

-- 3. Mobil (ID 1..6)
-- ID 2 (D 5678 CD) & ID 6 (D 2468 KL) berstatus DISEWA agar konsisten dengan transaksi aktif
INSERT INTO mobil (plat_nomor, merk, model, tahun, status, id_jenis, id_cabang) VALUES
('B 1234 AB', 'Toyota', 'Avanza', 2022, 'TERSEDIA', 1, 1),
('D 5678 CD', 'Honda', 'Brio', 2023, 'DISEWA', 2, 2),
('B 9012 EF', 'Daihatsu', 'Xenia', 2022, 'TERSEDIA', 1, 1),
('D 3456 GH', 'Toyota', 'Innova', 2021, 'PERAWATAN', 1, 3),
('B 7788 IJ', 'Suzuki', 'Ertiga', 2023, 'TERSEDIA', 1, 2),
('D 2468 KL', 'Honda', 'Jazz', 2022, 'DISEWA', 2, 3)
ON CONFLICT (plat_nomor) DO NOTHING;

-- 4. Member (ID 1..3)
INSERT INTO member (nama, no_identitas, telepon, email, alamat, tgl_daftar) VALUES
('Raka Pratama', '3273011205980001', '081223344551', 'raka.pratama@example.com', 'Jl. Ciumbuleuit No. 45, Bandung', '2026-09-10'),
('Siti Nurhaliza', '3273022408990002', '081334455662', 'siti.nur@example.com', 'Jl. Dago Pakar No. 19, Bandung', '2026-10-02'),
('Bima Santoso', '3273031501970003', '085667788993', 'bima.santoso@example.com', 'Jl. Buah Batu No. 112, Bandung', '2026-10-20')
ON CONFLICT (no_identitas) DO NOTHING;

-- Catatan: Pastikan 03-seed-akun.sql dijalankan sebelum/bersamaan agar id_pegawai (1, 2, dst.) tersedia
-- 5. Transaksi Sewa (ID 1..3)
-- Transaksi 1: SELESAI & LUNAS (sewa 2 hari @350.000 = 700.000 + denda 100.000 = 800.000)
-- Transaksi 2: BERJALAN & DP (mobil ID 2 / D 5678 CD, sewa 3 hari @300.000 = 900.000, DP 300.000)
-- Transaksi 3: BERJALAN & BELUM_BAYAR (mobil ID 6 / D 2468 KL, sewa 2 hari @300.000 = 600.000)
INSERT INTO transaksi_sewa (
    id_member, id_mobil, id_pegawai,
    tgl_pinjam, tgl_rencana_kembali, tgl_kembali_aktual,
    total_sewa, denda, metode_pembayaran, status_pembayaran, tgl_bayar, status
) VALUES
(
    1, 1, 1,
    '2026-11-20 09:00:00', '2026-11-22 09:00:00', '2026-11-23 08:30:00',
    700000.00, 100000.00, 'QRIS', 'LUNAS', '2026-11-23 08:35:00', 'SELESAI'
),
(
    2, 2, 2,
    '2026-12-12 10:00:00', '2026-12-15 10:00:00', NULL,
    900000.00, 0.00, 'TRANSFER', 'DP', '2026-12-12 09:50:00', 'BERJALAN'
),
(
    3, 6, 2,
    '2026-12-13 13:00:00', '2026-12-15 13:00:00', NULL,
    600000.00, 0.00, NULL, 'BELUM_BAYAR', NULL, 'BERJALAN'
);

-- 6. Kondisi Mobil (ID 1..4)
INSERT INTO kondisi_mobil (id_transaksi, tipe_catatan, deskripsi, path_foto, waktu_catat) VALUES
(1, 'SEBELUM', 'Bodi mulus, ban tebal, AC dingin, BBM penuh', '/uploads/kondisi/trx1_sebelum.jpg', '2026-11-20 08:50:00'),
(1, 'SESUDAH', 'Bodi bersih, lecet ringan di bumper belakang kiri', '/uploads/kondisi/trx1_sesudah.jpg', '2026-11-23 08:35:00'),
(2, 'SEBELUM', 'Kondisi prima saat serah terima, ban cadangan ada', '/uploads/kondisi/trx2_sebelum.jpg', '2026-12-12 09:50:00'),
(3, 'SEBELUM', 'Interior bersih, kaca & lampu normal', '/uploads/kondisi/trx3_sebelum.jpg', '2026-12-13 12:55:00');

-- 7. Riwayat Pembayaran Transaksi (ID 1..3)
INSERT INTO pembayaran_transaksi (
    id_transaksi, id_pegawai, jenis_pembayaran, metode_pembayaran, nominal, waktu_bayar, keterangan
) VALUES
(1, 1, 'SEWA', 'QRIS', 700000.00, '2026-11-20 09:05:00', 'Pembayaran biaya sewa 2 hari'),
(1, 1, 'DENDA', 'TUNAI', 100000.00, '2026-11-23 08:35:00', 'Denda keterlambatan 1 hari'),
(2, 2, 'SEWA', 'TRANSFER', 300000.00, '2026-12-12 09:50:00', 'DP sewa 3 hari via transfer');