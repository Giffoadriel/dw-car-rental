package com.dwcarrental.controller;

import com.dwcarrental.model.JenisMobil; // Mengimpor entitas JenisMobil
import com.dwcarrental.model.Mobil; // Mengimpor entitas Mobil
import com.dwcarrental.service.CabangService; // Mengimpor CabangService untuk pilihan cabang
import com.dwcarrental.service.JenisMobilService; // Mengimpor JenisMobilService
import com.dwcarrental.service.MobilService; // Mengimpor MobilService untuk pengelolaan unit mobil
import java.math.BigDecimal; // Mengimpor BigDecimal untuk tarif sewa dan denda
import org.springframework.stereotype.Controller; // Menandai class sebagai Spring MVC Controller
import org.springframework.ui.Model; // Mengimpor Model untuk mengirim data ke view Thymeleaf
import org.springframework.web.bind.annotation.GetMapping; // Mengimpor anotasi HTTP GET
import org.springframework.web.bind.annotation.PathVariable; // Mengimpor anotasi path variable URL
import org.springframework.web.bind.annotation.PostMapping; // Mengimpor anotasi HTTP POST
import org.springframework.web.bind.annotation.RequestMapping; // Mengimpor anotasi mapping URL tingkat class
import org.springframework.web.bind.annotation.RequestParam; // Mengimpor anotasi parameter form/query
import org.springframework.web.servlet.mvc.support.RedirectAttributes; // Mengimpor RedirectAttributes untuk pesan notifikasi

@Controller // Mendaftarkan controller untuk menangani request halaman Kelola Mobil
@RequestMapping("/jenis-mobil") // Prefix URL utama modul Kelola Mobil
public class JenisMobilController {

    private final JenisMobilService jenisMobilService; // Service pengelola data jenis mobil
    private final MobilService mobilService; // Service pengelola data unit mobil
    private final CabangService cabangService; // Service pengelola data cabang

    public JenisMobilController(JenisMobilService jenisMobilService,
                                MobilService mobilService,
                                CabangService cabangService) {
        this.jenisMobilService = jenisMobilService; // Menyuntikkan JenisMobilService via constructor
        this.mobilService = mobilService; // Menyuntikkan MobilService via constructor
        this.cabangService = cabangService; // Menyuntikkan CabangService via constructor
    }

    @GetMapping // Menangani GET /jenis-mobil
    public String halamanKelola(@RequestParam(value = "editId", required = false) Integer editId,
                                 @RequestParam(value = "editMobilId", required = false) Integer editMobilId,
                                 Model model) {
        model.addAttribute("daftarJenisMobil", jenisMobilService.ambilSemua()); // Mengirim daftar jenis mobil ke view
        model.addAttribute("daftarCabang", cabangService.ambilSemua()); // Mengirim daftar cabang untuk penempatan unit mobil
        model.addAttribute("daftarMobil", mobilService.cari(null, null, null)); // Mengirim daftar seluruh unit mobil

        JenisMobil formJenis = new JenisMobil(); // Menyiapkan objek kosong untuk form tambah jenis mobil baru
        boolean modeEdit = false; // Status mode edit jenis mobil
        if (editId != null) { // Jika sedang mode edit jenis mobil tertentu
            try {
                formJenis = jenisMobilService.ambilBerdasarkanId(editId); // Mengambil data jenis mobil yang diedit
                modeEdit = true; // Mengaktifkan mode edit jenis mobil
            } catch (IllegalArgumentException ex) { // Jika ID jenis mobil tidak ditemukan
                model.addAttribute("pesanError", ex.getMessage()); // Menampilkan pesan error
            }
        }
        model.addAttribute("formJenis", formJenis); // Mengirim data form jenis mobil ke template
        model.addAttribute("modeEdit", modeEdit); // Mengirim flag mode edit jenis mobil ke template

        Mobil formMobil = new Mobil(); // Menyiapkan objek kosong untuk form tambah unit mobil baru
        boolean modeEditMobil = false; // Status mode edit unit mobil
        if (editMobilId != null) { // Jika sedang mode edit unit mobil tertentu
            try {
                formMobil = mobilService.ambilBerdasarkanId(editMobilId); // Mengambil data unit mobil yang diedit
                modeEditMobil = true; // Mengaktifkan mode edit unit mobil
            } catch (IllegalArgumentException ex) { // Jika ID unit mobil tidak ditemukan
                model.addAttribute("pesanError", ex.getMessage()); // Menampilkan pesan error
            }
        }
        model.addAttribute("formMobil", formMobil); // Mengirim data form unit mobil ke template
        model.addAttribute("modeEditMobil", modeEditMobil); // Mengirim flag mode edit unit mobil ke template

        return "jenis-mobil/index"; // Merender template Thymeleaf src/main/resources/templates/jenis-mobil/index.html
    }

