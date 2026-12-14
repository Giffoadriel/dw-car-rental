package com.dwcarrental.controller;

import com.dwcarrental.model.SesiPegawai; // Mengimpor kunci dan tipe objek sesi pegawai
import jakarta.servlet.http.HttpSession; // Mengimpor HttpSession untuk membaca sesi aktif pengguna
import org.springframework.web.bind.annotation.ControllerAdvice; // Mengimpor anotasi penasihat global MVC
import org.springframework.web.bind.annotation.ModelAttribute; // Mengimpor anotasi pengisi atribut model otomatis

@ControllerAdvice // Menerapkan atribut model di bawah ini ke seluruh controller web
public class GlobalModelAdvice {

    @ModelAttribute("sesi") // Mendaftarkan atribut bernama "sesi" ke Model setiap request
    public SesiPegawai sesiAktif(HttpSession session) {
        if (session == null) { // Jika belum ada session aktif
            return null; // Mengembalikan null agar base.html menyembunyikan info/menu sesi
        }
        Object nilai = session.getAttribute(SesiPegawai.KUNCI); // Mengambil objek sesi dari HttpSession
        if (nilai instanceof SesiPegawai sesiPegawai) { // Memastikan tipe objek sesuai SesiPegawai
            return sesiPegawai; // Mengembalikan data sesi pegawai yang sedang login
        }
        return null; // Mengembalikan null jika atribut tidak ada atau bukan SesiPegawai
    }
}