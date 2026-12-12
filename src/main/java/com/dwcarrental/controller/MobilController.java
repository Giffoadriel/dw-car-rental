package com.dwcarrental.controller;

import com.dwcarrental.service.CabangService;
import com.dwcarrental.service.MobilService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/mobil")
public class MobilController {
    private final MobilService mobilService;
    private final CabangService cabangService;
    public MobilController(MobilService mobilService, CabangService cabangService) {
        this.mobilService = mobilService;
        this.cabangService = cabangService;
    }
    @GetMapping
    public String daftar(@RequestParam(name = "cabang", required = false) Integer cabang,
                         @RequestParam(name = "status", required = false) String status,
                         @RequestParam(name = "kata", required = false) String kata,
                         Model model) {
        model.addAttribute("daftarMobil", mobilService.cari(cabang, status, kata));
        model.addAttribute("daftarCabang", cabangService.ambilSemua());
        model.addAttribute("jumlahTersedia", mobilService.hitung("TERSEDIA"));
        model.addAttribute("jumlahDisewa", mobilService.hitung("DISEWA"));
        model.addAttribute("jumlahPerawatan", mobilService.hitung("PERAWATAN"));
        model.addAttribute("filterCabang", cabang);
        model.addAttribute("filterStatus", status);
        model.addAttribute("filterKata", kata);
        return "mobil/list";
    }
}