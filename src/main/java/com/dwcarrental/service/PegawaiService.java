package com.dwcarrental.service;

import com.dwcarrental.model.Cabang; // Mengimpor entitas Cabang
import com.dwcarrental.model.Pegawai; // Mengimpor entitas Pegawai
import com.dwcarrental.repository.CabangRepository; // Mengimpor CabangRepository
import com.dwcarrental.repository.PegawaiRepository; // Mengimpor PegawaiRepository
import java.util.List; // Mengimpor List untuk daftar pegawai
import java.util.Set; // Mengimpor Set untuk daftar peran valid
import org.springframework.dao.DataIntegrityViolationException; // Mengimpor exception pelanggaran foreign key saat hapus
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; // Mengimpor encoder BCrypt untuk hashing password
import org.springframework.stereotype.Service; // Menandai kelas sebagai Spring Service
import org.springframework.transaction.annotation.Transactional; // Mengelola transaksi database

@Service // Mendaftarkan PegawaiService sebagai bean Spring
@Transactional(readOnly = true) // Membaca data secara read-only secara default
public class PegawaiService {

    private static final Set<String> ROLE_VALID = Set.of("ADMIN", "PETUGAS"); // Daftar peran pegawai yang diperbolehkan

    private final PegawaiRepository pegawaiRepository; // Repository akses data tabel pegawai
    private final CabangRepository cabangRepository; // Repository akses data tabel cabang
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder(); // Encoder untuk meng-hash password pegawai

    public PegawaiService(PegawaiRepository pegawaiRepository, CabangRepository cabangRepository) {
        this.pegawaiRepository = pegawaiRepository; // Menyuntikkan PegawaiRepository via constructor
        this.cabangRepository = cabangRepository; // Menyuntikkan CabangRepository via constructor
    }

    public List<Pegawai> ambilSemua() {
        return pegawaiRepository.findAllByOrderByIdPegawaiAsc(); // Mengambil semua data pegawai terurut berdasarkan ID
    }

    public Pegawai ambilBerdasarkanId(Integer idPegawai) {
        return pegawaiRepository.findById(idPegawai) // Mencari pegawai berdasarkan ID
                .orElseThrow(() -> new IllegalArgumentException("Data pegawai tidak ditemukan.")); // Error jika ID tidak ada
    }

    @Transactional // Membuka transaksi tulis untuk menambah pegawai baru
    public void simpanBaru(String nama,
                           String username,
                           String password,
                           String role,
                           Integer idCabang) {
        String namaBersih = wajibDiisi(nama, "Nama pegawai wajib diisi."); // Validasi nama pegawai wajib diisi
        String usernameBersih = wajibDiisi(username, "Username wajib diisi."); // Validasi username wajib diisi
        String passwordBersih = wajibDiisi(password, "Password wajib diisi untuk pegawai baru."); // Validasi password wajib diisi saat tambah baru
        String roleBersih = validasiRole(role); // Validasi peran ADMIN atau PETUGAS

        if (pegawaiRepository.existsByUsernameIgnoreCase(usernameBersih)) { // Mencegah username duplikat
            throw new IllegalArgumentException("Username sudah digunakan oleh pegawai lain.");
        }

        Cabang cabang = ambilCabang(idCabang); // Mengambil entitas cabang penempatan

        Pegawai pegawai = new Pegawai(); // Membuat objek entitas Pegawai baru
        pegawai.setNama(namaBersih); // Mengisi nama pegawai
        pegawai.setUsername(usernameBersih); // Mengisi username login
        pegawai.setPasswordHash(passwordEncoder.encode(passwordBersih)); // Menyimpan hash BCrypt password (sesuaikan nama setter entitas jika berbeda, mis. setPassword)
        pegawai.setRole(roleBersih); // Mengisi peran pegawai
        pegawai.setCabang(cabang); // Mengatur penempatan cabang pegawai

        pegawaiRepository.save(pegawai); // Menyimpan data pegawai baru ke database
    }

    @Transactional // Membuka transaksi tulis untuk memperbarui data pegawai
    public void perbarui(Integer idPegawai,
                         String nama,
                         String username,
                         String passwordBaru,
                         String role,
                         Integer idCabang) {
        String namaBersih = wajibDiisi(nama, "Nama pegawai wajib diisi."); // Validasi nama pegawai wajib diisi
        String usernameBersih = wajibDiisi(username, "Username wajib diisi."); // Validasi username wajib diisi
        String roleBersih = validasiRole(role); // Validasi peran ADMIN atau PETUGAS

        if (pegawaiRepository.existsByUsernameIgnoreCaseAndIdPegawaiNot(usernameBersih, idPegawai)) { // Mencegah bentrok username pada pegawai lain
            throw new IllegalArgumentException("Username sudah digunakan oleh pegawai lain.");
        }

        Pegawai pegawai = ambilBerdasarkanId(idPegawai); // Mengambil data pegawai yang akan diperbarui
        Cabang cabang = ambilCabang(idCabang); // Mengambil cabang penempatan baru/saat ini

        pegawai.setNama(namaBersih); // Memperbarui nama pegawai
        pegawai.setUsername(usernameBersih); // Memperbarui username pegawai
        pegawai.setRole(roleBersih); // Memperbarui peran pegawai
        pegawai.setCabang(cabang); // Memperbarui penempatan cabang pegawai

        if (passwordBaru != null && !passwordBaru.trim().isEmpty()) { // Hanya mengubah password jika field password baru diisi
            pegawai.setPasswordHash(passwordEncoder.encode(passwordBaru.trim())); // Meng-hash password baru dengan BCrypt
        }

        pegawaiRepository.save(pegawai); // Menyimpan perubahan data pegawai ke database
    }

    @Transactional // Membuka transaksi tulis untuk menghapus data pegawai
    public void hapus(Integer idPegawai, Integer idPegawaiAktif) {
        if (idPegawaiAktif != null && idPegawaiAktif.equals(idPegawai)) { // Mencegah admin menghapus akun yang sedang dipakai login
            throw new IllegalArgumentException("Akun yang sedang aktif digunakan tidak dapat dihapus.");
        }

        Pegawai pegawai = ambilBerdasarkanId(idPegawai); // Memastikan data pegawai ada sebelum dihapus

        try {
            pegawaiRepository.delete(pegawai); // Menghapus data pegawai
            pegawaiRepository.flush(); // Memaksa eksekusi SQL delete sebelum commit
        } catch (DataIntegrityViolationException ex) { // Ditangkap jika pegawai masih tercatat pada transaksi/data lain
            throw new IllegalArgumentException(
                    "Pegawai tidak dapat dihapus karena masih terkait dengan data transaksi.");
        }
    }

    private Cabang ambilCabang(Integer idCabang) {
        if (idCabang == null) {
            throw new IllegalArgumentException("Penempatan cabang wajib dipilih."); // Memastikan cabang penempatan dipilih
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

    private String validasiRole(String role) {
        if (role == null || role.trim().isEmpty()) { // Mengecek peran kosong
            throw new IllegalArgumentException("Peran pegawai wajib dipilih.");
        }
        String upper = role.trim().toUpperCase(); // Menyamakan format peran menjadi huruf kapital
        if (!ROLE_VALID.contains(upper)) { // Memastikan peran hanya ADMIN atau PETUGAS
            throw new IllegalArgumentException("Peran pegawai tidak valid.");
        }
        return upper; // Mengembalikan peran valid
    }
}