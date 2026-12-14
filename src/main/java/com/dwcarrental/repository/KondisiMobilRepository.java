package com.dwcarrental.repository;

import com.dwcarrental.model.KondisiMobil;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface KondisiMobilRepository extends JpaRepository<KondisiMobil, Integer> {

    @Query("""
            SELECT k FROM KondisiMobil k
            JOIN FETCH k.transaksi t
            JOIN FETCH t.mobil m
            JOIN FETCH t.member
            ORDER BY k.waktuCatat DESC, k.idKondisi DESC
            """)
    List<KondisiMobil> ambilSemuaDenganRelasi();

    @Query("""
            SELECT k FROM KondisiMobil k
            JOIN FETCH k.transaksi t
            JOIN FETCH t.mobil m
            JOIN FETCH t.member
            WHERE t.idTransaksi = :idTransaksi
            ORDER BY k.waktuCatat DESC, k.idKondisi DESC
            """)
    List<KondisiMobil> cariBerdasarkanTransaksi(@Param("idTransaksi") Integer idTransaksi);
}
