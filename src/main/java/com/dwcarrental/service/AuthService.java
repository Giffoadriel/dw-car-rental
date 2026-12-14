package com.dwcarrental.service;

import com.dwcarrental.model.Pegawai; // Mengimpor entitas Pegawai
import com.dwcarrental.repository.PegawaiRepository; // Mengimpor repository pencarian data pegawai
import java.util.Optional; // Mengimpor Optional untuk hasil autentikasi aman
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; // Mengimpor encoder verifikasi hash BCrypt
import org.springframework.stereotype.Service; // Mengimpor anotasi @Service Spring

@Service // Menandai kelas sebagai service autentikasi di Spring
public class AuthService {

    private final PegawaiRepository pegawaiRepository; // Repository akses tabel pegawai
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder(); // Encoder untuk mencocokkan password dengan hash BCrypt

    public AuthService(PegawaiRepository pegawaiRepository) {
        this.pegawaiRepository = pegawaiRepository; // Menyuntikkan PegawaiRepository lewat constructor
    }

    public Optional<Pegawai> login(String username, String password) {
        if (username == null || password == null) { // Menolak input null lebih awal agar aman dari NullPointerException
            return Optional.empty(); // Mengembalikan Optional kosong jika input tidak valid
        }

        String cleanUsername = username.trim(); // Menghapus spasi depan/belakang pada username
        if (cleanUsername.isEmpty() || password.isEmpty()) { // Memastikan username dan password tidak kosong
            return Optional.empty(); // Mengembalikan Optional kosong jika kredensial kosong
        }

        return pegawaiRepository.findByUsername(cleanUsername) // Mencari data pegawai berdasarkan username
                .filter(pegawai -> pegawai.getPasswordHash() != null && !pegawai.getPasswordHash().isBlank()) // Memastikan hash password tersedia
                .filter(pegawai -> passwordEncoder.matches(password, pegawai.getPasswordHash())); // Memverifikasi password mentah terhadap hash BCrypt
    }
}