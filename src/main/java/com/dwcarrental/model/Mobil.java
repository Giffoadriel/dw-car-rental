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

@Entity
@Table(name = "mobil")
public class Mobil {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_mobil")
    private Integer idMobil; // Primary key tabel mobil

    @Column(name = "plat_nomor", length = 15, nullable = false, unique = true)
    private String platNomor; // Nomor polisi unik kendaraan

    @Column(name = "merk", length = 50, nullable = false)
    private String merk; // Merek pabrikan mobil

    @Column(name = "model", length = 50, nullable = false)
    private String model; // Seri atau model mobil

    @Column(name = "tahun")
    private Integer tahun; // Tahun pembuatan mobil (opsional)

    @Column(name = "status", length = 20, nullable = false)
    private String status = "TERSEDIA"; // Status ketersediaan: TERSEDIA, DISEWA, PERAWATAN

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_jenis", nullable = false)
    private JenisMobil jenisMobil; // Referensi jenis/kategori mobil

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cabang", nullable = false)
    private Cabang cabang; // Referensi cabang lokasi mobil

    public Integer getIdMobil() {
        return idMobil; // Mengembalikan ID mobil
    }

    public void setIdMobil(Integer idMobil) {
        this.idMobil = idMobil; // Mengatur ID mobil
    }

    public String getPlatNomor() {
        return platNomor; // Mengembalikan plat nomor
    }

    public void setPlatNomor(String platNomor) {
        this.platNomor = platNomor; // Mengatur plat nomor
    }

    public String getMerk() {
        return merk; // Mengembalikan merek mobil
    }

    public void setMerk(String merk) {
        this.merk = merk; // Mengatur merek mobil
    }

    public String getModel() {
        return model; // Mengembalikan model mobil
    }

    public void setModel(String model) {
        this.model = model; // Mengatur model mobil
    }

    public Integer getTahun() {
        return tahun; // Mengembalikan tahun mobil
    }

    public void setTahun(Integer tahun) {
        this.tahun = tahun; // Mengatur tahun mobil
    }

    public String getStatus() {
        return status; // Mengembalikan status mobil
    }

    public void setStatus(String status) {
        this.status = status; // Mengatur status mobil
    }

    public JenisMobil getJenisMobil() {
        return jenisMobil; // Mengembalikan objek jenis mobil
    }

    public void setJenisMobil(JenisMobil jenisMobil) {
        this.jenisMobil = jenisMobil; // Mengatur objek jenis mobil
    }

    public Cabang getCabang() {
        return cabang; // Mengembalikan objek cabang
    }

    public void setCabang(Cabang cabang) {
        this.cabang = cabang; // Mengatur objek cabang
    }
}