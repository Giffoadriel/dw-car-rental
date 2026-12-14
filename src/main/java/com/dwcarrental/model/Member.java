package com.dwcarrental.model;

import jakarta.persistence.Column; // Mengimpor anotasi pemetaan kolom
import jakarta.persistence.Entity; // Menandai class sebagai entitas JPA
import jakarta.persistence.GeneratedValue; // Mengatur strategi auto-increment primary key
import jakarta.persistence.GenerationType; // Mengimpor jenis strategi generasi ID
import jakarta.persistence.Id; // Menandai primary key entitas
import jakarta.persistence.Table; // Menentukan nama tabel di database
import java.time.LocalDate; // Mengimpor tipe tanggal tanpa zona waktu

@Entity // Mendaftarkan Member sebagai entitas JPA
@Table(name = "member") // Memetakan entitas ke tabel 'member'
public class Member {

    @Id // Primary key tabel member
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-increment oleh database
    @Column(name = "id_member") // Kolom id_member
    private Integer idMember;

    @Column(name = "nama", length = 100, nullable = false) // Kolom nama member wajib diisi
    private String nama;

    @Column(name = "no_identitas", length = 30, nullable = false, unique = true) // Kolom nomor identitas unik
    private String noIdentitas;

    @Column(name = "telepon", length = 20, nullable = false) // Kolom nomor telepon wajib diisi
    private String telepon;

    @Column(name = "email", length = 100) // Kolom email opsional
    private String email;

    @Column(name = "alamat", length = 255) // Kolom alamat opsional
    private String alamat;

    @Column(name = "tgl_daftar", nullable = false) // Kolom tanggal daftar wajib diisi
    private LocalDate tglDaftar;

    public Integer getIdMember() {
        return idMember; // Mengambil ID member
    }

    public String getNama() {
        return nama; // Mengambil nama member
    }

    public void setNama(String nama) {
        this.nama = nama; // Mengatur nama member
    }

    public String getNoIdentitas() {
        return noIdentitas; // Mengambil nomor identitas member
    }

    public void setNoIdentitas(String noIdentitas) {
        this.noIdentitas = noIdentitas; // Mengatur nomor identitas member
    }

    public String getTelepon() {
        return telepon; // Mengambil nomor telepon member
    }

    public void setTelepon(String telepon) {
        this.telepon = telepon; // Mengatur nomor telepon member
    }

    public String getEmail() {
        return email; // Mengambil alamat email member
    }

    public void setEmail(String email) {
        this.email = email; // Mengatur alamat email member
    }

    public String getAlamat() {
        return alamat; // Mengambil alamat member
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat; // Mengatur alamat member
    }

    public LocalDate getTglDaftar() {
        return tglDaftar; // Mengambil tanggal daftar member
    }

    public void setTglDaftar(LocalDate tglDaftar) {
        this.tglDaftar = tglDaftar; // Mengatur tanggal daftar member
    }
}