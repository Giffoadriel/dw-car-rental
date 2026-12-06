package com.dwcarrental.service;

import com.dwcarrental.model.Pegawai;
import com.dwcarrental.repository.PegawaiRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class PegawaiService {
    private final PegawaiRepository pegawaiRepository;
    public PegawaiService(PegawaiRepository pegawaiRepository) {
        this.pegawaiRepository = pegawaiRepository;
    }
    public List<Pegawai> ambilSemua() {
        return pegawaiRepository.findAll(Sort.by("idPegawai"));
    }
}