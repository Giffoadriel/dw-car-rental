package com.dwcarrental.service;

import com.dwcarrental.model.Member; // Mengimpor entitas Member
import com.dwcarrental.model.Mobil; // Mengimpor entitas Mobil
import com.dwcarrental.model.Pegawai; // Mengimpor entitas Pegawai
import com.dwcarrental.model.TransaksiSewa; // Mengimpor entitas TransaksiSewa
import com.dwcarrental.repository.MemberRepository; // Mengimpor MemberRepository
import com.dwcarrental.repository.MobilRepository; // Mengimpor MobilRepository
import com.dwcarrental.repository.PegawaiRepository; // Mengimpor PegawaiRepository
import com.dwcarrental.repository.TransaksiRepository; // Mengimpor TransaksiRepository
import java.math.BigDecimal; // Mengimpor BigDecimal untuk perhitungan biaya & denda
import java.time.Duration; // Mengimpor Duration untuk selisih waktu
import java.time.LocalDateTime; // Mengimpor LocalDateTime untuk waktu sewa & pengembalian
import java.util.List; // Mengimpor List untuk hasil query
import org.springframework.stereotype.Service; // Menandai class sebagai Spring Service
import org.springframework.transaction.annotation.Transactional; // Mengelola transaksi database

@Service // Mendaftarkan TransaksiService sebagai bean Spring
@Transactional(readOnly = true) // Membaca data secara read-only secara default
public class TransaksiService {

    private static final BigDecimal TARIF_DENDA_PER_HARI = new BigDecimal("100000.00"); // Tarif denda cadangan per hari

    private final TransaksiRepository transaksiRepository; // Repository transaksi sewa
    private final MemberRepository memberRepository; // Repository member
    private final MobilRepository mobilRepository; // Repository mobil
    private final PegawaiRepository pegawaiRepository; // Repository pegawai

    public TransaksiService(TransaksiRepository transaksiRepository,
                            MemberRepository memberRepository,
                            MobilRepository mobilRepository,
                            PegawaiRepository pegawaiRepository) {
        this.transaksiRepository = transaksiRepository; // Menyuntikkan TransaksiRepository
        this.memberRepository = memberRepository; // Menyuntikkan MemberRepository
        this.mobilRepository = mobilRepository; // Menyuntikkan MobilRepository
        this.pegawaiRepository = pegawaiRepository; // Menyuntikkan PegawaiRepository
    }

    public List<TransaksiSewa> ambilSemua() {
        return transaksiRepository.ambilSemuaDenganRelasi(); // Mengambil seluruh transaksi beserta relasinya
    }

    public List<Member> ambilSemuaMember() {
        return memberRepository.findAll(); // Mengambil daftar member untuk form peminjaman
    }

    public List<Mobil> ambilMobilTersedia() {
        return mobilRepository.cariDenganFilter(null, null, "TERSEDIA"); // Mengambil mobil berstatus TERSEDIA beserta jenis & cabangnya
    }

    @Transactional // Membuka transaksi tulis saat membuat peminjaman baru
    public TransaksiSewa buatTransaksi(Integer idMember,
                                       Integer idMobil,
                                       Integer idPegawai,
                                       LocalDateTime tglPinjam,
                                       LocalDateTime tglRencanaKembali) {
        if (idMember == null) { // Validasi member harus dipilih
            throw new IllegalArgumentException("Member wajib dipilih.");
        }
        if (idMobil == null) { // Validasi mobil harus dipilih
            throw new IllegalArgumentException("Mobil wajib dipilih.");
        }
        if (idPegawai == null) { // Validasi sesi pegawai aktif
            throw new IllegalArgumentException("Sesi pegawai tidak ditemukan.");
        }
        if (tglPinjam == null || tglRencanaKembali == null) { // Validasi tanggal pinjam dan rencana kembali
            throw new IllegalArgumentException("Tanggal pinjam dan rencana kembali wajib diisi.");
        }
        if (!tglRencanaKembali.isAfter(tglPinjam)) { // Memastikan waktu rencana kembali setelah waktu pinjam
            throw new IllegalArgumentException("Tanggal rencana kembali harus lebih akhir dari tanggal pinjam.");
        }

        Member member = memberRepository.findById(idMember) // Mencari entitas member
                .orElseThrow(() -> new IllegalArgumentException("Data member tidak ditemukan."));
        Mobil mobil = mobilRepository.findById(idMobil) // Mencari entitas mobil
                .orElseThrow(() -> new IllegalArgumentException("Data mobil tidak ditemukan."));
        Pegawai pegawai = pegawaiRepository.findById(idPegawai) // Mencari entitas pegawai
                .orElseThrow(() -> new IllegalArgumentException("Data pegawai tidak ditemukan."));

        if (!"TERSEDIA".equalsIgnoreCase(mobil.getStatus())) { // Memastikan status mobil tersedia
            throw new IllegalArgumentException("Mobil tidak tersedia untuk disewakan.");
        }

        long bentrok = transaksiRepository.hitungJadwalBentrok(idMobil, tglPinjam, tglRencanaKembali); // Mengecek bentrok jadwal sewa
        if (bentrok > 0) {
            throw new IllegalArgumentException("Jadwal sewa bentrok dengan transaksi berjalan pada mobil tersebut.");
        }

        long hariSewa = hitungHariPembulatanAtas(tglPinjam, tglRencanaKembali); // Menghitung jumlah hari sewa (pembulatan ke atas)
        BigDecimal tarifPerHari = mobil.getJenisMobil().getTarifSewaPerHari(); // Mengambil tarif sewa harian dari JenisMobil
        BigDecimal totalSewa = tarifPerHari.multiply(BigDecimal.valueOf(hariSewa)); // Menghitung total biaya sewa

        TransaksiSewa transaksi = new TransaksiSewa(); // Membuat objek transaksi baru
        transaksi.setMember(member); // Mengaitkan ke member
        transaksi.setNamaMemberSnapshot(member.getNama()); // Menyimpan snapshot nama member agar riwayat tetap jelas jika member dihapus
        transaksi.setMobil(mobil); // Mengaitkan ke mobil
        transaksi.setPegawai(pegawai); // Mengaitkan ke pegawai pemroses
        transaksi.setTglPinjam(tglPinjam); // Mengatur waktu pinjam
        transaksi.setTglRencanaKembali(tglRencanaKembali); // Mengatur waktu rencana kembali
        transaksi.setTotalSewa(totalSewa); // Mengatur total biaya sewa
        transaksi.setDenda(BigDecimal.ZERO); // Mengatur denda awal 0.00
        transaksi.setStatus("BERJALAN"); // Menetapkan status transaksi aktif

        mobil.setStatus("DISEWA"); // Mengubah status mobil menjadi DISEWA
        mobilRepository.save(mobil); // Menyimpan perubahan status mobil

        return transaksiRepository.save(transaksi); // Menyimpan transaksi baru ke database
    }

