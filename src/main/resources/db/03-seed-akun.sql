-- ============================================================
-- 03-seed-akun.sql : Dummy Data Akun Pegawai (PostgreSQL)
-- ============================================================

INSERT INTO pegawai (nama, username, password_hash, role, id_cabang) VALUES
('Admin Pusat', 'admin', '$2a$10$8ONIZlZRugxPXcuW/6IG/eVfXohc/t/RlRSbe6uNGh.CJ0dLrV/xW', 'ADMIN', 1),
('Petugas Pusat', 'petugas', '$2a$10$rIZQJKxyp5OZCG.i.JMiAenQx5vxx/WMuhi5u7PuoFNr5/3Q9c12.', 'PETUGAS', 1),
('Petugas Utara', 'petugas_utara', '$2a$10$rIZQJKxyp5OZCG.i.JMiAenQx5vxx/WMuhi5u7PuoFNr5/3Q9c12.', 'PETUGAS', 2),
('Petugas Selatan', 'petugas_selatan', '$2a$10$rIZQJKxyp5OZCG.i.JMiAenQx5vxx/WMuhi5u7PuoFNr5/3Q9c12.', 'PETUGAS', 3)
ON CONFLICT (username) DO NOTHING;