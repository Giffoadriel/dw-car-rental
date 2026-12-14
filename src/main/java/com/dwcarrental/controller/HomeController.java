package com.dwcarrental.controller;

import org.springframework.stereotype.Controller; // Mengimpor anotasi @Controller Spring MVC
import org.springframework.web.bind.annotation.GetMapping; // Mengimpor anotasi mapping HTTP GET

@Controller // Menandai kelas sebagai controller halaman utama aplikasi
public class HomeController {

    @GetMapping("/") // Menangani akses ke rute root / setelah login atau masuk aplikasi
    public String beranda() {
        return "redirect:/mobil"; // Mengarahkan pengguna ke halaman utama modul Mobil
    }
}