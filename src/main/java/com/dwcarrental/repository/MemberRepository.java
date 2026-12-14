package com.dwcarrental.repository;

import com.dwcarrental.model.Member; // Mengimpor entitas Member
import org.springframework.data.jpa.repository.JpaRepository; // Mengimpor operasi CRUD dasar Spring Data JPA

public interface MemberRepository extends JpaRepository<Member, Integer> {

    boolean existsByNoIdentitas(String noIdentitas); // Mengecek apakah nomor identitas sudah dipakai member mana pun

    boolean existsByNoIdentitasAndIdMemberNot(String noIdentitas, Integer idMember); // Mengecek duplikasi nomor identitas pada member lain saat edit
}