package com.dwcarrental.controller;

import com.dwcarrental.service.PegawaiService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/pegawai")
public class PegawaiController {
    private final PegawaiService pegawaiService;
    public PegawaiController(PegawaiService pegawaiService) {
        this.pegawaiService = pegawaiService;
    }
    @GetMapping
    public String daftar(Model model) {
        model.addAttribute("daftarPegawai", pegawaiService.ambilSemua());
        return "pegawai/list";
    }
}