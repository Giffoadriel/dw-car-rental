package com.dwcarrental.controller;

import com.dwcarrental.service.PengembalianService;
import java.math.BigDecimal;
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
@RequestMapping("/pengembalian")
public class PengembalianController {

    private final PengembalianService pengembalianService;

    public PengembalianController(PengembalianService pengembalianService) {
        this.pengembalianService = pengembalianService;
    }

    @GetMapping
    public String halamanPengembalian(
            @RequestParam(name = "idTransaksi", required = false) Integer idTransaksi,
            Model model) {
        model.addAttribute("transaksiBerjalan", pengembalianService.ambilTransaksiBerjalan());
        model.addAttribute("daftarTransaksi", pengembalianService.ambilSemuaTransaksi());
        model.addAttribute("pilihTransaksi", idTransaksi);
        if (!model.containsAttribute("tglKembaliAktual")) {
            model.addAttribute("tglKembaliAktual", LocalDateTime.now().withSecond(0).withNano(0));
        }
        return "pengembalian/list";
    }

    @PostMapping("/proses")
    public String prosesPengembalian(
            @RequestParam("idTransaksi") Integer idTransaksi,
            @RequestParam("tglKembaliAktual")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime tglKembaliAktual,
            RedirectAttributes redirectAttributes) {
        try {
            BigDecimal denda = pengembalianService.prosesPengembalian(idTransaksi, tglKembaliAktual);
            redirectAttributes.addFlashAttribute(
                    "pesanSukses",
                    "Pengembalian transaksi #" + idTransaksi + " berhasil diproses. Total denda: Rp " + denda);
            return "redirect:/pengembalian";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            redirectAttributes.addFlashAttribute("pilihTransaksi", idTransaksi);
            redirectAttributes.addFlashAttribute("tglKembaliAktual", tglKembaliAktual);
            return "redirect:/pengembalian";
        }
    }
}