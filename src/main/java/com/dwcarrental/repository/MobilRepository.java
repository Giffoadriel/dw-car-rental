package com.dwcarrental.repository;

import com.dwcarrental.model.Mobil;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MobilRepository extends JpaRepository<Mobil, Integer> {
    long countByStatus(String status);
}