package com.dwcarrental.repository;

import com.dwcarrental.model.Cabang; // Mengimpor entitas Cabang
import java.util.List; // Mengimpor List untuk hasil query
import org.springframework.data.jpa.repository.JpaRepository; // Mengimpor JpaRepository dasar

public interface CabangRepository extends JpaRepository<Cabang, Integer> {

    List<Cabang> findAllByOrderByNamaCabangAsc(); // Mengambil semua cabang terurut berdasarkan nama cabang
}