    @Transactional // Membuka transaksi tulis saat memproses pengembalian mobil
    public TransaksiSewa kembalikanMobil(Integer idTransaksi,
                                         LocalDateTime tglKembaliAktual,
                                         String metodePembayaran,
                                         Integer idPegawai) { // Menerima 4 argumen sesuai pemanggilan di TransaksiController
        TransaksiSewa transaksi = transaksiRepository.findById(idTransaksi) // Mencari transaksi berdasarkan ID
                .orElseThrow(() -> new IllegalArgumentException("Transaksi tidak ditemukan."));

        if (!"BERJALAN".equalsIgnoreCase(transaksi.getStatus())) { // Memastikan transaksi masih berjalan
            throw new IllegalArgumentException("Transaksi sudah selesai diproses.");
        }

        LocalDateTime waktuKembali = (tglKembaliAktual != null) ? tglKembaliAktual : LocalDateTime.now(); // Menggunakan waktu input atau waktu saat ini
        if (waktuKembali.isBefore(transaksi.getTglPinjam())) { // Mencegah waktu kembali lebih awal dari waktu pinjam
            throw new IllegalArgumentException("Tanggal kembali aktual tidak boleh lebih awal dari tanggal pinjam.");
        }

        BigDecimal denda = BigDecimal.ZERO; // Inisialisasi denda 0.00
        if (waktuKembali.isAfter(transaksi.getTglRencanaKembali())) { // Menghitung denda jika terlambat melewati rencana kembali
            long hariTerlambat = hitungHariPembulatanAtas(transaksi.getTglRencanaKembali(), waktuKembali);
            BigDecimal tarifDenda = (transaksi.getMobil() != null
                    && transaksi.getMobil().getJenisMobil() != null
                    && transaksi.getMobil().getJenisMobil().getTarifDendaPerHari() != null)
                    ? transaksi.getMobil().getJenisMobil().getTarifDendaPerHari() // Memakai tarif denda dari jenis mobil bila tersedia
                    : TARIF_DENDA_PER_HARI; // Menggunakan tarif denda cadangan bila null
            denda = tarifDenda.multiply(BigDecimal.valueOf(hariTerlambat)); // Menghitung total denda keterlambatan
        }

        if (idPegawai != null) { // Memperbarui pegawai yang memproses pengembalian jika tersedia
            pegawaiRepository.findById(idPegawai).ifPresent(transaksi::setPegawai);
        }

        transaksi.setTglKembaliAktual(waktuKembali); // Menyimpan waktu kembali aktual
        transaksi.setDenda(denda); // Menyimpan nominal denda
        transaksi.setStatus("SELESAI"); // Mengubah status transaksi menjadi SELESAI
        if (metodePembayaran != null && !metodePembayaran.trim().isEmpty()) { // Menyimpan metode pembayaran jika dipilih
            transaksi.setMetodePembayaran(metodePembayaran.trim());
        }

        Mobil mobil = transaksi.getMobil(); // Mengambil mobil terkait transaksi
        mobil.setStatus("TERSEDIA"); // Mengembalikan status mobil menjadi TERSEDIA
        mobilRepository.save(mobil); // Menyimpan perubahan status mobil

        return transaksiRepository.save(transaksi); // Menyimpan perubahan transaksi
    }

    private long hitungHariPembulatanAtas(LocalDateTime mulai, LocalDateTime selesai) {
        Duration durasi = Duration.between(mulai, selesai); // Menghitung durasi selisih waktu
        long menit = durasi.toMinutes(); // Mengonversi durasi ke menit
        if (menit <= 0) {
            return 1L; // Minimal 1 hari
        }
        long menitPerHari = 24L * 60L; // Jumlah menit dalam 1 hari
        return (menit + menitPerHari - 1L) / menitPerHari; // Pembulatan ke atas per hari
    }
    
}