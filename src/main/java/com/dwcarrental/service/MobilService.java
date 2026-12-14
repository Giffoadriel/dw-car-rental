package com.dwcarrental.service;

import com.dwcarrental.model.Cabang; // Mengimpor entitas Cabang
import com.dwcarrental.model.JenisMobil; // Mengimpor entitas JenisMobil
import com.dwcarrental.model.Mobil; // Mengimpor entitas Mobil
import com.dwcarrental.repository.CabangRepository; // Mengimpor repository Cabang
import com.dwcarrental.repository.JenisMobilRepository; // Mengimpor repository JenisMobil
import com.dwcarrental.repository.MobilRepository; // Mengimpor repository Mobil
import java.util.List; // Mengimpor List untuk hasil pencarian mobil
import java.util.Set; // Mengimpor Set untuk daftar status valid
import org.springframework.dao.DataIntegrityViolationException; // Mengimpor exception pelanggaran foreign key saat hapus
import org.springframework.data.domain.Sort; // Mengimpor Sort untuk pengurutan data awal
import org.springframework.stereotype.Service; // Menandai kelas sebagai service bean di Spring
import org.springframework.transaction.annotation.Transactional; // Mengelola transaksi JPA/database

@Service // Menandai kelas sebagai service bean di Spring
@Transactional(readOnly = true) // Menjaga sesi JPA aktif saat membaca relasi pada operasi read
public class MobilService {

    private static final Set<String> STATUS_VALID = Set.of("TERSEDIA", "DISEWA", "PERAWATAN"); // Daftar status unit mobil yang diperbolehkan

    private final MobilRepository mobilRepository; // Repository akses data tabel mobil
    private final JenisMobilRepository jenisMobilRepository; // Repository akses data tabel jenis_mobil
    private final CabangRepository cabangRepository; // Repository akses data tabel cabang

    public MobilService(MobilRepository mobilRepository,
                        JenisMobilRepository jenisMobilRepository,
                        CabangRepository cabangRepository) {
        this.mobilRepository = mobilRepository; // Menyuntikkan MobilRepository lewat constructor
        this.jenisMobilRepository = jenisMobilRepository; // Menyuntikkan JenisMobilRepository lewat constructor
        this.cabangRepository = cabangRepository; // Menyuntikkan CabangRepository lewat constructor
    }

    public List<Mobil> cari(Integer idCabang, String status, String kata) {
        String statusBersih = normalisasiInput(status); // Membersihkan spasi/string kosong pada filter status
        String kataBersih = normalisasiInput(kata); // Membersihkan spasi/string kosong pada kata kunci plat nomor

        return mobilRepository.findAll(Sort.by("idMobil")).stream() // Mengambil semua mobil terurut berdasarkan idMobil
                .filter(m -> idCabang == null // Lolos jika filter cabang tidak dipilih
                        || (m.getCabang() != null && idCabang.equals(m.getCabang().getIdCabang()))) // Cocokkan ID cabang secara aman
                .filter(m -> statusBersih == null // Lolos jika filter status tidak dipilih
                        || statusBersih.equalsIgnoreCase(m.getStatus())) // Cocokkan status mobil tanpa sensitif huruf besar/kecil
                .filter(m -> kataBersih == null // Lolos jika kata kunci pencarian kosong
                        || (m.getPlatNomor() != null
                                && m.getPlatNomor().toLowerCase().contains(kataBersih.toLowerCase()))) // Cocokkan substring plat nomor
                .toList(); // Mengumpulkan hasil filter menjadi List
    }

    public Mobil ambilBerdasarkanId(Integer idMobil) {
        return mobilRepository.findById(idMobil) // Mencari unit mobil berdasarkan ID
                .orElseThrow(() -> new IllegalArgumentException("Data mobil tidak ditemukan.")); // Error jika ID tidak ada
    }

    public long hitung(String status) {
        if (status == null || status.isBlank()) {
            return 0L; // Mengembalikan 0 jika status tidak valid/kosong
        }
        return mobilRepository.countByStatus(status.trim()); // Menghitung jumlah mobil berdasarkan status di database
    }

    @Transactional // Membuka transaksi tulis untuk menyimpan unit mobil baru
    public void simpanBaru(String platNomor,
                           String merk,
                           String modelMobil,
                           Integer tahun,
                           String status,
                           Integer idJenis,
                           Integer idCabang) {
        String platBersih = wajibDiisi(platNomor, "Plat nomor wajib diisi.").toUpperCase(); // Menormalkan plat nomor menjadi huruf kapital
        String merkBersih = wajibDiisi(merk, "Merk mobil wajib diisi."); // Validasi merk wajib diisi
        String modelBersih = wajibDiisi(modelMobil, "Model mobil wajib diisi."); // Validasi model wajib diisi
        Integer tahunBersih = validasiTahun(tahun); // Validasi tahun pembuatan jika diisi
        String statusBersih = validasiStatus(status); // Validasi status unit mobil

        if (mobilRepository.existsByPlatNomorIgnoreCase(platBersih)) { // Mencegah duplikasi plat nomor
            throw new IllegalArgumentException("Plat nomor sudah terdaftar.");
        }

        JenisMobil jenisMobil = ambilJenisMobil(idJenis); // Mengambil entitas JenisMobil tujuan
        Cabang cabang = ambilCabang(idCabang); // Mengambil entitas Cabang tujuan

        Mobil mobil = new Mobil(); // Membuat objek entitas Mobil baru
        mobil.setPlatNomor(platBersih); // Mengisi plat nomor
        mobil.setMerk(merkBersih); // Mengisi merk mobil
        mobil.setModel(modelBersih); // Mengisi model mobil
        mobil.setTahun(tahunBersih); // Mengisi tahun pembuatan
        mobil.setStatus(statusBersih); // Mengisi status mobil
        mobil.setJenisMobil(jenisMobil); // Menghubungkan ke jenis mobil terpilih
        mobil.setCabang(cabang); // Menempatkan mobil ke cabang terpilih

        mobilRepository.save(mobil); // Menyimpan unit mobil baru ke database
    }

