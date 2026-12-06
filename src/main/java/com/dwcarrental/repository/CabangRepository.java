package com.dwcarrental.repository;
import com.dwcarrental.model.Cabang;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CabangRepository extends JpaRepository<Cabang, Integer> {
}