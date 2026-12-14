package com.dwcarrental.service;

import com.dwcarrental.model.Mobil; // Mengimpor entitas Mobil
import com.dwcarrental.repository.MobilRepository; // Mengimpor repository Mobil
import java.util.List; // Mengimpor List untuk hasil pencarian mobil
import org.springframework.data.domain.Sort; // Mengimpor Sort untuk pengurutan data awal
import org.springframework.stereotype.Service; // Mengimpor anotasi @Service
import org.springframework.transaction.annotation.Transactional; // Mengimpor anotasi transaksi Spring

@Service // Menandai kelas sebagai service bean di Spring
@Transactional(readOnly = true) // Menjaga sesi JPA aktif saat membaca relasi pada operasi read
public class MobilService {

    private final MobilRepository mobilRepository; // Repository akses data tabel mobil

    public MobilService(MobilRepository mobilRepository) {
        this.mobilRepository = mobilRepository; // Menyuntikkan MobilRepository lewat constructor
    }

    public List<Mobil> cari(Integer idCabang, String status, String kata) {
        String statusBersih = normalisasiInput(status); // Membersihkan spasi/string kosong pada filter status
        String kataBersih = normalisasiInput(kata); // Membersihkan spasi/string kosong pada kata kunci plat nomor

        return mobilRepository.findAll(Sort.by("idMobil")).stream() // Mengambil semua mobil terurut berdasarkan idMobil
                .filter(m -> idCabang == null // Lolos jika filter cabang tidak dipilih
                        || (m.getCabang() != null && idCabang.equals(m.getCabang().getIdCabang()))) // Cocokkan ID cabang secara aman
                .filter(m -> statusBersih == null // Lolos jika filter status tidak dipilih
                        || statusBersih.equalsIgnoreCase(m.getStatus())) // Cocokkan status mobil tanpa sensitif huruf besar/kecil
                .filter(m -> kataBersih == null // Lolos jika kata kunci pencarian kosong
                        || (m.getPlatNomor() != null
                                && m.getPlatNomor().toLowerCase().contains(kataBersih.toLowerCase()))) // Cocokkan substring plat nomor
                .toList(); // Mengumpulkan hasil filter menjadi List
    }

    public long hitung(String status) {
        if (status == null || status.isBlank()) {
            return 0L; // Mengembalikan 0 jika status tidak valid/kosong
        }
        return mobilRepository.countByStatus(status.trim()); // Menghitung jumlah mobil berdasarkan status di database
    }

    private String normalisasiInput(String nilai) {
        if (nilai == null) {
            return null; // Mengembalikan null jika parameter memang null
        }
        String hasil = nilai.trim(); // Menghapus spasi di awal dan akhir teks
        return hasil.isEmpty() ? null : hasil; // Mengubah string kosong menjadi null agar filter diabaikan
    }
}