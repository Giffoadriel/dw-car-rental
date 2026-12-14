package com.dwcarrental.repository;

import com.dwcarrental.model.Mobil;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MobilRepository extends JpaRepository<Mobil, Integer> {

    long countByStatus(String status); // Menghitung jumlah mobil berdasarkan status

    boolean existsByPlatNomorIgnoreCase(String platNomor); // Mengecek duplikasi plat nomor saat tambah unit baru

    boolean existsByPlatNomorIgnoreCaseAndIdMobilNot(String platNomor, Integer idMobil); // Mengecek duplikasi plat nomor pada unit lain saat edit

    @Query("""
            SELECT m FROM Mobil m
            JOIN FETCH m.jenisMobil jm
            JOIN FETCH m.cabang c
            WHERE (:kata IS NULL OR :kata = '' OR LOWER(m.platNomor) LIKE LOWER(CONCAT('%', :kata, '%')))
              AND (:idCabang IS NULL OR c.idCabang = :idCabang)
              AND (:status IS NULL OR :status = '' OR m.status = :status)
            ORDER BY m.idMobil ASC
            """)
    List<Mobil> cariDenganFilter(
            @Param("kata") String kata, // Kata kunci plat nomor
            @Param("idCabang") Integer idCabang, // Filter ID cabang
            @Param("status") String status // Filter status mobil
    ); // Mengambil daftar mobil beserta jenis & cabang sesuai filter
}