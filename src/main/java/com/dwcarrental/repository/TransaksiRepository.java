package com.dwcarrental.repository;

import java.time.LocalDateTime; // Mengimpor entitas TransaksiSewa
import java.util.List; // Mengimpor LocalDateTime untuk pengecekan rentang waktu

import org.springframework.data.jpa.repository.JpaRepository; // Mengimpor List untuk hasil query
import org.springframework.data.jpa.repository.Query; // Mengimpor operasi CRUD dasar Spring Data JPA
import org.springframework.data.repository.query.Param; // Mengimpor anotasi JPQL custom query

import com.dwcarrental.model.TransaksiSewa; // Mengimpor anotasi parameter query

public interface TransaksiRepository extends JpaRepository<TransaksiSewa, Integer> {

    @Query("""
            SELECT t FROM TransaksiSewa t
            LEFT JOIN FETCH t.member
            JOIN FETCH t.mobil m
            JOIN FETCH m.jenisMobil
            JOIN FETCH m.cabang
            JOIN FETCH t.pegawai
            ORDER BY t.idTransaksi DESC
            """) // LEFT JOIN FETCH agar transaksi tetap muncul meski member sudah dihapus
    List<TransaksiSewa> ambilSemuaDenganRelasi();

    @Query("""
            SELECT COUNT(t) FROM TransaksiSewa t
            WHERE t.mobil.idMobil = :idMobil
              AND t.status = 'BERJALAN'
              AND t.tglPinjam < :tglKembali
              AND t.tglRencanaKembali > :tglPinjam
            """) // Menghitung transaksi aktif yang jadwalnya bentrok pada mobil yang sama
    long hitungJadwalBentrok(
            @Param("idMobil") Integer idMobil,
            @Param("tglPinjam") LocalDateTime tglPinjam,
            @Param("tglKembali") LocalDateTime tglKembali
    );

    //mengambil transaksi yang masih berjalan untuk proses pengembalian
    @Query("""
        SELECT t FROM TransaksiSewa t
        LEFT JOIN FETCH t.member
        JOIN FETCH t.mobil m
        JOIN FETCH m.jenisMobil
        JOIN FETCH m.cabang
        JOIN FETCH t.pegawai
        WHERE t.status = 'BERJALAN'
        ORDER BY t.tglRencanaKembali ASC
        """)
    List<TransaksiSewa> ambilTransaksiBerjalan();
    
    boolean existsByMember_IdMember(Integer idMember); // Mengecek apakah member masih terhubung dengan transaksi sewa
}