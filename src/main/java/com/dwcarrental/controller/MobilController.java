package com.dwcarrental.controller;

import com.dwcarrental.service.CabangService; // Mengimpor service untuk data cabang
import com.dwcarrental.service.MobilService; // Mengimpor service untuk data dan statistik mobil
import org.springframework.stereotype.Controller; // Mengimpor anotasi @Controller
import org.springframework.ui.Model; // Mengimpor Model untuk mengirim data ke Thymeleaf
import org.springframework.web.bind.annotation.GetMapping; // Mengimpor mapping HTTP GET
import org.springframework.web.bind.annotation.RequestMapping; // Mengimpor base path /mobil
import org.springframework.web.bind.annotation.RequestParam; // Mengimpor pembacaan query parameter URL

@Controller // Menandai kelas sebagai controller web Spring MVC
@RequestMapping("/mobil") // Menangani URL dengan prefix /mobil
public class MobilController {

    private final MobilService mobilService; // Service pengelola logika mobil
    private final CabangService cabangService; // Service pengelola data cabang

    public MobilController(MobilService mobilService, CabangService cabangService) {
        this.mobilService = mobilService; // Menyuntikkan MobilService
        this.cabangService = cabangService; // Menyuntikkan CabangService
    }

    @GetMapping // Menangani request GET /mobil
    public String daftar(
            @RequestParam(name = "cabang", required = false) Integer cabang, // Parameter query ?cabang=
            @RequestParam(name = "status", required = false) String status, // Parameter query ?status=
            @RequestParam(name = "kata", required = false) String kata, // Parameter query ?kata=
            Model model // Objek model untuk view Thymeleaf
    ) {
        model.addAttribute("daftarMobil", mobilService.cari(cabang, status, kata)); // Data tabel mobil hasil filter
        model.addAttribute("daftarCabang", cabangService.ambilSemua()); // Data pilihan dropdown filter cabang
        model.addAttribute("jumlahTersedia", mobilService.hitung("TERSEDIA")); // Statistik mobil berstatus TERSEDIA
        model.addAttribute("jumlahDisewa", mobilService.hitung("DISEWA")); // Statistik mobil berstatus DISEWA
        model.addAttribute("jumlahPerawatan", mobilService.hitung("PERAWATAN")); // Statistik mobil berstatus PERAWATAN
        model.addAttribute("filterCabang", cabang); // Menjaga nilai filter cabang terpilih di form
        model.addAttribute("filterStatus", status); // Menjaga nilai filter status terpilih di form
        model.addAttribute("filterKata", kata); // Menjaga kata kunci pencarian plat di form
        return "mobil/list"; // Mengarahkan ke templates/mobil/list.html
    }
}