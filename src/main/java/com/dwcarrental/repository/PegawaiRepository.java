package com.dwcarrental.repository;

import com.dwcarrental.model.Pegawai;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PegawaiRepository extends JpaRepository<Pegawai, Integer> {
    Optional<Pegawai> findByUsername(String username);
}