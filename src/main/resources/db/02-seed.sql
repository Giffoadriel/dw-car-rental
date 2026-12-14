-- ============================================================
-- 02-seed.sql : Dummy Data Master & Transaksi (PostgreSQL)
-- Jalankan setelah 01-schema.sql dan 03-seed-akun.sql
-- ============================================================

-- 1. Jenis Mobil (ID 1..3)
INSERT INTO jenis_mobil (nama_jenis, kapasitas, tarif_sewa_per_hari, tarif_denda_per_hari)
SELECT v.nama_jenis, v.kapasitas, v.tarif_sewa_per_hari, v.tarif_denda_per_hari
FROM (VALUES
    ('MPV', 7, 350000.00, 100000.00),
    ('City Car', 5, 300000.00, 90000.00),
    ('SUV', 7, 500000.00, 150000.00)
) AS v(nama_jenis, kapasitas, tarif_sewa_per_hari, tarif_denda_per_hari)
WHERE NOT EXISTS (
    SELECT 1 FROM jenis_mobil jm WHERE jm.nama_jenis = v.nama_jenis
);

-- 2. Mobil (ID 1..6)
-- ID 2 (D 5678 CD) & ID 6 (D 2468 KL) berstatus DISEWA agar konsisten dengan transaksi aktif
INSERT INTO mobil (plat_nomor, merk, model, tahun, status, id_jenis, id_cabang)
SELECT
    v.plat_nomor,
    v.merk,
    v.model,
    v.tahun,
    v.status,
    jm.id_jenis,
    v.id_cabang
FROM (VALUES
    ('B 1234 AB', 'Toyota',   'Avanza', 2022, 'TERSEDIA',  'MPV',      1),
    ('D 5678 CD', 'Honda',    'Brio',   2023, 'DISEWA',    'City Car', 2),
    ('B 9012 EF', 'Daihatsu', 'Xenia',  2022, 'TERSEDIA',  'MPV',      1),
    ('D 3456 GH', 'Toyota',   'Innova', 2021, 'PERAWATAN', 'MPV',      3),
    ('B 7788 IJ', 'Suzuki',   'Ertiga', 2023, 'TERSEDIA',  'MPV',      2),
    ('D 2468 KL', 'Honda',    'Jazz',   2022, 'DISEWA',    'City Car', 3)
) AS v(plat_nomor, merk, model, tahun, status, nama_jenis, id_cabang)
INNER JOIN jenis_mobil jm ON jm.nama_jenis = v.nama_jenis
WHERE NOT EXISTS (
    SELECT 1 FROM mobil m WHERE m.plat_nomor = v.plat_nomor
);

-- 3. Member (ID 1..3)
INSERT INTO member (nama, no_identitas, telepon, email, alamat, tgl_daftar)
SELECT v.nama, v.no_identitas, v.telepon, v.email, v.alamat, v.tgl_daftar::date
FROM (VALUES
    ('Raka Pratama',   '3273011205980001', '081223344551', 'raka.pratama@example.com', 'Jl. Ciumbuleuit No. 45, Bandung', '2026-09-10'),
    ('Siti Nurhaliza', '3273022408990002', '081334455662', 'siti.nur@example.com',     'Jl. Dago Pakar No. 19, Bandung',    '2026-10-02'),
    ('Bima Santoso',   '3273031501970003', '085667788993', 'bima.santoso@example.com', 'Jl. Buah Batu No. 112, Bandung',   '2026-10-20')
) AS v(nama, no_identitas, telepon, email, alamat, tgl_daftar)
WHERE NOT EXISTS (
    SELECT 1 FROM member mb WHERE mb.no_identitas = v.no_identitas
);

-- 4. Transaksi Sewa (di-insert jika belum ada transaksi dengan id_mobil & tgl_pinjam yang sama)
INSERT INTO transaksi_sewa (
    id_member, id_mobil, id_pegawai,
    tgl_pinjam, tgl_rencana_kembali, tgl_kembali_aktual,
    total_sewa, denda, metode_pembayaran, status_pembayaran, tgl_bayar, status
)
SELECT
    mb.id_member,
    m.id_mobil,
    pg.id_pegawai,
    v.tgl_pinjam::timestamp,
    v.tgl_rencana_kembali::timestamp,
    v.tgl_kembali_aktual::timestamp,
    v.total_sewa,
    v.denda,
    v.metode_pembayaran,
    v.status_pembayaran,
    v.tgl_bayar::timestamp,
    v.status
