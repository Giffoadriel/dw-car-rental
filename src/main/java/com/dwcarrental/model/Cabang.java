package com.dwcarrental.model;

import jakarta.persistence.Column; // Mengimpor anotasi pemetaan kolom JPA
import jakarta.persistence.Entity; // Mengimpor anotasi entitas JPA
import jakarta.persistence.GeneratedValue; // Mengimpor strategi generasi primary key
import jakarta.persistence.GenerationType; // Mengimpor tipe strategi generasi ID
import jakarta.persistence.Id; // Mengimpor anotasi primary key
import jakarta.persistence.Table; // Mengimpor anotasi nama tabel

@Entity // Menandai kelas sebagai entitas JPA
@Table(name = "cabang") // Memetakan kelas ke tabel cabang di PostgreSQL
public class Cabang {

    @Id // Menandai idCabang sebagai primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Mengikuti IDENTITY/serial di database
    @Column(name = "id_cabang") // Memetakan ke kolom id_cabang
    private Integer idCabang; // Menyimpan ID unik cabang

    @Column(name = "nama_cabang", length = 100, nullable = false) // Memetakan ke kolom nama_cabang
    private String namaCabang; // Menyimpan nama cabang (misalnya Cabang Pusat)

    @Column(name = "alamat", length = 255, nullable = false) // Memetakan ke kolom alamat
    private String alamat; // Menyimpan alamat lengkap cabang

    @Column(name = "telepon", length = 20) // Memetakan ke kolom telepon (opsional di skema)
    private String telepon; // Menyimpan nomor telepon cabang

    public Integer getIdCabang() {
        return idCabang; // Mengembalikan ID cabang
    }

    public void setIdCabang(Integer idCabang) {
        this.idCabang = idCabang; // Mengatur ID cabang
    }

    public String getNamaCabang() {
        return namaCabang; // Mengembalikan nama cabang
    }

    public void setNamaCabang(String namaCabang) {
        this.namaCabang = namaCabang; // Mengatur nama cabang
    }

    public String getAlamat() {
        return alamat; // Mengembalikan alamat cabang
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat; // Mengatur alamat cabang
    }

    public String getTelepon() {
        return telepon; // Mengembalikan nomor telepon cabang
    }

    public void setTelepon(String telepon) {
        this.telepon = telepon; // Mengatur nomor telepon cabang
    }
}