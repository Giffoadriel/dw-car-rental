package com.dwcarrental.service;

import com.dwcarrental.model.JenisMobil; // Mengimpor entitas JenisMobil
import com.dwcarrental.repository.JenisMobilRepository; // Mengimpor JenisMobilRepository
import java.math.BigDecimal; // Mengimpor BigDecimal untuk tarif sewa dan denda
import java.util.List; // Mengimpor List untuk hasil query
import org.springframework.dao.DataIntegrityViolationException; // Mengimpor exception pelanggaran foreign key saat hapus
import org.springframework.data.domain.Sort; // Mengimpor Sort untuk pengurutan data
import org.springframework.stereotype.Service; // Menandai class sebagai Spring Service
import org.springframework.transaction.annotation.Transactional; // Mengelola transaksi database

@Service // Mendaftarkan JenisMobilService sebagai bean Spring
@Transactional(readOnly = true) // Membaca data secara read-only secara default
public class JenisMobilService {

    private final JenisMobilRepository jenisMobilRepository; // Repository akses data jenis mobil

    public JenisMobilService(JenisMobilRepository jenisMobilRepository) {
        this.jenisMobilRepository = jenisMobilRepository; // Menyuntikkan JenisMobilRepository via constructor
    }

    public List<JenisMobil> ambilSemua() {
        return jenisMobilRepository.findAll(Sort.by("namaJenis").ascending()); // Mengambil seluruh jenis mobil terurut nama jenis
    }

    public JenisMobil ambilBerdasarkanId(Integer idJenis) {
        return jenisMobilRepository.findById(idJenis) // Mencari jenis mobil berdasarkan ID
                .orElseThrow(() -> new IllegalArgumentException("Data jenis mobil tidak ditemukan.")); // Melempar error jika ID tidak ada
    }

    @Transactional // Membuka transaksi tulis untuk menyimpan jenis mobil baru
    public void simpanBaru(String namaJenis,
                           Integer kapasitas,
                           BigDecimal tarifSewaPerHari,
                           BigDecimal tarifDendaPerHari) {
        String namaBersih = wajibDiisi(namaJenis, "Nama jenis mobil wajib diisi."); // Validasi nama jenis wajib diisi
        Integer kapasitasBersih = validasiKapasitas(kapasitas); // Validasi kapasitas minimal 1
        BigDecimal sewaBersih = validasiTarif(tarifSewaPerHari, "Tarif sewa per hari wajib diisi dan tidak boleh negatif."); // Validasi tarif sewa
        BigDecimal dendaBersih = validasiTarif(tarifDendaPerHari, "Tarif denda per hari wajib diisi dan tidak boleh negatif."); // Validasi tarif denda

        if (jenisMobilRepository.existsByNamaJenisIgnoreCase(namaBersih)) { // Mencegah duplikasi nama jenis mobil
            throw new IllegalArgumentException("Nama jenis mobil sudah terdaftar.");
        }

        JenisMobil jenisMobil = new JenisMobil(); // Membuat objek entitas JenisMobil baru
        jenisMobil.setNamaJenis(namaBersih); // Mengisi nama jenis mobil
        jenisMobil.setKapasitas(kapasitasBersih); // Mengisi kapasitas penumpang
        jenisMobil.setTarifSewaPerHari(sewaBersih); // Mengisi tarif sewa per hari
        jenisMobil.setTarifDendaPerHari(dendaBersih); // Mengisi tarif denda per hari

        jenisMobilRepository.save(jenisMobil); // Menyimpan jenis mobil baru ke database
    }

    @Transactional // Membuka transaksi tulis untuk memperbarui data jenis mobil
    public void perbarui(Integer idJenis,
                         String namaJenis,
                         Integer kapasitas,
                         BigDecimal tarifSewaPerHari,
                         BigDecimal tarifDendaPerHari) {
        String namaBersih = wajibDiisi(namaJenis, "Nama jenis mobil wajib diisi."); // Validasi nama jenis wajib diisi
        Integer kapasitasBersih = validasiKapasitas(kapasitas); // Validasi kapasitas minimal 1
        BigDecimal sewaBersih = validasiTarif(tarifSewaPerHari, "Tarif sewa per hari wajib diisi dan tidak boleh negatif."); // Validasi tarif sewa
        BigDecimal dendaBersih = validasiTarif(tarifDendaPerHari, "Tarif denda per hari wajib diisi dan tidak boleh negatif."); // Validasi tarif denda

        if (jenisMobilRepository.existsByNamaJenisIgnoreCaseAndIdJenisNot(namaBersih, idJenis)) { // Mengecek bentrok nama pada data lain
            throw new IllegalArgumentException("Nama jenis mobil sudah digunakan oleh data lain.");
        }

        JenisMobil jenisMobil = ambilBerdasarkanId(idJenis); // Mengambil data jenis mobil yang akan diperbarui
        jenisMobil.setNamaJenis(namaBersih); // Memperbarui nama jenis mobil
        jenisMobil.setKapasitas(kapasitasBersih); // Memperbarui kapasitas penumpang
        jenisMobil.setTarifSewaPerHari(sewaBersih); // Memperbarui tarif sewa per hari
        jenisMobil.setTarifDendaPerHari(dendaBersih); // Memperbarui tarif denda per hari

        jenisMobilRepository.save(jenisMobil); // Menyimpan perubahan ke database
    }

    @Transactional // Membuka transaksi tulis untuk menghapus jenis mobil
    public void hapus(Integer idJenis) {
        JenisMobil jenisMobil = ambilBerdasarkanId(idJenis); // Memastikan data jenis mobil ada sebelum dihapus

        try {
            jenisMobilRepository.delete(jenisMobil); // Menghapus data jenis mobil
            jenisMobilRepository.flush(); // Memaksa eksekusi SQL delete sebelum commit
        } catch (DataIntegrityViolationException ex) { // Ditangkap jika jenis mobil masih dipakai oleh data mobil
            throw new IllegalArgumentException(
                    "Jenis mobil tidak dapat dihapus karena masih digunakan oleh data mobil.");
        }
    }

    private String wajibDiisi(String nilai, String pesanError) {
        if (nilai == null || nilai.trim().isEmpty()) { // Mengecek null atau string kosong
            throw new IllegalArgumentException(pesanError);
        }
        return nilai.trim(); // Mengembalikan teks yang sudah di-trim
    }

    private Integer validasiKapasitas(Integer kapasitas) {
        if (kapasitas == null || kapasitas < 1) { // Memastikan kapasitas minimal 1 penumpang
            throw new IllegalArgumentException("Kapasitas penumpang minimal 1 orang.");
        }
        return kapasitas; // Mengembalikan kapasitas valid
    }

    private BigDecimal validasiTarif(BigDecimal tarif, String pesanError) {
        if (tarif == null || tarif.compareTo(BigDecimal.ZERO) < 0) { // Memastikan tarif tidak null dan tidak negatif
            throw new IllegalArgumentException(pesanError);
        }
        return tarif; // Mengembalikan tarif valid
    }
}