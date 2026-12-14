package com.dwcarrental.repository;

import com.dwcarrental.model.JenisMobil; // Mengimpor entitas JenisMobil
import java.util.List; // Mengimpor List untuk hasil query
import org.springframework.data.domain.Sort; // Mengimpor Sort untuk pengurutan data
import org.springframework.data.jpa.repository.JpaRepository; // Mengimpor operasi CRUD dasar Spring Data JPA

public interface JenisMobilRepository extends JpaRepository<JenisMobil, Integer> {

    List<JenisMobil> findAll(Sort sort); // Mengambil seluruh jenis mobil dengan urutan tertentu

    boolean existsByNamaJenisIgnoreCase(String namaJenis); // Mengecek duplikasi nama jenis mobil saat tambah baru

    boolean existsByNamaJenisIgnoreCaseAndIdJenisNot(String namaJenis, Integer idJenis); // Mengecek duplikasi nama jenis mobil pada data lain saat edit
}