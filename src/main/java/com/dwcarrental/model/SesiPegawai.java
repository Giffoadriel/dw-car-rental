package com.dwcarrental.model;

public class SesiPegawai {

    public static final String KUNCI = "sesiPegawai"; // Kunci utama penyimpanan objek sesi di HttpSession

    private final Integer idPegawai; // ID unik pegawai yang sedang login
    private final String nama; // Nama tampilan pegawai untuk navbar/header
    private final String role; // Peran pegawai (misalnya ADMIN atau PETUGAS)

    public SesiPegawai(Integer idPegawai, String nama, String role) {
        this.idPegawai = idPegawai; // Menyimpan ID pegawai ke field final
        this.nama = nama == null ? "" : nama; // Menjaga nama tetap aman agar tidak null di view
        this.role = role == null ? "" : role; // Menjaga role tetap aman untuk pengecekan hak akses
    }

    public Integer getIdPegawai() {
        return idPegawai; // Mengembalikan ID pegawai yang aktif di sesi
    }

    public String getNama() {
        return nama; // Mengembalikan nama pegawai untuk ditampilkan di layout
    }

    public String getRole() {
        return role; // Mengembalikan role pegawai
    }

    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(role); // Mengecek apakah pengguna memiliki hak akses ADMIN
    }
}