package com.dwcarrental.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "jenis_mobil")
public class JenisMobil {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idJenis;
    private String namaJenis;
    private Integer kapasitas;
    private BigDecimal tarifSewaPerHari;
    private BigDecimal tarifDendaPerHari;
    public Integer getIdJenis() {
        return idJenis;
    }
    public void setIdJenis(Integer idJenis) {
        this.idJenis = idJenis;
    }
    public String getNamaJenis() {
        return namaJenis;
    }
    public void setNamaJenis(String namaJenis) {
        this.namaJenis = namaJenis;
    }
    public Integer getKapasitas() {
        return kapasitas;
    }
    public void setKapasitas(Integer kapasitas) {
        this.kapasitas = kapasitas;
    }
    public BigDecimal getTarifSewaPerHari() {
        return tarifSewaPerHari;
    }
    public void setTarifSewaPerHari(BigDecimal tarifSewaPerHari) {
        this.tarifSewaPerHari = tarifSewaPerHari;
    }
    public BigDecimal getTarifDendaPerHari() {
        return tarifDendaPerHari;
    }
    public void setTarifDendaPerHari(BigDecimal tarifDendaPerHari) {
        this.tarifDendaPerHari = tarifDendaPerHari;
    }
}