    // --- CRUD JENIS MOBIL ---

    @PostMapping("/simpan") // Menangani POST /jenis-mobil/simpan untuk tambah jenis mobil baru
    public String simpanBaru(@RequestParam("namaJenis") String namaJenis,
                             @RequestParam("kapasitas") Integer kapasitas,
                             @RequestParam("tarifSewaPerHari") BigDecimal tarifSewaPerHari,
                             @RequestParam("tarifDendaPerHari") BigDecimal tarifDendaPerHari,
                             RedirectAttributes redirectAttributes) {
        try {
            jenisMobilService.simpanBaru(namaJenis, kapasitas, tarifSewaPerHari, tarifDendaPerHari); // Menyimpan jenis mobil baru
            redirectAttributes.addFlashAttribute("pesanSukses", "Jenis mobil berhasil ditambahkan."); // Pesan sukses
        } catch (IllegalArgumentException ex) { // Menangkap error validasi atau duplikasi nama
            redirectAttributes.addFlashAttribute("pesanError", ex.getMessage()); // Pesan error
        }
        return "redirect:/jenis-mobil"; // Kembali ke halaman Kelola Mobil
    }

    @PostMapping("/{id}/update") // Menangani POST /jenis-mobil/{id}/update untuk memperbarui jenis mobil
    public String perbarui(@PathVariable("id") Integer idJenis,
                           @RequestParam("namaJenis") String namaJenis,
                           @RequestParam("kapasitas") Integer kapasitas,
                           @RequestParam("tarifSewaPerHari") BigDecimal tarifSewaPerHari,
                           @RequestParam("tarifDendaPerHari") BigDecimal tarifDendaPerHari,
                           RedirectAttributes redirectAttributes) {
        try {
            jenisMobilService.perbarui(idJenis, namaJenis, kapasitas, tarifSewaPerHari, tarifDendaPerHari); // Memperbarui jenis mobil
            redirectAttributes.addFlashAttribute("pesanSukses", "Data jenis mobil berhasil diperbarui."); // Pesan sukses
            return "redirect:/jenis-mobil"; // Kembali ke halaman Kelola Mobil
        } catch (IllegalArgumentException ex) { // Menangkap error validasi atau bentrok nama
            redirectAttributes.addFlashAttribute("pesanError", ex.getMessage()); // Pesan error
            return "redirect:/jenis-mobil?editId=" + idJenis; // Tetap di mode edit jenis mobil
        }
    }

    @PostMapping("/{id}/hapus") // Menangani POST /jenis-mobil/{id}/hapus untuk menghapus jenis mobil
    public String hapus(@PathVariable("id") Integer idJenis,
                        RedirectAttributes redirectAttributes) {
        try {
            jenisMobilService.hapus(idJenis); // Menghapus jenis mobil jika tidak dipakai unit mobil
            redirectAttributes.addFlashAttribute("pesanSukses", "Jenis mobil berhasil dihapus."); // Pesan sukses
        } catch (IllegalArgumentException ex) { // Menangkap error jika masih direferensikan mobil
            redirectAttributes.addFlashAttribute("pesanError", ex.getMessage()); // Pesan error
        }
        return "redirect:/jenis-mobil"; // Kembali ke halaman Kelola Mobil
    }

