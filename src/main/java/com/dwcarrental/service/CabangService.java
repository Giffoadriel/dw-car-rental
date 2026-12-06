package com.dwcarrental.service;

import com.dwcarrental.model.Cabang;
import com.dwcarrental.repository.CabangRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CabangService {
    private final CabangRepository cabangRepository;
    public CabangService(CabangRepository cabangRepository) {
        this.cabangRepository = cabangRepository;
    }
    public List<Cabang> ambilSemua() {
        return cabangRepository.findAll();
    }
}