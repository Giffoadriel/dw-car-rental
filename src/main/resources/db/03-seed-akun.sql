-- ============================================================
-- 03-seed-akun.sql : Cabang Awal & Akun Pegawai (PostgreSQL)
-- ============================================================

-- Pastikan data cabang tersedia terlebih dahulu sebelum insert pegawai
INSERT INTO cabang (id_cabang, nama_cabang, alamat, telepon) VALUES
(1, 'Cabang Pusat', 'Jl. Dago No. 1', '022-111111'),
(2, 'Cabang Utara', 'Jl. Ciumbuleuit No. 8', '022-222222'),
(3, 'Cabang Selatan', 'Jl. Riau No. 15', '022-333333')
ON CONFLICT (id_cabang) DO NOTHING;

-- Sinkronkan sequence id_cabang agar insert berikutnya tidak bentrok
SELECT setval(
    pg_get_serial_sequence('cabang', 'id_cabang'),
    COALESCE((SELECT MAX(id_cabang) FROM cabang), 1),
    true
);

-- Insert data akun pegawai
INSERT INTO pegawai (nama, username, password_hash, role, id_cabang) VALUES
('Admin Pusat', 'admin', '$2a$10$YmBo8ocVPOlXcHFbWPChbuCSsG8Hr6VNRHRQTdPmAqUb0GfNAA4tG', 'ADMIN', 1),
('Petugas Pusat', 'petugas_pusat', '$2a$10$.uqLvw9M3qEM3CSX1pw0seAS4/UX2JAom5yGPvUi2Lz3TS320dlu2', 'PETUGAS', 1),
('Petugas Utara', 'petugas_utara', '$2a$10$.uqLvw9M3qEM3CSX1pw0seAS4/UX2JAom5yGPvUi2Lz3TS320dlu2', 'PETUGAS', 2),
('Petugas Selatan', 'petugas_selatan', '$2a$10$.uqLvw9M3qEM3CSX1pw0seAS4/UX2JAom5yGPvUi2Lz3TS320dlu2', 'PETUGAS', 3)
ON CONFLICT (username) DO NOTHING;