    @Transactional // Membuka transaksi tulis untuk memperbarui data unit mobil
    public void perbarui(Integer idMobil,
                         String platNomor,
                         String merk,
                         String modelMobil,
                         Integer tahun,
                         String status,
                         Integer idJenis,
                         Integer idCabang) {
        String platBersih = wajibDiisi(platNomor, "Plat nomor wajib diisi.").toUpperCase(); // Menormalkan plat nomor
        String merkBersih = wajibDiisi(merk, "Merk mobil wajib diisi."); // Validasi merk wajib diisi
        String modelBersih = wajibDiisi(modelMobil, "Model mobil wajib diisi."); // Validasi model wajib diisi
        Integer tahunBersih = validasiTahun(tahun); // Validasi tahun pembuatan jika diisi
        String statusBersih = validasiStatus(status); // Validasi status unit mobil

        if (mobilRepository.existsByPlatNomorIgnoreCaseAndIdMobilNot(platBersih, idMobil)) { // Mengecek bentrok plat nomor pada unit lain
            throw new IllegalArgumentException("Plat nomor sudah digunakan oleh unit mobil lain.");
        }

        Mobil mobil = ambilBerdasarkanId(idMobil); // Mengambil data unit mobil yang akan diperbarui
        JenisMobil jenisMobil = ambilJenisMobil(idJenis); // Mengambil jenis mobil terpilih
        Cabang cabang = ambilCabang(idCabang); // Mengambil cabang tujuan (mendukung pemindahan cabang)

        mobil.setPlatNomor(platBersih); // Memperbarui plat nomor
        mobil.setMerk(merkBersih); // Memperbarui merk mobil
        mobil.setModel(modelBersih); // Memperbarui model mobil
        mobil.setTahun(tahunBersih); // Memperbarui tahun pembuatan
        mobil.setStatus(statusBersih); // Memperbarui status mobil
        mobil.setJenisMobil(jenisMobil); // Memperbarui relasi jenis mobil
        mobil.setCabang(cabang); // Memperbarui relasi cabang

        mobilRepository.save(mobil); // Menyimpan perubahan unit mobil ke database
    }

    @Transactional // Membuka transaksi tulis untuk menghapus unit mobil
    public void hapus(Integer idMobil) {
        Mobil mobil = ambilBerdasarkanId(idMobil); // Memastikan unit mobil ada sebelum dihapus

        try {
            mobilRepository.delete(mobil); // Menghapus data unit mobil
            mobilRepository.flush(); // Memaksa eksekusi SQL delete sebelum commit
        } catch (DataIntegrityViolationException ex) { // Ditangkap jika unit mobil masih dipakai di transaksi
            throw new IllegalArgumentException(
                    "Mobil tidak dapat dihapus karena masih tercatat pada data transaksi.");
        }
    }

    private JenisMobil ambilJenisMobil(Integer idJenis) {
        if (idJenis == null) {
            throw new IllegalArgumentException("Jenis mobil wajib dipilih."); // Memastikan jenis mobil dipilih
        }
        return jenisMobilRepository.findById(idJenis) // Mencari jenis mobil berdasarkan ID
                .orElseThrow(() -> new IllegalArgumentException("Jenis mobil tidak ditemukan.")); // Error jika ID jenis tidak ada
    }

    private Cabang ambilCabang(Integer idCabang) {
        if (idCabang == null) {
            throw new IllegalArgumentException("Cabang wajib dipilih."); // Memastikan cabang penempatan dipilih
        }
        return cabangRepository.findById(idCabang) // Mencari cabang berdasarkan ID
                .orElseThrow(() -> new IllegalArgumentException("Cabang tidak ditemukan.")); // Error jika ID cabang tidak ada
    }

    private String wajibDiisi(String nilai, String pesanError) {
        if (nilai == null || nilai.trim().isEmpty()) { // Mengecek null atau string kosong
            throw new IllegalArgumentException(pesanError);
        }
        return nilai.trim(); // Mengembalikan teks yang sudah di-trim
    }

    private Integer validasiTahun(Integer tahun) {
        if (tahun == null) {
            return null; // Mengizinkan tahun kosong karena opsional di entitas Mobil
        }
        if (tahun < 1980 || tahun > 2030) { // Membatasi rentang tahun kendaraan yang wajar
            throw new IllegalArgumentException("Tahun mobil harus berada di antara 1980 dan 2030.");
        }
        return tahun; // Mengembalikan tahun valid
    }

    private String validasiStatus(String status) {
        String bersih = normalisasiInput(status); // Membersihkan spasi pada status
        if (bersih == null) {
            return "TERSEDIA"; // Default status jika tidak dikirim
        }
        String upper = bersih.toUpperCase(); // Menyamakan format huruf besar
        if (!STATUS_VALID.contains(upper)) { // Memastikan status sesuai nilai yang diizinkan
            throw new IllegalArgumentException("Status mobil tidak valid.");
        }
        return upper; // Mengembalikan status valid
    }

    private String normalisasiInput(String nilai) {
        if (nilai == null) {
            return null; // Mengembalikan null jika parameter memang null
        }
        String hasil = nilai.trim(); // Menghapus spasi di awal dan akhir teks
        return hasil.isEmpty() ? null : hasil; // Mengubah string kosong menjadi null agar filter diabaikan
    }
}