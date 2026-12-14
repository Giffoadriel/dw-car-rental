package com.dwcarrental.controller;

import com.dwcarrental.model.Pegawai; // Mengimpor entitas Pegawai
import com.dwcarrental.model.SesiPegawai; // Mengimpor konstanta kunci dan kelas sesi pegawai
import com.dwcarrental.service.CabangService; // Mengimpor CabangService untuk daftar penempatan cabang
import com.dwcarrental.service.PegawaiService; // Mengimpor PegawaiService untuk logika CRUD pegawai
import jakarta.servlet.http.HttpSession; // Mengimpor HttpSession untuk membaca sesi login pengguna
import org.springframework.stereotype.Controller; // Menandai kelas sebagai Spring MVC Controller
import org.springframework.ui.Model; // Mengimpor Model untuk mengirim data ke view Thymeleaf
import org.springframework.web.bind.annotation.GetMapping; // Mengimpor anotasi HTTP GET
import org.springframework.web.bind.annotation.PathVariable; // Mengimpor anotasi path variable URL
import org.springframework.web.bind.annotation.PostMapping; // Mengimpor anotasi HTTP POST
import org.springframework.web.bind.annotation.RequestMapping; // Mengimpor prefix URL /pegawai
import org.springframework.web.bind.annotation.RequestParam; // Mengimpor parameter form/query
import org.springframework.web.servlet.mvc.support.RedirectAttributes; // Mengimpor RedirectAttributes untuk pesan notifikasi

@Controller // Mendaftarkan controller untuk menangani request halaman pegawai
@RequestMapping("/pegawai") // Prefix URL modul pegawai
public class PegawaiController {

    private final PegawaiService pegawaiService; // Service pengelola logika bisnis pegawai
    private final CabangService cabangService; // Service pengelola data cabang

    public PegawaiController(PegawaiService pegawaiService, CabangService cabangService) {
        this.pegawaiService = pegawaiService; // Menyuntikkan PegawaiService via constructor
        this.cabangService = cabangService; // Menyuntikkan CabangService via constructor
    }

    @GetMapping // Menangani GET /pegawai
    public String daftar(@RequestParam(value = "editId", required = false) Integer editId,
                         HttpSession session,
                         Model model) {
        SesiPegawai sesi = ambilSesi(session); // Mengambil sesi pegawai aktif
        boolean isAdmin = sesi != null && sesi.isAdmin(); // Memeriksa apakah pengguna yang login berstatus ADMIN

        if (!isAdmin) { // Menolak akses jika bukan ADMIN
            model.addAttribute("isAdmin", false);
            model.addAttribute("pesanError", "Akses ditolak: hanya ADMIN yang dapat mengelola daftar pegawai.");
            model.addAttribute("daftarPegawai", java.util.List.of());
            model.addAttribute("daftarCabang", java.util.List.of());
            model.addAttribute("formPegawai", new Pegawai());
            model.addAttribute("modeEdit", false);
            return "pegawai/list";
        }

        model.addAttribute("daftarPegawai", pegawaiService.ambilSemua()); // Mengirim daftar pegawai ke view
        model.addAttribute("daftarCabang", cabangService.ambilSemua()); // Mengirim daftar cabang untuk penempatan pegawai
        model.addAttribute("isAdmin", true); // Mengirim flag hak akses ADMIN ke template

        Pegawai formPegawai = new Pegawai(); // Objek kosong untuk form tambah pegawai baru
        boolean modeEdit = false; // Status awal mode form (tambah baru)

        if (editId != null) { // Jika membuka mode edit pegawai tertentu
            try {
                formPegawai = pegawaiService.ambilBerdasarkanId(editId); // Mengambil data pegawai yang akan diedit
                modeEdit = true; // Mengaktifkan mode edit pegawai
            } catch (IllegalArgumentException ex) { // Jika ID pegawai tidak ditemukan
                model.addAttribute("pesanError", ex.getMessage());
            }
        }

        model.addAttribute("formPegawai", formPegawai); // Mengirim data form pegawai ke template
        model.addAttribute("modeEdit", modeEdit); // Mengirim flag mode edit ke template
        return "pegawai/list"; // Merender templates/pegawai/list.html
    }

