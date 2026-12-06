package com.dwcarrental.controller;

import com.dwcarrental.service.CabangService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/cabang")
public class CabangController {
    private final CabangService cabangService;
    public CabangController(CabangService cabangService) {
        this.cabangService = cabangService;
    }
    @GetMapping
    public String daftar(Model model) {
        model.addAttribute("daftarCabang", cabangService.ambilSemua());
        return "cabang/list";
    }
}