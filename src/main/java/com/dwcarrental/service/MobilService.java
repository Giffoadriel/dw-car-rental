package com.dwcarrental.service;

import com.dwcarrental.model.Mobil;
import com.dwcarrental.repository.MobilRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class MobilService {
    private final MobilRepository mobilRepository;
    public MobilService(MobilRepository mobilRepository) {
        this.mobilRepository = mobilRepository;
    }
    public List<Mobil> cari(Integer idCabang, String status, String kata) {
        return mobilRepository.findAll(Sort.by("idMobil")).stream()
                .filter(m -> idCabang == null || m.getCabang().getIdCabang().equals(idCabang))
                .filter(m -> status == null || status.isBlank() || m.getStatus().equals(status))
                .filter(m -> kata == null || kata.isBlank()
                        || m.getPlatNomor().toLowerCase().contains(kata.trim().toLowerCase()))
                .toList();
    }
    public long hitung(String status) {
        return mobilRepository.countByStatus(status);
    }
}