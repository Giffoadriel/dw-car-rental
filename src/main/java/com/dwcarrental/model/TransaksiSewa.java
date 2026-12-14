package com.dwcarrental.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "transaksi_sewa")
public class TransaksiSewa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_transaksi")
    private Integer idTransaksi;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_member", nullable = false)
    private Member member;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_mobil", nullable = false)
    private Mobil mobil;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_pegawai", nullable = false)
    private Pegawai pegawai;

    @Column(name = "tgl_pinjam", nullable = false)
    private LocalDateTime tglPinjam;

    @Column(name = "tgl_rencana_kembali", nullable = false)
    private LocalDateTime tglRencanaKembali;

    @Column(name = "tgl_kembali_aktual")
    private LocalDateTime tglKembaliAktual;

    @Column(name = "total_sewa", precision = 12, scale = 2, nullable = false)
    private BigDecimal totalSewa = BigDecimal.ZERO;

    @Column(name = "denda", precision = 12, scale = 2, nullable = false)
    private BigDecimal denda = BigDecimal.ZERO;

    @Column(name = "metode_pembayaran", length = 20)
    private String metodePembayaran;

    @Column(name = "nama_member_snapshot", length = 100)
    private String namaMemberSnapshot;

    @Column(name = "status_pembayaran", length = 20, nullable = false)
    private String statusPembayaran = "BELUM_BAYAR";

    @Column(name = "tgl_bayar")
    private LocalDateTime tglBayar;

    @Column(name = "status", length = 20, nullable = false)
    private String status = "BERJALAN";

    public Integer getIdTransaksi() {
        return idTransaksi;
    }

    public Member getMember() {
        return member;
    }

    public void setMember(Member member) {
        this.member = member;
    }

    public Mobil getMobil() {
        return mobil;
    }

    public void setMobil(Mobil mobil) {
        this.mobil = mobil;
    }

    public Pegawai getPegawai() {
        return pegawai;
    }

    public void setPegawai(Pegawai pegawai) {
        this.pegawai = pegawai;
    }

    public LocalDateTime getTglPinjam() {
        return tglPinjam;
    }

    public void setTglPinjam(LocalDateTime tglPinjam) {
        this.tglPinjam = tglPinjam;
    }

    public LocalDateTime getTglRencanaKembali() {
        return tglRencanaKembali;
    }

    public void setTglRencanaKembali(LocalDateTime tglRencanaKembali) {
        this.tglRencanaKembali = tglRencanaKembali;
    }

    public LocalDateTime getTglKembaliAktual() {
        return tglKembaliAktual;
    }

    public void setTglKembaliAktual(LocalDateTime tglKembaliAktual) {
        this.tglKembaliAktual = tglKembaliAktual;
    }

    public BigDecimal getTotalSewa() {
        return totalSewa;
    }

    public void setTotalSewa(BigDecimal totalSewa) {
        this.totalSewa = totalSewa;
    }

    public BigDecimal getDenda() {
        return denda;
    }

    public void setDenda(BigDecimal denda) {
        this.denda = denda;
    }

    public String getMetodePembayaran() {
        return metodePembayaran;
    }

    public void setMetodePembayaran(String metodePembayaran) {
        this.metodePembayaran = metodePembayaran;
    }

    public void setStatusPembayaran(String statusPembayaran) {
        this.statusPembayaran = statusPembayaran;
    }

    public String getStatusPembayaran() {
        return statusPembayaran;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNamaMemberSnapshot() {
        return namaMemberSnapshot;
    }

    public void setNamaMemberSnapshot(String namaMemberSnapshot) {
        this.namaMemberSnapshot = namaMemberSnapshot;
    }
}
