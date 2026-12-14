package com.dwcarrental.controller;

import com.dwcarrental.model.Member; // Mengimpor model Member untuk mengisi ulang form saat error
import com.dwcarrental.service.MemberService; // Mengimpor MemberService
import java.time.LocalDate; // Mengimpor LocalDate untuk tanggal daftar
import org.springframework.format.annotation.DateTimeFormat; // Mengimpor formatter input tanggal HTML date
import org.springframework.stereotype.Controller; // Menandai class sebagai Spring MVC Controller
import org.springframework.ui.Model; // Mengimpor Model untuk mengirim data ke Thymeleaf
import org.springframework.web.bind.annotation.GetMapping; // Mengimpor anotasi HTTP GET
import org.springframework.web.bind.annotation.PathVariable; // Mengimpor anotasi parameter path {id}
import org.springframework.web.bind.annotation.PostMapping; // Mengimpor anotasi HTTP POST
import org.springframework.web.bind.annotation.RequestMapping; // Mengimpor anotasi prefix URL
import org.springframework.web.bind.annotation.RequestParam; // Mengimpor anotasi parameter form
import org.springframework.web.servlet.mvc.support.RedirectAttributes; // Mengimpor flash message saat redirect

@Controller // Mendaftarkan controller untuk rute /member
@RequestMapping("/member") // Menetapkan prefix URL /member (dapat diakses ADMIN dan PETUGAS dengan sesi aktif)
public class MemberController {

    private final MemberService memberService; // Service pengelola data member

    public MemberController(MemberService memberService) {
        this.memberService = memberService; // Menyuntikkan MemberService via constructor
    }

    @GetMapping // Menampilkan daftar member pada GET /member
    public String daftar(Model model) {
        model.addAttribute("daftarMember", memberService.ambilSemua()); // Mengirim daftar member ke view
        return "member/list"; // Merender templates/member/list.html
    }

    @GetMapping("/tambah") // Menampilkan form tambah member pada GET /member/tambah
    public String formTambah(Model model) {
        Member memberBaru = new Member(); // Objek kosong untuk mode tambah
        memberBaru.setTglDaftar(LocalDate.now()); // Mengisi tanggal default hari ini
        model.addAttribute("member", memberBaru); // Mengirim objek member ke template form
        model.addAttribute("modeEdit", false); // Menandai form sedang dalam mode tambah baru
        return "member/form"; // Merender templates/member/form.html
    }

    @PostMapping("/tambah") // Memproses penyimpanan member baru pada POST /member/tambah
    public String simpanBaru(
            @RequestParam("nama") String nama, // Input nama member
            @RequestParam("noIdentitas") String noIdentitas, // Input nomor identitas member
            @RequestParam("telepon") String telepon, // Input nomor telepon member
            @RequestParam(value = "email", required = false) String email, // Input email opsional
            @RequestParam(value = "alamat", required = false) String alamat, // Input alamat opsional
            @RequestParam(value = "tglDaftar", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tglDaftar, // Input tanggal daftar
            Model model, // Model untuk mengembalikan input bila ada error validasi
            RedirectAttributes redirectAttributes) { // Flash attribute untuk pesan sukses
        try {
            memberService.simpanBaru(nama, noIdentitas, telepon, email, alamat, tglDaftar); // Menyimpan member baru
            redirectAttributes.addFlashAttribute("pesanSukses", "Data member berhasil ditambahkan."); // Pesan sukses
            return "redirect:/member"; // Kembali ke daftar member
        } catch (IllegalArgumentException e) { // Menangani error validasi atau duplikasi identitas
            Member draft = new Member(); // Menyimpan kembali input pengguna agar tidak hilang
            draft.setNama(nama);
            draft.setNoIdentitas(noIdentitas);
            draft.setTelepon(telepon);
            draft.setEmail(email);
            draft.setAlamat(alamat);
            draft.setTglDaftar(tglDaftar != null ? tglDaftar : LocalDate.now());
            model.addAttribute("error", e.getMessage()); // Menampilkan pesan error
            model.addAttribute("member", draft); // Mengembalikan data isian form
            model.addAttribute("modeEdit", false); // Tetap di mode tambah baru
            return "member/form"; // Kembali ke form tambah member
        }
    }

    @GetMapping("/{id}/edit") // Menampilkan form edit member pada GET /member/{id}/edit
    public String formEdit(@PathVariable("id") Integer idMember, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("member", memberService.ambilBerdasarkanId(idMember)); // Mengambil data member yang akan diedit
            model.addAttribute("modeEdit", true); // Menandai form sedang dalam mode edit
            return "member/form"; // Merender templates/member/form.html
        } catch (IllegalArgumentException e) { // Menangani jika ID member tidak ditemukan
            redirectAttributes.addFlashAttribute("error", e.getMessage()); // Mengirim pesan error ke halaman daftar
            return "redirect:/member"; // Kembali ke /member
        }
    }

    @PostMapping("/{id}/edit") // Memproses perubahan data member pada POST /member/{id}/edit
    public String simpanEdit(
            @PathVariable("id") Integer idMember, // ID member yang diedit
            @RequestParam("nama") String nama, // Input nama member terbaru
            @RequestParam("noIdentitas") String noIdentitas, // Input nomor identitas terbaru
            @RequestParam("telepon") String telepon, // Input telepon terbaru
            @RequestParam(value = "email", required = false) String email, // Input email terbaru
            @RequestParam(value = "alamat", required = false) String alamat, // Input alamat terbaru
            @RequestParam(value = "tglDaftar", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tglDaftar, // Input tanggal daftar terbaru
            Model model, // Model jika terjadi error validasi
            RedirectAttributes redirectAttributes) { // Flash attribute notifikasi sukses
        try {
            memberService.perbarui(idMember, nama, noIdentitas, telepon, email, alamat, tglDaftar); // Memperbarui data member
            redirectAttributes.addFlashAttribute("pesanSukses", "Data member berhasil diperbarui."); // Pesan sukses
            return "redirect:/member"; // Kembali ke daftar member
        } catch (IllegalArgumentException e) { // Menangani error validasi atau duplikasi identitas
            Member draft = new Member(); // Mempertahankan data yang diinput pengguna
            draft.setNama(nama);
            draft.setNoIdentitas(noIdentitas);
            draft.setTelepon(telepon);
            draft.setEmail(email);
            draft.setAlamat(alamat);
            draft.setTglDaftar(tglDaftar);
            model.addAttribute("idMemberEdit", idMember); // Menyimpan ID member untuk URL aksi form
            model.addAttribute("error", e.getMessage()); // Menampilkan pesan error
            model.addAttribute("member", draft); // Mengembalikan data isian form
            model.addAttribute("modeEdit", true); // Tetap di mode edit
            return "member/form"; // Kembali ke form edit member
        }
    }

    @PostMapping("/{id}/hapus") // Memproses penghapusan member pada POST /member/{id}/hapus
    public String hapus(@PathVariable("id") Integer idMember, RedirectAttributes redirectAttributes) {
        try {
            memberService.hapus(idMember); // Menghapus member bila tidak memiliki riwayat transaksi
            redirectAttributes.addFlashAttribute("pesanSukses", "Data member berhasil dihapus."); // Notifikasi sukses
        } catch (IllegalArgumentException e) { // Menangkap pesan bila member punya riwayat transaksi atau tidak ditemukan
            redirectAttributes.addFlashAttribute("error", e.getMessage()); // Menampilkan pesan error di halaman daftar member
        }
        return "redirect:/member"; // Kembali ke halaman daftar member
    }
}