FROM (VALUES
    (
        '3273011205980001', 'B 1234 AB', 'admin',
        '2026-11-20 09:00:00', '2026-11-22 09:00:00', '2026-11-23 08:30:00',
        700000.00, 100000.00, 'QRIS',     'LUNAS',       '2026-11-23 08:35:00', 'SELESAI'
    ),
    (
        '3273022408990002', 'D 5678 CD', 'petugas',
        '2026-12-12 10:00:00', '2026-12-15 10:00:00', NULL,
        900000.00, 0.00,      'TRANSFER', 'DP',          '2026-12-12 09:50:00', 'BERJALAN'
    ),
    (
        '3273031501970003', 'D 2468 KL', 'petugas',
        '2026-12-13 13:00:00', '2026-12-15 13:00:00', NULL,
        600000.00, 0.00,      NULL,       'BELUM_BAYAR', NULL,                  'BERJALAN'
    )
) AS v(
    no_identitas, plat_nomor, username_pegawai,
    tgl_pinjam, tgl_rencana_kembali, tgl_kembali_aktual,
    total_sewa, denda, metode_pembayaran, status_pembayaran, tgl_bayar, status
)
INNER JOIN member mb  ON mb.no_identitas = v.no_identitas
INNER JOIN mobil m    ON m.plat_nomor = v.plat_nomor
INNER JOIN pegawai pg ON pg.username = v.username_pegawai
WHERE NOT EXISTS (
    SELECT 1
    FROM transaksi_sewa ts
    WHERE ts.id_mobil = m.id_mobil
      AND ts.tgl_pinjam = v.tgl_pinjam::timestamp
);

-- 5. Kondisi Mobil
INSERT INTO kondisi_mobil (id_transaksi, tipe_catatan, deskripsi, path_foto, waktu_catat)
SELECT
    ts.id_transaksi,
    v.tipe_catatan,
    v.deskripsi,
    v.path_foto,
    v.waktu_catat::timestamp
FROM (VALUES
    ('B 1234 AB', '2026-11-20 09:00:00', 'SEBELUM', 'Bodi mulus, ban tebal, AC dingin, BBM penuh',      '/uploads/kondisi/trx1_sebelum.jpg', '2026-11-20 08:50:00'),
    ('B 1234 AB', '2026-11-20 09:00:00', 'SESUDAH', 'Bodi bersih, lecet ringan di bumper belakang kiri', '/uploads/kondisi/trx1_sesudah.jpg', '2026-11-23 08:35:00'),
    ('D 5678 CD', '2026-12-12 10:00:00', 'SEBELUM', 'Kondisi prima saat serah terima, ban cadangan ada', '/uploads/kondisi/trx2_sebelum.jpg', '2026-12-12 09:50:00'),
    ('D 2468 KL', '2026-12-13 13:00:00', 'SEBELUM', 'Interior bersih, kaca & lampu normal',             '/uploads/kondisi/trx3_sebelum.jpg', '2026-12-13 12:55:00')
) AS v(plat_nomor, tgl_pinjam, tipe_catatan, deskripsi, path_foto, waktu_catat)
INNER JOIN mobil m ON m.plat_nomor = v.plat_nomor
INNER JOIN transaksi_sewa ts ON ts.id_mobil = m.id_mobil AND ts.tgl_pinjam = v.tgl_pinjam::timestamp
WHERE NOT EXISTS (
    SELECT 1
    FROM kondisi_mobil km
    WHERE km.id_transaksi = ts.id_transaksi
      AND km.tipe_catatan = v.tipe_catatan
);

-- 6. Riwayat Pembayaran Transaksi
INSERT INTO pembayaran_transaksi (
    id_transaksi, id_pegawai, jenis_pembayaran, metode_pembayaran, nominal, waktu_bayar, keterangan
)
SELECT
    ts.id_transaksi,
    pg.id_pegawai,
    v.jenis_pembayaran,
    v.metode_pembayaran,
    v.nominal,
    v.waktu_bayar::timestamp,
    v.keterangan
FROM (VALUES
    ('B 1234 AB', '2026-11-20 09:00:00', 'admin',   'SEWA',  'QRIS',     700000.00, '2026-11-20 09:05:00', 'Pembayaran biaya sewa 2 hari'),
    ('B 1234 AB', '2026-11-20 09:00:00', 'admin',   'DENDA', 'TUNAI',    100000.00, '2026-11-23 08:35:00', 'Denda keterlambatan 1 hari'),
    ('D 5678 CD', '2026-12-12 10:00:00', 'petugas', 'SEWA',  'TRANSFER', 300000.00, '2026-12-12 09:50:00', 'DP sewa 3 hari via transfer')
) AS v(plat_nomor, tgl_pinjam, username_pegawai, jenis_pembayaran, metode_pembayaran, nominal, waktu_bayar, keterangan)
INNER JOIN mobil m ON m.plat_nomor = v.plat_nomor
INNER JOIN transaksi_sewa ts ON ts.id_mobil = m.id_mobil AND ts.tgl_pinjam = v.tgl_pinjam::timestamp
INNER JOIN pegawai pg ON pg.username = v.username_pegawai
WHERE NOT EXISTS (
    SELECT 1
    FROM pembayaran_transaksi pt
    WHERE pt.id_transaksi = ts.id_transaksi
      AND pt.jenis_pembayaran = v.jenis_pembayaran
      AND pt.waktu_bayar = v.waktu_bayar::timestamp
);