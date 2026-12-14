package com.dwcarrental.model;

import jakarta.persistence.Column; // Mengimpor anotasi pemetaan kolom JPA
import jakarta.persistence.Entity; // Mengimpor anotasi entitas JPA
import jakarta.persistence.GeneratedValue; // Mengimpor strategi generasi primary key
import jakarta.persistence.GenerationType; // Mengimpor tipe strategi generasi ID
import jakarta.persistence.Id; // Mengimpor anotasi primary key
import jakarta.persistence.Table; // Mengimpor anotasi nama tabel
import java.math.BigDecimal; // Mengimpor BigDecimal untuk nilai tarif presisi

@Entity // Menandai kelas sebagai entitas JPA
@Table(name = "jenis_mobil") // Memetakan kelas ke tabel jenis_mobil di PostgreSQL
public class JenisMobil {

    @Id // Menandai idJenis sebagai primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Mengikuti IDENTITY/serial di database
    @Column(name = "id_jenis") // Memetakan ke kolom id_jenis
    private Integer idJenis; // Menyimpan ID unik jenis mobil

    @Column(name = "nama_jenis", length = 50, nullable = false, unique = true) // Memetakan ke kolom nama_jenis
    private String namaJenis; // Menyimpan nama jenis mobil (misalnya MPV, City Car, SUV)

    @Column(name = "kapasitas", nullable = false) // Memetakan ke kolom kapasitas
    private Integer kapasitas; // Menyimpan kapasitas penumpang mobil

    @Column(name = "tarif_sewa_per_hari", precision = 12, scale = 2, nullable = false) // Memetakan ke tarif_sewa_per_hari
    private BigDecimal tarifSewaPerHari; // Menyimpan tarif sewa harian

    @Column(name = "tarif_denda_per_hari", precision = 12, scale = 2, nullable = false) // Memetakan ke tarif_denda_per_hari
    private BigDecimal tarifDendaPerHari; // Menyimpan tarif denda keterlambatan per hari

    public Integer getIdJenis() {
        return idJenis; // Mengembalikan ID jenis mobil
    }

    public void setIdJenis(Integer idJenis) {
        this.idJenis = idJenis; // Mengatur ID jenis mobil
    }

    public String getNamaJenis() {
        return namaJenis; // Mengembalikan nama jenis mobil
    }

    public void setNamaJenis(String namaJenis) {
        this.namaJenis = namaJenis; // Mengatur nama jenis mobil
    }

    public Integer getKapasitas() {
        return kapasitas; // Mengembalikan kapasitas penumpang
    }

    public void setKapasitas(Integer kapasitas) {
        this.kapasitas = kapasitas; // Mengatur kapasitas penumpang
    }

    public BigDecimal getTarifSewaPerHari() {
        return tarifSewaPerHari; // Mengembalikan tarif sewa per hari
    }

    public void setTarifSewaPerHari(BigDecimal tarifSewaPerHari) {
        this.tarifSewaPerHari = tarifSewaPerHari; // Mengatur tarif sewa per hari
    }

    public BigDecimal getTarifDendaPerHari() {
        return tarifDendaPerHari; // Mengembalikan tarif denda per hari
    }

    public void setTarifDendaPerHari(BigDecimal tarifDendaPerHari) {
        this.tarifDendaPerHari = tarifDendaPerHari; // Mengatur tarif denda per hari
    }
}