    // --- CRUD UNIT MOBIL (MERK, MODEL, PLAT NOMOR, JENIS, CABANG) ---

    @PostMapping("/unit/simpan") // Menangani POST /jenis-mobil/unit/simpan untuk menambah unit mobil di cabang tertentu
    public String simpanUnitMobil(@RequestParam("platNomor") String platNomor,
                                  @RequestParam("merk") String merk,
                                  @RequestParam("model") String modelMobil,
                                  @RequestParam(name = "tahun", required = false) Integer tahun,
                                  @RequestParam(name = "status", defaultValue = "TERSEDIA") String status,
                                  @RequestParam("idJenis") Integer idJenis,
                                  @RequestParam("idCabang") Integer idCabang,
                                  RedirectAttributes redirectAttributes) {
        try {
            mobilService.simpanBaru(platNomor, merk, modelMobil, tahun, status, idJenis, idCabang); // Menyimpan unit mobil baru ke cabang
            redirectAttributes.addFlashAttribute("pesanSukses", "Unit mobil berhasil ditambahkan ke cabang."); // Pesan sukses
        } catch (IllegalArgumentException ex) { // Menangkap error validasi atau duplikasi plat nomor
            redirectAttributes.addFlashAttribute("pesanError", ex.getMessage()); // Pesan error
        }
        return "redirect:/jenis-mobil#unit-mobil"; // Kembali ke bagian unit mobil di halaman Kelola Mobil
    }

    @PostMapping("/unit/{id}/update") // Menangani POST /jenis-mobil/unit/{id}/update untuk memperbarui unit atau pindah cabang
    public String perbaruiUnitMobil(@PathVariable("id") Integer idMobil,
                                    @RequestParam("platNomor") String platNomor,
                                    @RequestParam("merk") String merk,
                                    @RequestParam("model") String modelMobil,
                                    @RequestParam(name = "tahun", required = false) Integer tahun,
                                    @RequestParam(name = "status", defaultValue = "TERSEDIA") String status,
                                    @RequestParam("idJenis") Integer idJenis,
                                    @RequestParam("idCabang") Integer idCabang,
                                    RedirectAttributes redirectAttributes) {
        try {
            mobilService.perbarui(idMobil, platNomor, merk, modelMobil, tahun, status, idJenis, idCabang); // Memperbarui data & cabang unit mobil
            redirectAttributes.addFlashAttribute("pesanSukses", "Data unit mobil berhasil diperbarui."); // Pesan sukses
            return "redirect:/jenis-mobil#unit-mobil"; // Kembali ke bagian unit mobil
        } catch (IllegalArgumentException ex) { // Menangkap error validasi atau bentrok plat nomor
            redirectAttributes.addFlashAttribute("pesanError", ex.getMessage()); // Pesan error
            return "redirect:/jenis-mobil?editMobilId=" + idMobil + "#unit-mobil"; // Tetap di mode edit unit mobil
        }
    }

    @PostMapping("/unit/{id}/hapus") // Menangani POST /jenis-mobil/unit/{id}/hapus untuk menghapus unit mobil
    public String hapusUnitMobil(@PathVariable("id") Integer idMobil,
                                 RedirectAttributes redirectAttributes) {
        try {
            mobilService.hapus(idMobil); // Menghapus unit mobil jika tidak terikat transaksi
            redirectAttributes.addFlashAttribute("pesanSukses", "Unit mobil berhasil dihapus."); // Pesan sukses
        } catch (IllegalArgumentException ex) { // Menangkap error jika masih dipakai transaksi
            redirectAttributes.addFlashAttribute("pesanError", ex.getMessage()); // Pesan error
        }
        return "redirect:/jenis-mobil#unit-mobil"; // Kembali ke bagian unit mobil
    }
}