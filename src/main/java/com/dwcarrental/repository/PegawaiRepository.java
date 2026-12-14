package com.dwcarrental.repository;

import com.dwcarrental.model.Pegawai; // Mengimpor entitas Pegawai
import java.util.List; // Mengimpor List untuk hasil query
import java.util.Optional; // Mengimpor Optional untuk hasil pencarian tunggal pegawai
import org.springframework.data.jpa.repository.JpaRepository; // Mengimpor JpaRepository dasar

public interface PegawaiRepository extends JpaRepository<Pegawai, Integer> {

    Optional<Pegawai> findByUsername(String username); // Mencari data pegawai berdasarkan username untuk proses login

    List<Pegawai> findAllByOrderByIdPegawaiAsc(); // Mengambil seluruh pegawai terurut berdasarkan ID

    boolean existsByUsernameIgnoreCase(String username); // Mengecek duplikasi username saat tambah pegawai baru

    boolean existsByUsernameIgnoreCaseAndIdPegawaiNot(String username, Integer idPegawai); // Mengecek duplikasi username pada pegawai lain saat edit
}