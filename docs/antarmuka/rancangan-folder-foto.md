# Rancangan Penyimpanan Foto Kondisi Mobil

## Tujuan
Foto kondisi mobil (sebelum dan sesudah disewa) disimpan sebagai berkas di server. Database hanya menyimpan lokasi berkasnya pada kolom `path_foto` di tabel `kondisi_mobil`, bukan isi fotonya. Cara ini menjaga database tetap ringan dan berkas lebih mudah dikelola.

## Keputusan Rancangan
| Hal | Keputusan |
|---|---|
| Folder dasar | `uploads/` di akar proyek, lokasinya diatur lewat properti `app.upload-dir` |
| Susunan | `uploads/kondisi/{id_transaksi}/sebelum/` dan `uploads/kondisi/{id_transaksi}/sesudah/` |
| Nama berkas | `{uuid}.{ekstensi}`, bukan nama asli dari pengguna |
| Isi `path_foto` | Path relatif, misalnya `kondisi/12/sebelum/3f9a1c7e.jpg` |
| Format dan ukuran | JPG, JPEG, atau PNG, maksimal 5 MB per berkas |
| Jumlah foto | Satu baris `kondisi_mobil` mewakili satu foto |
| Penayangan | Aplikasi melayani folder tersebut lewat URL `/files/...` |

## Alasan
- Foto dikaitkan ke transaksi (`id_transaksi`), sesuai relasi pada `kondisi_mobil`, sehingga mudah dicari per sewa.
- Nama berkas acak mencegah tabrakan nama dan nama berkas berbahaya dari pengguna.
- Path relatif membuat data di database tetap valid jika folder dasar atau server berpindah.

## Contoh Struktur
```
uploads/
└── kondisi/
    └── 12/
        ├── sebelum/
        │   └── 3f9a1c7e-....jpg
        └── sesudah/
            └── b81d44aa-....jpg
```
Folder per transaksi dibuat otomatis oleh aplikasi saat ada foto yang diunggah.

## Catatan
- Isi `uploads/` tidak dimasukkan ke Git (diatur di `.gitignore`), hanya `uploads/.gitkeep`.
- Saat deployment (paket 6.2), folder `uploads/` harus berada di penyimpanan permanen yang tidak terhapus ketika server di-redeploy.
- Rancangan ini berstatus usulan dan menunggu konfirmasi Abram (pemegang "susunan folder repositori foto" di tabel peran WBS).