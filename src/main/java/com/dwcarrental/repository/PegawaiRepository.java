package com.dwcarrental.repository;

import com.dwcarrental.model.Pegawai; // Mengimpor entitas Pegawai
import java.util.Optional; // Mengimpor Optional untuk hasil pencarian yang aman dari null
import org.springframework.data.jpa.repository.JpaRepository; // Mengimpor repositori dasar Spring Data JPA

public interface PegawaiRepository extends JpaRepository<Pegawai, Integer> { // Repositori CRUD standar untuk Pegawai dengan ID Integer

    Optional<Pegawai> findByUsername(String username); // Mencari data pegawai berdasarkan username
}