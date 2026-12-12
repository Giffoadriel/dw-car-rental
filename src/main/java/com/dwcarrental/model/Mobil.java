package com.dwcarrental.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "mobil")
public class Mobil {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idMobil;
    private String platNomor;
    private String merk;
    private String model;
    private Integer tahun;
    private String status;
    @ManyToOne
    @JoinColumn(name = "id_jenis")
    private JenisMobil jenisMobil;
    @ManyToOne
    @JoinColumn(name = "id_cabang")
    private Cabang cabang;
    public Integer getIdMobil() {
        return idMobil;
    }
    public void setIdMobil(Integer idMobil) {
        this.idMobil = idMobil;
    }
    public String getPlatNomor() {
        return platNomor;
    }
    public void setPlatNomor(String platNomor) {
        this.platNomor = platNomor;
    }
    public String getMerk() {
        return merk;
    }
    public void setMerk(String merk) {
        this.merk = merk;
    }
    public String getModel() {
        return model;
    }
    public void setModel(String model) {
        this.model = model;
    }
    public Integer getTahun() {
        return tahun;
    }
    public void setTahun(Integer tahun) {
        this.tahun = tahun;
    }
    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }
    public JenisMobil getJenisMobil() {
        return jenisMobil;
    }
    public void setJenisMobil(JenisMobil jenisMobil) {
        this.jenisMobil = jenisMobil;
    }
    public Cabang getCabang() {
        return cabang;
    }
    public void setCabang(Cabang cabang) {
        this.cabang = cabang;
    }
}