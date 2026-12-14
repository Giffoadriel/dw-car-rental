package com.dwcarrental.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "kondisi_mobil")
public class KondisiMobil {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_kondisi")
    private Integer idKondisi;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_transaksi", nullable = false)
    private TransaksiSewa transaksi;

    @Column(name = "tipe_catatan", length = 10, nullable = false)
    private String tipeCatatan;

    @Column(name = "deskripsi", length = 255, nullable = false)
    private String deskripsi;

    @Column(name = "path_foto", length = 255, nullable = false)
    private String pathFoto;

    @Column(name = "waktu_catat", nullable = false)
    private LocalDateTime waktuCatat;

    public Integer getIdKondisi() {
        return idKondisi;
    }

    public TransaksiSewa getTransaksi() {
        return transaksi;
    }

    public void setTransaksi(TransaksiSewa transaksi) {
        this.transaksi = transaksi;
    }

    public String getTipeCatatan() {
        return tipeCatatan;
    }

    public void setTipeCatatan(String tipeCatatan) {
        this.tipeCatatan = tipeCatatan;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public String getPathFoto() {
        return pathFoto;
    }

    public void setPathFoto(String pathFoto) {
        this.pathFoto = pathFoto;
    }

    public LocalDateTime getWaktuCatat() {
        return waktuCatat;
    }

    public void setWaktuCatat(LocalDateTime waktuCatat) {
        this.waktuCatat = waktuCatat;
    }
}
