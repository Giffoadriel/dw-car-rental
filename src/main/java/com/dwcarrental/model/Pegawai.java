package com.dwcarrental.model;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
@Entity
@Table(name = "pegawai")
public class Pegawai {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idPegawai;
    private String nama;
    private String username;
    private String passwordHash;
    private String role;
    @ManyToOne
    @JoinColumn(name = "id_cabang")
    private Cabang cabang;
    public Integer getIdPegawai() {
        return idPegawai;
    }
    public String getNama() {
        return nama;
    }
    public String getUsername() {
        return username;
    }
    public String getPasswordHash() {
        return passwordHash;
    }
    public String getRole() {
        return role;
    }
    public Cabang getCabang() {
        return cabang;
    }
}