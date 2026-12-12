# dw-car-rental

Sistem Informasi Rental Mobil berbasis web untuk PT DW Car Rental AnimalLand. Tugas Besar Manajemen Proyek, Kelompok 1, Informatika UNPAR.

Anggota Tim (NPM, Nama, Peran)
6182301092	Giffo Adriel Vellandhy	Project Manager & UI/UX
6182301072	Benedict Mulia Ananda	Full-Stack Developer & QA
6182401058	Abram Sanjaya Panjaitan	Backend Developer & DB Admin

Tentang Proyek

Sistem ini membantu pegawai di setiap cabang mengelola:

Data mobil, cabang, member, dan pegawai
Transaksi peminjaman dan pengembalian mobil
Perhitungan denda keterlambatan secara otomatis
Pencatatan kondisi mobil sebelum dan sesudah disewa, lengkap dengan foto

Pengembangan memakai metode Agile (4 sprint) dengan papan Kanban di Trello.

Struktur Folder
dw-car-rental/
├── docs/       dokumen proyek (TOR, WBS, perancangan database)
├── src/        kode sumber aplikasi
├── uploads/    foto kondisi mobil yang diunggah
└── README.md

Papan Kanban

Trello: https://trello.com/b/FxMkZxco/dw-car-rental
Kolom: Daftar Task, Antrian, Dikerjakan, Testing, Done.

## Cara Menjalankan
Prasyarat: JDK 21 (pastikan `JAVA_HOME` menunjuk ke JDK 21), PostgreSQL, Git.
1. Clone repo.
2. Buat database kosong bernama `dw_car_rental` di PostgreSQL.
3. Jalankan skrip di `src/main/resources/db/` secara berurutan pada database itu: `01-schema.sql`, `02-seed.sql`, lalu `03-seed-akun.sql`.
4. Salin `src/main/resources/local.properties.example` menjadi `src/main/resources/local.properties`, lalu isi password PostgreSQL.
5. Dari folder utama proyek, jalankan: `./mvnw spring-boot:run` (Windows: `.\mvnw.cmd spring-boot:run`).
6. Buka `http://localhost:8080`. Akun demo: `admin` / `admin123` atau `petugas` / `petugas123`.