INSERT INTO cabang (nama_cabang, alamat, telepon) VALUES
('Cabang Pusat', 'Jl. Dago No. 1', '022-111111'),
('Cabang Utara', 'Jl. Ciumbuleuit No. 8', '022-222222'),
('Cabang Selatan', 'Jl. Riau No. 15', '022-333333');

INSERT INTO jenis_mobil (nama_jenis, kapasitas, tarif_sewa_per_hari, tarif_denda_per_hari) VALUES
('MPV', 7, 350000, 100000),
('City Car', 5, 300000, 90000),
('SUV', 7, 500000, 150000);

INSERT INTO mobil (plat_nomor, merk, model, tahun, status, id_jenis, id_cabang) VALUES
('B 1234 AB', 'Toyota', 'Avanza', 2022, 'TERSEDIA', 1, 1),
('D 5678 CD', 'Honda', 'Brio', 2023, 'DISEWA', 2, 2),
('B 9012 EF', 'Daihatsu', 'Xenia', 2022, 'TERSEDIA', 1, 1),
('D 3456 GH', 'Toyota', 'Innova', 2021, 'PERAWATAN', 1, 3),
('B 7788 IJ', 'Suzuki', 'Ertiga', 2023, 'TERSEDIA', 1, 2),
('D 2468 KL', 'Honda', 'Jazz', 2022, 'DISEWA', 2, 3);