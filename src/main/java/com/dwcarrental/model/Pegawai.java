package com.dwcarrental.model;

import jakarta.persistence.Column; // Mengimpor anotasi pemetaan nama kolom database
import jakarta.persistence.Entity; // Mengimpor anotasi entitas JPA
import jakarta.persistence.GeneratedValue; // Mengimpor anotasi strategi primary key otomatis
import jakarta.persistence.GenerationType; // Mengimpor jenis strategi generasi ID
import jakarta.persistence.Id; // Mengimpor anotasi primary key entitas
import jakarta.persistence.JoinColumn; // Mengimpor anotasi kolom foreign key
import jakarta.persistence.ManyToOne; // Mengimpor anotasi relasi banyak-ke-satu
import jakarta.persistence.Table; // Mengimpor anotasi nama tabel database

@Entity // Menandai kelas sebagai entitas JPA yang dipetakan ke tabel
@Table(name = "pegawai") // Mengaitkan entitas ke tabel pegawai
public class Pegawai {

    @Id // Menandai field sebagai primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Mengandalkan auto-increment/identity dari database
    @Column(name = "id_pegawai") // Memetakan ke kolom id_pegawai
    private Integer idPegawai;

    private String nama; // Memetakan ke kolom nama pegawai

    private String username; // Memetakan ke kolom username unik untuk login

    @Column(name = "password_hash") // Memetakan ke kolom password_hash (hash BCrypt)
    private String passwordHash;

    private String role; // Memetakan ke kolom peran/hak akses pegawai

    @ManyToOne // Banyak pegawai dapat merujuk ke satu cabang
    @JoinColumn(name = "id_cabang") // Mengaitkan foreign key id_cabang ke entitas Cabang
    private Cabang cabang;

    public Pegawai() {
    } // Constructor kosong yang dibutuhkan JPA

    public Integer getIdPegawai() {
        return idPegawai; // Mengembalikan ID pegawai
    }

    public String getNama() {
        return nama; // Mengembalikan nama pegawai
    }

    public String getUsername() {
        return username; // Mengembalikan username pegawai
    }

    public String getPasswordHash() {
        return passwordHash; // Mengembalikan hash password pegawai
    }

    public String getRole() {
        return role; // Mengembalikan role pegawai
    }

    public Cabang getCabang() {
        return cabang; // Mengembalikan entitas cabang tempat pegawai bertugas
    }
}