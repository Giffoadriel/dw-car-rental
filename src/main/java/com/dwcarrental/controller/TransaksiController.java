package com.dwcarrental.controller;

import com.dwcarrental.model.SesiPegawai;
import com.dwcarrental.service.TransaksiService;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/transaksi")
public class TransaksiController {

    private final TransaksiService transaksiService;

    public TransaksiController(TransaksiService transaksiService) {
        this.transaksiService = transaksiService;
    }

    @GetMapping
    public String daftar(Model model) {
        model.addAttribute("daftarTransaksi", transaksiService.ambilSemua());
        return "transaksi/list";
    }

    @GetMapping("/tambah")
    public String formTambah(Model model) {
        isiPilihanForm(model);
        return "transaksi/form";
    }

    @PostMapping("/tambah")
    public String simpan(
            @RequestParam("idMember") Integer idMember,
            @RequestParam("idMobil") Integer idMobil,
            @RequestParam("tglPinjam") @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime tglPinjam,
            @RequestParam("tglRencanaKembali") @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime tglRencanaKembali,
            jakarta.servlet.http.HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        SesiPegawai sesi = (SesiPegawai) session.getAttribute(SesiPegawai.KUNCI);
        try {
            transaksiService.buatTransaksi(idMember, idMobil, sesi.getIdPegawai(),
                    tglPinjam, tglRencanaKembali);
            redirectAttributes.addFlashAttribute("pesanSukses", "Transaksi peminjaman berhasil dibuat.");
            return "redirect:/transaksi";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("pilihMember", idMember);
            model.addAttribute("pilihMobil", idMobil);
            model.addAttribute("tglPinjam", tglPinjam);
            model.addAttribute("tglRencanaKembali", tglRencanaKembali);
            isiPilihanForm(model);
            return "transaksi/form";
        }
    }

    private void isiPilihanForm(Model model) {
        model.addAttribute("daftarMember", transaksiService.ambilSemuaMember());
        model.addAttribute("daftarMobil", transaksiService.ambilMobilTersedia());
    }
}
