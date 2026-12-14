package com.dwcarrental.controller;


import com.dwcarrental.model.Pegawai; // Mengimpor entitas Pegawai
import com.dwcarrental.model.SesiPegawai; // Mengimpor model sesi pegawai dari package model
import com.dwcarrental.service.AuthService; // Mengimpor service autentikasi dengan method login(...)
import jakarta.servlet.http.HttpSession; // Mengimpor HttpSession untuk menyimpan sesi aktif
import java.util.Optional; // Mengimpor Optional sesuai return type AuthService.login(...)
import org.springframework.stereotype.Controller; // Menandai kelas sebagai Spring MVC Controller
import org.springframework.ui.Model; // Mengimpor Model untuk mengirim atribut ke view
import org.springframework.web.bind.annotation.GetMapping; // Mengimpor anotasi HTTP GET
import org.springframework.web.bind.annotation.PostMapping; // Mengimpor anotasi HTTP POST
import org.springframework.web.bind.annotation.RequestParam; // Mengimpor anotasi parameter form
import org.springframework.web.servlet.mvc.support.RedirectAttributes; // Mengimpor flash message saat redirect


@Controller // Mendaftarkan controller login terpisah untuk ADMIN dan PETUGAS
public class LoginController {

    private final AuthService authService; // Service autentikasi pegawai

    public LoginController(AuthService authService) {
        this.authService = authService; // Menyuntikkan AuthService lewat constructor
    }

    @GetMapping("/login") // Mengarahkan rute /login umum ke portal login petugas secara default
    public String loginDefault() {
        return "redirect:/login/petugas"; // Mengalihkan ke halaman login petugas
    }

    @GetMapping("/login/admin") // Menampilkan halaman form login khusus ADMIN
    public String formLoginAdmin(Model model) {
        if (!model.containsAttribute("username")) { // Menjaga username tetap terisi jika ada redirect error
            model.addAttribute("username", ""); // Menginisialisasi username kosong saat awal dibuka
        }
        return "auth/login-admin"; // Mengarahkan ke templates/auth/login-admin.html
    }

    @GetMapping("/login/petugas") // Menampilkan halaman form login khusus PETUGAS
    public String formLoginPetugas(Model model) {
        if (!model.containsAttribute("username")) { // Menjaga username tetap terisi jika ada redirect error
            model.addAttribute("username", ""); // Menginisialisasi username kosong saat awal dibuka
        }
        return "auth/login-petugas"; // Mengarahkan ke templates/auth/login-petugas.html
    }

    @PostMapping("/login/admin") // Memproses submit form login ADMIN
    public String prosesLoginAdmin(@RequestParam String username,
                                   @RequestParam String password,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        return prosesLoginDenganRole(username, password, "ADMIN", "/login/admin", session, redirectAttributes); // Menjalankan validasi kredensial dan role ADMIN
    }

    @PostMapping("/login/petugas") // Memproses submit form login PETUGAS
    public String prosesLoginPetugas(@RequestParam String username,
                                     @RequestParam String password,
                                     HttpSession session,
                                     RedirectAttributes redirectAttributes) {
        return prosesLoginDenganRole(username, password, "PETUGAS", "/login/petugas", session, redirectAttributes); // Menjalankan validasi kredensial dan role PETUGAS
    }

    private String prosesLoginDenganRole(String username,
                                         String password,
                                         String roleWajib,
                                         String redirectGagal,
                                         HttpSession session,
                                         RedirectAttributes redirectAttributes) {
        Optional<Pegawai> hasilLogin = authService.login(username, password); // Memverifikasi username dan password BCrypt
        if (hasilLogin.isEmpty()) { // Menangani kredensial kosong, username tidak ada, atau password salah
            redirectAttributes.addFlashAttribute("errorMessage", "Username atau password tidak valid."); // Mengirim pesan error ke halaman login
            redirectAttributes.addFlashAttribute("username", username); // Mempertahankan isian username
            return "redirect:" + redirectGagal; // Kembali ke halaman login sesuai peran
        }

        Pegawai pegawai = hasilLogin.get(); // Mengambil entitas Pegawai yang lolos autentikasi
        if (!roleWajib.equalsIgnoreCase(pegawai.getRole())) { // Memastikan role pegawai sesuai dengan halaman login yang dipakai
            redirectAttributes.addFlashAttribute("errorMessage", "Akun ini tidak berhak login melalui halaman " + roleWajib + "."); // Menolak login lintas role
            redirectAttributes.addFlashAttribute("username", username); // Mempertahankan isian username
            return "redirect:" + redirectGagal; // Kembali ke halaman login yang dipilih
        }

        // Sesuaikan getter di bawah ini jika nama method pada entitas Pegawai berbeda (misalnya getIdPegawai / getNama)
        SesiPegawai sesiPegawai = new SesiPegawai(
                pegawai.getIdPegawai(), // Mengambil ID pegawai untuk disimpan di sesi
                pegawai.getNama(), // Mengambil nama tampilan pegawai
                pegawai.getRole() // Mengambil role pegawai (ADMIN / PETUGAS)
        );
        session.setAttribute(SesiPegawai.KUNCI, sesiPegawai); // Menyimpan SesiPegawai memakai konstanta kunci sesiPegawai
        return "redirect:/"; // Mengarahkan ke rute utama aplikasi
    }

    @PostMapping("/logout") // Menangani request POST /logout dari tombol keluar di layout
    public String prosesLogout(HttpSession session) {
        String tujuanRedirect = "/login/petugas"; // Tujuan redirect default setelah logout

        if (session != null) { // Memastikan session tersedia sebelum dibaca
            Object rawSesi = session.getAttribute(SesiPegawai.KUNCI); // Mengambil data sesi pegawai yang sedang aktif
            if (rawSesi instanceof SesiPegawai sesi) { // Memeriksa tipe data sesi
                tujuanRedirect = sesi.isAdmin() ? "/login/admin" : "/login/petugas"; // Mengarahkan sesuai portal asal jika diperlukan
            }
            session.invalidate(); // Menghapus seluruh atribut dan membatalkan session aktif di server
        }

        return "redirect:" + tujuanRedirect; // Mengalihkan browser ke halaman login setelah logout
    }
}