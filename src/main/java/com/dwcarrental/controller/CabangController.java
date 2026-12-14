package com.dwcarrental.controller;

import com.dwcarrental.model.Cabang; // Mengimpor entitas Cabang
import com.dwcarrental.model.SesiPegawai; // Mengimpor konstanta kunci dan kelas sesi pegawai
import com.dwcarrental.service.CabangService; // Mengimpor CabangService
import jakarta.servlet.http.HttpSession; // Mengimpor HttpSession untuk membaca sesi login pengguna
import org.springframework.stereotype.Controller; // Menandai kelas sebagai Spring MVC Controller
import org.springframework.ui.Model; // Mengimpor Model untuk mengirim data ke view Thymeleaf
import org.springframework.web.bind.annotation.GetMapping; // Mengimpor anotasi HTTP GET
import org.springframework.web.bind.annotation.PathVariable; // Mengimpor anotasi path variable URL
import org.springframework.web.bind.annotation.PostMapping; // Mengimpor anotasi HTTP POST
import org.springframework.web.bind.annotation.RequestMapping; // Mengimpor prefix URL /cabang
import org.springframework.web.bind.annotation.RequestParam; // Mengimpor parameter form/query
import org.springframework.web.servlet.mvc.support.RedirectAttributes; // Mengimpor RedirectAttributes untuk pesan notifikasi

@Controller // Mendaftarkan controller untuk menangani request halaman cabang
@RequestMapping("/cabang") // Prefix URL modul cabang
public class CabangController {

    private final CabangService cabangService; // Service pengelola logika bisnis cabang

    public CabangController(CabangService cabangService) {
        this.cabangService = cabangService; // Menyuntikkan CabangService via constructor
    }

    @GetMapping // Menangani GET /cabang
    public String daftar(@RequestParam(value = "editId", required = false) Integer editId,
                         HttpSession session,
                         Model model) {
        boolean isAdmin = isAdmin(session); // Memeriksa apakah pengguna yang login berstatus ADMIN
        model.addAttribute("daftarCabang", cabangService.ambilSemua()); // Mengirim daftar cabang ke view
        model.addAttribute("isAdmin", isAdmin); // Mengirim flag hak akses ADMIN ke template

        Cabang formCabang = new Cabang(); // Objek kosong untuk form tambah cabang baru
        boolean modeEdit = false; // Status awal mode form (tambah baru)

        if (editId != null) { // Jika ada parameter editId
            if (!isAdmin) { // Mencegah non-admin masuk ke mode edit cabang
                model.addAttribute("pesanError", "Hanya ADMIN yang dapat mengelola data cabang.");
            } else {
                try {
                    formCabang = cabangService.ambilBerdasarkanId(editId); // Mengambil data cabang yang akan diedit
                    modeEdit = true; // Mengaktifkan mode edit cabang
                } catch (IllegalArgumentException ex) { // Jika ID cabang tidak ditemukan
                    model.addAttribute("pesanError", ex.getMessage());
                }
            }
        }

        model.addAttribute("formCabang", formCabang); // Mengirim data form cabang ke template
        model.addAttribute("modeEdit", modeEdit); // Mengirim flag mode edit ke template
        return "cabang/list"; // Merender templates/cabang/list.html
    }

    @PostMapping("/simpan") // Menangani POST /cabang/simpan untuk menambah cabang baru (khusus ADMIN)
    public String simpanBaru(@RequestParam("namaCabang") String namaCabang,
                             @RequestParam("alamat") String alamat,
                             @RequestParam(value = "telepon", required = false) String telepon,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) { // Menolak akses tulis jika bukan ADMIN
            redirectAttributes.addFlashAttribute("pesanError", "Akses ditolak: hanya ADMIN yang dapat menambah cabang.");
            return "redirect:/cabang";
        }

        try {
            cabangService.simpanBaru(namaCabang, alamat, telepon); // Menyimpan cabang baru
            redirectAttributes.addFlashAttribute("pesanSukses", "Cabang baru berhasil ditambahkan."); // Pesan sukses
        } catch (IllegalArgumentException ex) { // Menangkap error validasi input
            redirectAttributes.addFlashAttribute("pesanError", ex.getMessage()); // Pesan error
        }
        return "redirect:/cabang"; // Kembali ke halaman cabang
    }

    @PostMapping("/{id}/update") // Menangani POST /cabang/{id}/update untuk memperbarui cabang (khusus ADMIN)
    public String perbarui(@PathVariable("id") Integer idCabang,
                           @RequestParam("namaCabang") String namaCabang,
                           @RequestParam("alamat") String alamat,
                           @RequestParam(value = "telepon", required = false) String telepon,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) { // Menolak akses ubah jika bukan ADMIN
            redirectAttributes.addFlashAttribute("pesanError", "Akses ditolak: hanya ADMIN yang dapat mengubah cabang.");
            return "redirect:/cabang";
        }

        try {
            cabangService.perbarui(idCabang, namaCabang, alamat, telepon); // Memperbarui data cabang
            redirectAttributes.addFlashAttribute("pesanSukses", "Data cabang berhasil diperbarui."); // Pesan sukses
            return "redirect:/cabang"; // Kembali ke daftar cabang
        } catch (IllegalArgumentException ex) { // Menangkap error validasi
            redirectAttributes.addFlashAttribute("pesanError", ex.getMessage()); // Pesan error
            return "redirect:/cabang?editId=" + idCabang; // Tetap di mode edit cabang tersebut
        }
    }

    @PostMapping("/{id}/hapus") // Menangani POST /cabang/{id}/hapus untuk menghapus cabang (khusus ADMIN)
    public String hapus(@PathVariable("id") Integer idCabang,
                        HttpSession session,
                        RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) { // Menolak akses hapus jika bukan ADMIN
            redirectAttributes.addFlashAttribute("pesanError", "Akses ditolak: hanya ADMIN yang dapat menghapus cabang.");
            return "redirect:/cabang";
        }

        try {
            cabangService.hapus(idCabang); // Menghapus cabang jika tidak terikat data lain
            redirectAttributes.addFlashAttribute("pesanSukses", "Cabang berhasil dihapus."); // Pesan sukses
        } catch (IllegalArgumentException ex) { // Menangkap error jika cabang masih dipakai
            redirectAttributes.addFlashAttribute("pesanError", ex.getMessage()); // Pesan error
        }
        return "redirect:/cabang"; // Kembali ke halaman cabang
    }

    private boolean isAdmin(HttpSession session) {
        if (session == null) {
            return false; // Tidak ada sesi aktif
        }
        Object sesiObj = session.getAttribute(SesiPegawai.KUNCI); // Membaca objek sesi memakai kunci "sesiPegawai"
        if (sesiObj instanceof SesiPegawai sesiPegawai) {
            return sesiPegawai.isAdmin(); // Memeriksa hak akses ADMIN pada SesiPegawai
        }
        return false; // Bukan ADMIN atau sesi tidak valid
    }
}