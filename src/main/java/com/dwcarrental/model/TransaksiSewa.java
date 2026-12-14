package com.dwcarrental.model;

import java.math.BigDecimal; // Mengimpor anotasi pemetaan kolom
import java.time.LocalDateTime; // Menandai class sebagai entitas JPA

import jakarta.persistence.Column; // Mengatur strategi fetch relasi
import jakarta.persistence.Entity; // Mengatur strategi auto-increment primary key
import jakarta.persistence.FetchType; // Mengimpor jenis strategi generasi ID
import jakarta.persistence.GeneratedValue; // Menandai primary key entitas
import jakarta.persistence.GenerationType; // Mengatur kolom foreign key
import jakarta.persistence.Id; // Menandai relasi many-to-one
import jakarta.persistence.JoinColumn; // Menentukan nama tabel di database
import jakarta.persistence.ManyToOne; // Mengimpor BigDecimal untuk nilai uang/biaya
import jakarta.persistence.Table; // Mengimpor LocalDateTime untuk waktu sewa dan kembali

@Entity // Mendaftarkan TransaksiSewa sebagai entitas JPA
@Table(name = "transaksi_sewa") // Memetakan entitas ke tabel transaksi_sewa
public class TransaksiSewa {

    @Id // Primary key tabel transaksi_sewa
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-increment oleh database
    @Column(name = "id_transaksi") // Kolom id_transaksi
    private Integer idTransaksi;

    @ManyToOne(fetch = FetchType.LAZY) // Relasi opsional agar riwayat transaksi tetap ada jika member dihapus
    @JoinColumn(name = "id_member", nullable = true) // Mengizinkan id_member bernilai NULL saat member dihapus
    private Member member;

    @Column(name = "nama_member_snapshot", length = 100) // Menyimpan salinan nama member saat transaksi dibuat
    private String namaMemberSnapshot;

    @ManyToOne(fetch = FetchType.LAZY) // Relasi ke entitas Mobil
    @JoinColumn(name = "id_mobil", nullable = false) // Kolom foreign key id_mobil
    private Mobil mobil;

    @ManyToOne(fetch = FetchType.LAZY) // Relasi ke entitas Pegawai yang memproses transaksi
    @JoinColumn(name = "id_pegawai", nullable = false) // Kolom foreign key id_pegawai
    private Pegawai pegawai;

    @Column(name = "tgl_pinjam", nullable = false) // Waktu mulai peminjaman
    private LocalDateTime tglPinjam;

    @Column(name = "tgl_rencana_kembali", nullable = false) // Batas waktu rencana kembali
    private LocalDateTime tglRencanaKembali;

    @Column(name = "tgl_kembali_aktual") // Waktu pengembalian aktual (terisi saat dikembalikan)
    private LocalDateTime tglKembaliAktual;

    @Column(name = "total_sewa", precision = 12, scale = 2, nullable = false) // Total biaya sewa
    private BigDecimal totalSewa;

    @Column(name = "denda", precision = 12, scale = 2, nullable = false) // Nominal denda keterlambatan
    private BigDecimal denda;

    @Column(name = "status", length = 20, nullable = false) // Status transaksi (BERJALAN / SELESAI)
    private String status;

    @Column(name = "metode_pembayaran", length = 20) // Metode pembayaran (CASH / TRANSFER)
    private String metodePembayaran;

    @Column(name = "status_pembayaran", length = 20) // menyimpan status pembayaran transaksi
    private String statusPembayaran;

    @Column(name = "tgl_bayar")
    private LocalDateTime tglBayar;

    public Integer getIdTransaksi() {
        return idTransaksi; // Mengambil ID transaksi
    }

    public Member getMember() {
        return member; // Mengambil objek Member (bisa null jika member sudah dihapus)
    }

    public void setMember(Member member) {
        this.member = member; // Mengatur objek Member
    }

    public String getNamaMemberSnapshot() {
        return namaMemberSnapshot; // Mengambil snapshot nama member
    }

    public void setNamaMemberSnapshot(String namaMemberSnapshot) {
        this.namaMemberSnapshot = namaMemberSnapshot; // Menyimpan snapshot nama member
    }

    public Mobil getMobil() {
        return mobil; // Mengambil objek Mobil
    }

    public void setMobil(Mobil mobil) {
        this.mobil = mobil; // Mengatur objek Mobil
    }

    public Pegawai getPegawai() {
        return pegawai; // Mengambil objek Pegawai
    }

    public void setPegawai(Pegawai pegawai) {
        this.pegawai = pegawai; // Mengatur objek Pegawai
    }

    public LocalDateTime getTglPinjam() {
        return tglPinjam; // Mengambil tanggal & waktu pinjam
    }

    public void setTglPinjam(LocalDateTime tglPinjam) {
        this.tglPinjam = tglPinjam; // Mengatur tanggal & waktu pinjam
    }

    public LocalDateTime getTglRencanaKembali() {
        return tglRencanaKembali; // Mengambil tanggal & waktu rencana kembali
    }

    public void setTglRencanaKembali(LocalDateTime tglRencanaKembali) {
        this.tglRencanaKembali = tglRencanaKembali; // Mengatur tanggal & waktu rencana kembali
    }

    public LocalDateTime getTglKembaliAktual() {
        return tglKembaliAktual; // Mengambil tanggal & waktu kembali aktual
    }

    public void setTglKembaliAktual(LocalDateTime tglKembaliAktual) {
        this.tglKembaliAktual = tglKembaliAktual; // Mengatur tanggal & waktu kembali aktual
    }

    public BigDecimal getTotalSewa() {
        return totalSewa; // Mengambil total biaya sewa
    }

    public void setTotalSewa(BigDecimal totalSewa) {
        this.totalSewa = totalSewa; // Mengatur total biaya sewa
    }

    public BigDecimal getDenda() {
        return denda; // Mengambil nominal denda
    }

    public void setDenda(BigDecimal denda) {
        this.denda = denda; // Mengatur nominal denda
    }

    public String getStatus() {
        return status; // Mengambil status transaksi
    }

    public void setStatus(String status) {
        this.status = status; // Mengatur status transaksi
    }

    //mengambil status pembayaran
    public String getStatusPembayaran() {
        return statusPembayaran;
    }

    //mengatur status pembayaran
    public void setStatusPembayaran(String statusPembayaran) {
        this.statusPembayaran = statusPembayaran;
    }

    //mengambil tanggal pembayaran
    public LocalDateTime getTglBayar() {
        return tglBayar;
    }

    //mengatur tanggal pembayaran
    public void setTglBayar(LocalDateTime tglBayar) {
        this.tglBayar = tglBayar;
    }

    public String getMetodePembayaran() {
        return metodePembayaran; // Mengambil metode pembayaran
    }

    public void setMetodePembayaran(String metodePembayaran) {
        this.metodePembayaran = metodePembayaran; // Mengatur metode pembayaran
    }
}