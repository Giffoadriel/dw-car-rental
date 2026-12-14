package com.dwcarrental.controller; // Package controller modul transaksi

import com.dwcarrental.model.SesiPegawai; // Mengimpor objek sesi pegawai untuk mengambil ID pegawai yang login
import com.dwcarrental.service.TransaksiService; // Mengimpor service logika bisnis peminjaman dan pengembalian
import jakarta.servlet.http.HttpSession; // Mengimpor HttpSession untuk membaca sesi aktif
import java.time.LocalDateTime; // Mengimpor LocalDateTime untuk waktu pinjam dan kembali
import org.springframework.format.annotation.DateTimeFormat; // Mengimpor formatter input tanggal-waktu HTML datetime-local
import org.springframework.stereotype.Controller; // Menandai kelas sebagai Spring MVC Controller
import org.springframework.ui.Model; // Mengimpor Model untuk mengirim data ke view Thymeleaf
import org.springframework.web.bind.annotation.GetMapping; // Mengimpor anotasi HTTP GET
import org.springframework.web.bind.annotation.PathVariable; // Mengimpor anotasi parameter path {id}
import org.springframework.web.bind.annotation.PostMapping; // Mengimpor anotasi HTTP POST
import org.springframework.web.bind.annotation.RequestMapping; // Mengimpor anotasi rute dasar /transaksi
import org.springframework.web.bind.annotation.RequestParam; // Mengimpor anotasi parameter form
import org.springframework.web.servlet.mvc.support.RedirectAttributes; // Mengimpor flash message saat redirect

@Controller // Mendaftarkan controller untuk rute /transaksi
@RequestMapping("/transaksi") // Menetapkan prefix URL /transaksi untuk semua endpoint di kelas ini
public class TransaksiController {

    private final TransaksiService transaksiService; // Service pengelola transaksi sewa

    public TransaksiController(TransaksiService transaksiService) {
        this.transaksiService = transaksiService; // Menyuntikkan TransaksiService via constructor
    }

    @GetMapping // Menampilkan daftar seluruh transaksi sewa
    public String daftar(Model model) {
        model.addAttribute("daftarTransaksi", transaksiService.ambilSemua()); // Mengambil data transaksi beserta relasinya
        return "transaksi/list"; // Mengarahkan ke templates/transaksi/list.html
    }

    @GetMapping("/tambah") // Menampilkan form pembuatan transaksi peminjaman baru
    public String formTambah(Model model) {
        isiPilihanForm(model); // Mengisi pilihan member dan mobil yang tersedia
        return "transaksi/form"; // Mengarahkan ke templates/transaksi/form.html
    }

    @PostMapping("/tambah") // Memproses penyimpanan transaksi peminjaman baru
    public String simpan(
            @RequestParam("idMember") Integer idMember, // ID member penyewa dari form
            @RequestParam("idMobil") Integer idMobil, // ID mobil yang dipilih dari form
            @RequestParam("tglPinjam") @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime tglPinjam, // Waktu mulai pinjam
            @RequestParam("tglRencanaKembali") @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime tglRencanaKembali, // Waktu rencana kembali
            HttpSession session, // Session aktif pegawai yang memproses transaksi
            Model model, // Model untuk mengembalikan nilai input jika terjadi error validasi
            RedirectAttributes redirectAttributes) { // Flash attribute untuk pesan sukses setelah redirect

        SesiPegawai sesi = session == null ? null : (SesiPegawai) session.getAttribute(SesiPegawai.KUNCI); // Membaca sesi pegawai secara aman
        if (sesi == null) { // Mengalihkan ke halaman login jika sesi kosong atau sudah berakhir
            return "redirect:/login"; // Redirect ke rute login
        }

        try {
            transaksiService.buatTransaksi(idMember, idMobil, sesi.getIdPegawai(),
                    tglPinjam, tglRencanaKembali); // Membuat transaksi dan mengubah status mobil menjadi DISEWA
            redirectAttributes.addFlashAttribute("pesanSukses", "Transaksi peminjaman berhasil dibuat."); // Mengirim pesan sukses
            return "redirect:/transaksi"; // Kembali ke halaman daftar transaksi
        } catch (IllegalArgumentException e) { // Menangani kesalahan validasi bisnis (bentrok jadwal, status mobil, dll.)
            model.addAttribute("error", e.getMessage()); // Menampilkan pesan error di form
            model.addAttribute("pilihMember", idMember); // Mempertahankan pilihan member
            model.addAttribute("pilihMobil", idMobil); // Mempertahankan pilihan mobil
            model.addAttribute("tglPinjam", tglPinjam); // Mempertahankan waktu pinjam
            model.addAttribute("tglRencanaKembali", tglRencanaKembali); // Mempertahankan waktu rencana kembali
            isiPilihanForm(model); // Memuat ulang daftar pilihan dropdown di form
            return "transaksi/form"; // Kembali ke form tambah transaksi
        }
    }

    private void isiPilihanForm(Model model) {
        model.addAttribute("daftarMember", transaksiService.ambilSemuaMember()); // Memasukkan daftar member terurut nama
        model.addAttribute("daftarMobil", transaksiService.ambilMobilTersedia()); // Memasukkan daftar mobil berstatus TERSEDIA
    }

    @PostMapping("/{id}/kembali") // Memproses pengembalian mobil untuk transaksi tertentu
    public String prosesKembali(
            @PathVariable("id") Integer idTransaksi, // ID transaksi yang dikembalikan
            @RequestParam(value = "tglKembaliAktual", required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime tglKembaliAktual, // Waktu kembali aktual opsional
            @RequestParam(value = "metodePembayaran", required = false) String metodePembayaran, // Metode pembayaran opsional
            RedirectAttributes redirectAttributes) { // Flash attribute untuk notifikasi sukses/error
        try {
            LocalDateTime waktuKembali = tglKembaliAktual != null ? tglKembaliAktual : LocalDateTime.now(); // Memakai waktu saat ini jika parameter kosong
            transaksiService.kembalikanMobil(idTransaksi, waktuKembali, metodePembayaran, null); // Memproses pengembalian, denda, dan status mobil
            redirectAttributes.addFlashAttribute("pesanSukses", "Pengembalian mobil berhasil dicatat."); // Notifikasi sukses
        } catch (IllegalArgumentException e) { // Menangani transaksi tidak ditemukan, sudah selesai, atau waktu tidak valid
            redirectAttributes.addFlashAttribute("error", e.getMessage()); // Mengirim pesan error ke halaman daftar transaksi
        }
        return "redirect:/transaksi"; // Kembali ke halaman daftar transaksi
    }
}