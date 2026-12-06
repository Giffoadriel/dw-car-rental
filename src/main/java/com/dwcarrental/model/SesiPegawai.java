package com.dwcarrental.model;

public class SesiPegawai {
    public static final String KUNCI = "sesiPegawai";
    private final Integer idPegawai;
    private final String nama;
    private final String role;
    public SesiPegawai(Integer idPegawai, String nama, String role) {
        this.idPegawai = idPegawai;
        this.nama = nama;
        this.role = role;
    }
    public Integer getIdPegawai() {
        return idPegawai;
    }
    public String getNama() {
        return nama;
    }
    public String getRole() {
        return role;
    }
    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }
}