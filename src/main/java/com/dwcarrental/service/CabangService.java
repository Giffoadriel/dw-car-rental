package com.dwcarrental.service;

import com.dwcarrental.model.Cabang; // Mengimpor entitas Cabang
import com.dwcarrental.repository.CabangRepository; // Mengimpor repository Cabang
import java.util.List; // Mengimpor List untuk menampung daftar cabang
import org.springframework.stereotype.Service; // Mengimpor anotasi @Service
import org.springframework.transaction.annotation.Transactional; // Mengimpor manajemen transaksi Spring

@Service // Menandai kelas sebagai service bean di Spring
@Transactional(readOnly = true) // Mengatur transaksi read-only untuk operasi pembacaan data
public class CabangService {

    private final CabangRepository cabangRepository; // Repository akses data tabel cabang

    public CabangService(CabangRepository cabangRepository) {
        this.cabangRepository = cabangRepository; // Menyuntikkan CabangRepository lewat constructor
    }

    public List<Cabang> ambilSemua() {
        return cabangRepository.findAllByOrderByNamaCabangAsc(); // Mengambil semua cabang terurut berdasarkan nama cabang
    }
}