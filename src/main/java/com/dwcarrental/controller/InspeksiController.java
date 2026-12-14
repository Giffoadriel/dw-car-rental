package com.dwcarrental.controller;

import com.dwcarrental.service.InspeksiService;
import java.io.IOException;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/inspeksi")
public class InspeksiController {

    private final InspeksiService inspeksiService;

    public InspeksiController(InspeksiService inspeksiService) {
        this.inspeksiService = inspeksiService;
    }

    @GetMapping
    public String daftar(@RequestParam(name = "transaksi", required = false) Integer idTransaksi,
            Model model) {
        if (idTransaksi == null) {
            model.addAttribute("daftarInspeksi", inspeksiService.ambilSemua());
        } else {
            model.addAttribute("daftarInspeksi", inspeksiService.cariBerdasarkanTransaksi(idTransaksi));
        }
        model.addAttribute("daftarTransaksi", inspeksiService.ambilSemuaTransaksi());
        model.addAttribute("filterTransaksi", idTransaksi);
        return "inspeksi/list";
    }

    @GetMapping("/tambah")
    public String formTambah(Model model) {
        model.addAttribute("daftarTransaksi", inspeksiService.ambilSemuaTransaksi());
        return "inspeksi/form";
    }

    @PostMapping("/tambah")
    public String simpan(@RequestParam("idTransaksi") Integer idTransaksi,
            @RequestParam("tipeCatatan") String tipeCatatan,
            @RequestParam("deskripsi") String deskripsi,
            @RequestParam(name = "foto", required = false) MultipartFile[] foto,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            List<MultipartFile> daftarFoto = foto == null ? List.of() : List.of(foto);
            inspeksiService.simpanInspeksi(idTransaksi, tipeCatatan, deskripsi, daftarFoto);
            redirectAttributes.addFlashAttribute("pesanSukses", "Data inspeksi dan foto berhasil disimpan.");
            return "redirect:/inspeksi";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("daftarTransaksi", inspeksiService.ambilSemuaTransaksi());
            model.addAttribute("pilihTransaksi", idTransaksi);
            model.addAttribute("tipeCatatan", tipeCatatan);
            model.addAttribute("deskripsi", deskripsi);
            return "inspeksi/form";
        } catch (IOException e) {
            model.addAttribute("error", "Foto gagal disimpan ke server. Periksa izin folder uploads.");
            model.addAttribute("daftarTransaksi", inspeksiService.ambilSemuaTransaksi());
            model.addAttribute("pilihTransaksi", idTransaksi);
            model.addAttribute("tipeCatatan", tipeCatatan);
            model.addAttribute("deskripsi", deskripsi);
            return "inspeksi/form";
        }
    }
}