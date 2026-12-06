package com.dwcarrental.service;

import com.dwcarrental.model.Pegawai;
import com.dwcarrental.repository.PegawaiRepository;
import java.util.Optional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final PegawaiRepository pegawaiRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    public AuthService(PegawaiRepository pegawaiRepository) {
        this.pegawaiRepository = pegawaiRepository;
    }
    public Optional<Pegawai> login(String username, String password) {
        return pegawaiRepository.findByUsername(username.trim())
                .filter(p -> passwordEncoder.matches(password, p.getPasswordHash()));
    }
}