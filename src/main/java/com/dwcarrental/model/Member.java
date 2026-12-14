package com.dwcarrental.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "member")
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_member")
    private Integer idMember;

    @Column(name = "nama", length = 100, nullable = false)
    private String nama;

    @Column(name = "no_identitas", length = 30, nullable = false, unique = true)
    private String noIdentitas;

    @Column(name = "telepon", length = 20, nullable = false)
    private String telepon;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "alamat", length = 255)
    private String alamat;

    @Column(name = "tgl_daftar", nullable = false)
    private LocalDate tglDaftar;

    public Integer getIdMember() {
        return idMember;
    }

    public String getNama() {
        return nama;
    }

    public String getNoIdentitas() {
        return noIdentitas;
    }

    public String getTelepon() {
        return telepon;
    }

    public String getEmail() {
        return email;
    }

    public String getAlamat() {
        return alamat;
    }

    public LocalDate getTglDaftar() {
        return tglDaftar;
    }
}
