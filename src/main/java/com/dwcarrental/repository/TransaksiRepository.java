package com.dwcarrental.repository;

import com.dwcarrental.model.TransaksiSewa;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TransaksiRepository extends JpaRepository<TransaksiSewa, Integer> {

    @Query("""
            SELECT t FROM TransaksiSewa t
            JOIN FETCH t.member
            JOIN FETCH t.mobil m
            JOIN FETCH m.jenisMobil
            JOIN FETCH m.cabang
            JOIN FETCH t.pegawai
            ORDER BY t.idTransaksi DESC
            """)
    List<TransaksiSewa> ambilSemuaDenganRelasi();

    @Query("""
            SELECT t FROM TransaksiSewa t
            JOIN FETCH t.member
            JOIN FETCH t.mobil m
            JOIN FETCH m.jenisMobil
            JOIN FETCH m.cabang
            JOIN FETCH t.pegawai
            WHERE t.status = 'BERJALAN'
            ORDER BY t.tglRencanaKembali ASC
            """)
    List<TransaksiSewa> ambilTransaksiBerjalan();

    @Query("""
            SELECT COUNT(t) FROM TransaksiSewa t
            WHERE t.mobil.idMobil = :idMobil
              AND t.status = 'BERJALAN'
              AND t.tglPinjam < :tglKembali
              AND t.tglRencanaKembali > :tglPinjam
            """)
    long hitungJadwalBentrok(
            @Param("idMobil") Integer idMobil,
            @Param("tglPinjam") LocalDateTime tglPinjam,
            @Param("tglKembali") LocalDateTime tglKembali
    );
}