    @PostMapping("/simpan") // Menangani POST /pegawai/simpan untuk menambah pegawai baru (khusus ADMIN)
    public String simpanBaru(@RequestParam("nama") String nama,
                             @RequestParam("username") String username,
                             @RequestParam("password") String password,
                             @RequestParam("role") String role,
                             @RequestParam("idCabang") Integer idCabang,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        SesiPegawai sesi = ambilSesi(session); // Membaca sesi pegawai aktif
        if (sesi == null || !sesi.isAdmin()) { // Menolak akses tulis jika bukan ADMIN
            redirectAttributes.addFlashAttribute("pesanError", "Akses ditolak: hanya ADMIN yang dapat menambah pegawai.");
            return "redirect:/pegawai";
        }

        try {
            pegawaiService.simpanBaru(nama, username, password, role, idCabang); // Menyimpan pegawai baru
            redirectAttributes.addFlashAttribute("pesanSukses", "Data pegawai baru berhasil ditambahkan."); // Pesan sukses
        } catch (IllegalArgumentException ex) { // Menangkap error validasi atau duplikasi username
            redirectAttributes.addFlashAttribute("pesanError", ex.getMessage()); // Pesan error
        }
        return "redirect:/pegawai"; // Kembali ke halaman daftar pegawai
    }

    @PostMapping("/{id}/update") // Menangani POST /pegawai/{id}/update untuk memperbarui data pegawai (khusus ADMIN)
    public String perbarui(@PathVariable("id") Integer idPegawai,
                           @RequestParam("nama") String nama,
                           @RequestParam("username") String username,
                           @RequestParam(value = "password", required = false) String password,
                           @RequestParam("role") String role,
                           @RequestParam("idCabang") Integer idCabang,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        SesiPegawai sesi = ambilSesi(session); // Membaca sesi pegawai aktif
        if (sesi == null || !sesi.isAdmin()) { // Menolak akses ubah jika bukan ADMIN
            redirectAttributes.addFlashAttribute("pesanError", "Akses ditolak: hanya ADMIN yang dapat mengubah data pegawai.");
            return "redirect:/pegawai";
        }

        try {
            pegawaiService.perbarui(idPegawai, nama, username, password, role, idCabang); // Memperbarui data pegawai
            redirectAttributes.addFlashAttribute("pesanSukses", "Data pegawai berhasil diperbarui."); // Pesan sukses
            return "redirect:/pegawai"; // Kembali ke halaman daftar pegawai
        } catch (IllegalArgumentException ex) { // Menangkap error validasi atau bentrok username
            redirectAttributes.addFlashAttribute("pesanError", ex.getMessage()); // Pesan error
            return "redirect:/pegawai?editId=" + idPegawai; // Tetap di mode edit pegawai tersebut
        }
    }

    @PostMapping("/{id}/hapus") // Menangani POST /pegawai/{id}/hapus untuk menghapus data pegawai (khusus ADMIN)
    public String hapus(@PathVariable("id") Integer idPegawai,
                        HttpSession session,
                        RedirectAttributes redirectAttributes) {
        SesiPegawai sesi = ambilSesi(session); // Membaca sesi pegawai aktif
        if (sesi == null || !sesi.isAdmin()) { // Menolak akses hapus jika bukan ADMIN
            redirectAttributes.addFlashAttribute("pesanError", "Akses ditolak: hanya ADMIN yang dapat menghapus data pegawai.");
            return "redirect:/pegawai";
        }

        try {
            pegawaiService.hapus(idPegawai, sesi.getIdPegawai()); // Menghapus pegawai jika bukan akun aktif dan tidak terikat transaksi
            redirectAttributes.addFlashAttribute("pesanSukses", "Data pegawai berhasil dihapus."); // Pesan sukses
        } catch (IllegalArgumentException ex) { // Menangkap error validasi / akun aktif / relasi transaksi
            redirectAttributes.addFlashAttribute("pesanError", ex.getMessage()); // Pesan error
        }
        return "redirect:/pegawai"; // Kembali ke halaman daftar pegawai
    }

    private SesiPegawai ambilSesi(HttpSession session) {
        if (session == null) {
            return null; // Tidak ada sesi aktif
        }
        Object sesiObj = session.getAttribute(SesiPegawai.KUNCI); // Membaca objek sesi memakai kunci "sesiPegawai"
        return sesiObj instanceof SesiPegawai sesiPegawai ? sesiPegawai : null; // Mengembalikan SesiPegawai jika sesuai tipe
    }
}