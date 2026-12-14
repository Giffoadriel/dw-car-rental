package com.dwcarrental.service;

import com.dwcarrental.model.Cabang; // Mengimpor entitas Cabang
import com.dwcarrental.repository.CabangRepository; // Mengimpor CabangRepository
import java.util.List; // Mengimpor List untuk hasil query
import org.springframework.dao.DataIntegrityViolationException; // Mengimpor exception pelanggaran foreign key saat hapus
import org.springframework.stereotype.Service; // Menandai kelas sebagai Spring Service
import org.springframework.transaction.annotation.Transactional; // Mengelola transaksi database

@Service // Mendaftarkan CabangService sebagai bean Spring
@Transactional(readOnly = true) // Membaca data secara read-only secara default
public class CabangService {

    private final CabangRepository cabangRepository; // Repository akses data tabel cabang

    public CabangService(CabangRepository cabangRepository) {
        this.cabangRepository = cabangRepository; // Menyuntikkan CabangRepository via constructor
    }

    public List<Cabang> ambilSemua() {
        return cabangRepository.findAllByOrderByNamaCabangAsc(); // Mengambil seluruh cabang terurut berdasarkan nama cabang
    }

    public Cabang ambilBerdasarkanId(Integer idCabang) {
        return cabangRepository.findById(idCabang) // Mencari cabang berdasarkan ID
                .orElseThrow(() -> new IllegalArgumentException("Data cabang tidak ditemukan.")); // Error jika ID tidak ada
    }

    @Transactional // Membuka transaksi tulis untuk menambah cabang baru
    public void simpanBaru(String namaCabang, String alamat, String telepon) {
        String namaBersih = wajibDiisi(namaCabang, "Nama cabang wajib diisi."); // Validasi nama cabang wajib diisi
        String alamatBersih = wajibDiisi(alamat, "Alamat cabang wajib diisi."); // Validasi alamat cabang wajib diisi
        String teleponBersih = normalisasiTelepon(telepon); // Membersihkan dan memvalidasi nomor telepon jika diisi

        if (cabangRepository.existsByNamaCabangIgnoreCase(namaBersih)) { // Mencegah nama cabang ganda
            throw new IllegalArgumentException("Nama cabang sudah terdaftar.");
        }

        Cabang cabang = new Cabang(); // Membuat objek entitas Cabang baru
        cabang.setNamaCabang(namaBersih); // Mengisi nama cabang
        cabang.setAlamat(alamatBersih); // Mengisi alamat cabang
        cabang.setTelepon(teleponBersih); // Mengisi nomor telepon cabang

        cabangRepository.save(cabang); // Menyimpan cabang baru ke database
    }

    @Transactional // Membuka transaksi tulis untuk memperbarui data cabang
    public void perbarui(Integer idCabang, String namaCabang, String alamat, String telepon) {
        String namaBersih = wajibDiisi(namaCabang, "Nama cabang wajib diisi."); // Validasi nama cabang wajib diisi
        String alamatBersih = wajibDiisi(alamat, "Alamat cabang wajib diisi."); // Validasi alamat cabang wajib diisi
        String teleponBersih = normalisasiTelepon(telepon); // Membersihkan dan memvalidasi nomor telepon jika diisi

        if (cabangRepository.existsByNamaCabangIgnoreCaseAndIdCabangNot(namaBersih, idCabang)) { // Mencegah bentrok nama cabang pada data lain
            throw new IllegalArgumentException("Nama cabang sudah digunakan oleh cabang lain.");
        }

        Cabang cabang = ambilBerdasarkanId(idCabang); // Mengambil data cabang yang akan diperbarui
        cabang.setNamaCabang(namaBersih); // Memperbarui nama cabang
        cabang.setAlamat(alamatBersih); // Memperbarui alamat cabang
        cabang.setTelepon(teleponBersih); // Memperbarui nomor telepon cabang

        cabangRepository.save(cabang); // Menyimpan perubahan ke database
    }

    @Transactional // Membuka transaksi tulis untuk menghapus cabang
    public void hapus(Integer idCabang) {
        Cabang cabang = ambilBerdasarkanId(idCabang); // Memastikan data cabang ada sebelum dihapus

        try {
            cabangRepository.delete(cabang); // Menghapus data cabang
            cabangRepository.flush(); // Memaksa eksekusi SQL delete sebelum commit
        } catch (DataIntegrityViolationException ex) { // Ditangkap jika cabang masih dipakai mobil/pegawai/transaksi
            throw new IllegalArgumentException(
                    "Cabang tidak dapat dihapus karena masih digunakan oleh data mobil, pegawai, atau transaksi.");
        }
    }

    private String wajibDiisi(String nilai, String pesanError) {
        if (nilai == null || nilai.trim().isEmpty()) { // Mengecek null atau string kosong
            throw new IllegalArgumentException(pesanError);
        }
        return nilai.trim(); // Mengembalikan teks yang sudah di-trim
    }

    private String normalisasiTelepon(String telepon) {
        if (telepon == null) {
            return null; // Mengembalikan null jika kosong
        }
        String bersih = telepon.trim(); // Menghapus spasi di awal/akhir
        if (bersih.isEmpty()) {
            return null; // Mengubah string kosong menjadi null
        }
        if (bersih.length() > 20) { // Menyesuaikan batas panjang kolom telepon di entitas Cabang (length = 20)
            throw new IllegalArgumentException("Nomor telepon maksimal 20 karakter.");
        }
        return bersih; // Mengembalikan nomor telepon valid
    }
}