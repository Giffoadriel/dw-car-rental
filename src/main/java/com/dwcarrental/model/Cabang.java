package com.dwcarrental.model;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
@Entity
@Table(name = "cabang")
public class Cabang {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idCabang;
    private String namaCabang;
    private String alamat;
    private String telepon;
    public Integer getIdCabang() {
        return idCabang;
    }
    public void setIdCabang(Integer idCabang) {
        this.idCabang = idCabang;
    }
    public String getNamaCabang() {
        return namaCabang;
    }
    public void setNamaCabang(String namaCabang) {
        this.namaCabang = namaCabang;
    }
    public String getAlamat() {
        return alamat;
    }
    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }
    public String getTelepon() {
        return telepon;
    }
    public void setTelepon(String telepon) {
        this.telepon = telepon;
    }
}