package com.dwcarrental.controller;

import com.dwcarrental.service.CabangService; // Mengimpor service untuk data cabang
import org.springframework.stereotype.Controller; // Mengimpor anotasi @Controller
import org.springframework.ui.Model; // Mengimpor Model untuk mengirim data ke view Thymeleaf
import org.springframework.web.bind.annotation.GetMapping; // Mengimpor mapping HTTP GET
import org.springframework.web.bind.annotation.RequestMapping; // Mengimpor base path /cabang

@Controller // Menandai kelas sebagai controller web Spring MVC
@RequestMapping("/cabang") // Menetapkan prefix URL /cabang
public class CabangController {

    private final CabangService cabangService; // Service pengelola data cabang

    public CabangController(CabangService cabangService) {
        this.cabangService = cabangService; // Menyuntikkan CabangService lewat constructor
    }

    @GetMapping // Menangani request GET /cabang
    public String daftar(Model model) {
        model.addAttribute("daftarCabang", cabangService.ambilSemua()); // Mengisi daftar cabang ke model
        return "cabang/list"; // Merender templates/cabang/list.html
    }
}