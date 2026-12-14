package com.dwcarrental.service;

import com.dwcarrental.model.Mobil;
import com.dwcarrental.model.TransaksiSewa;
import com.dwcarrental.repository.MobilRepository;
import com.dwcarrental.repository.TransaksiRepository;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class PengembalianService {

    private final TransaksiRepository transaksiRepository;
    private final MobilRepository mobilRepository;

    public PengembalianService(TransaksiRepository transaksiRepository,
            MobilRepository mobilRepository) {
        this.transaksiRepository = transaksiRepository;
        this.mobilRepository = mobilRepository;
    }

    public List<TransaksiSewa> ambilTransaksiBerjalan() {
        return transaksiRepository.ambilTransaksiBerjalan();
    }

    public List<TransaksiSewa> ambilSemuaTransaksi() {
        return transaksiRepository.ambilSemuaDenganRelasi();
    }

    public TransaksiSewa ambilDetail(Integer idTransaksi) {
        return transaksiRepository.ambilSemuaDenganRelasi().stream()
                .filter(t -> t.getIdTransaksi().equals(idTransaksi))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Transaksi tidak ditemukan."));
    }

    @Transactional
    public BigDecimal prosesPengembalian(Integer idTransaksi, LocalDateTime tglKembaliAktual) {
        if (tglKembaliAktual == null) {
            throw new IllegalArgumentException("Tanggal dan waktu pengembalian wajib diisi.");
        }

        TransaksiSewa transaksi = ambilDetail(idTransaksi);
        if (!"BERJALAN".equals(transaksi.getStatus())) {
            throw new IllegalArgumentException("Transaksi ini sudah selesai dikembalikan.");
        }
        if (tglKembaliAktual.isBefore(transaksi.getTglPinjam())) {
            throw new IllegalArgumentException("Waktu pengembalian tidak boleh sebelum waktu peminjaman.");
        }

        long menitTerlambat = 0;
        if (tglKembaliAktual.isAfter(transaksi.getTglRencanaKembali())) {
            menitTerlambat = Duration.between(
                    transaksi.getTglRencanaKembali(), tglKembaliAktual).toMinutes();
        }

        // Keterlambatan sebagian hari dihitung satu hari, konsisten dengan perhitungan sewa.
        long hariTerlambat = (menitTerlambat + 1439) / 1440;
        BigDecimal tarifDenda = transaksi.getMobil().getJenisMobil().getTarifDendaPerHari();
        BigDecimal totalDenda = tarifDenda.multiply(BigDecimal.valueOf(hariTerlambat));

        transaksi.setTglKembaliAktual(tglKembaliAktual);
        transaksi.setDenda(totalDenda);
        transaksi.setStatus("SELESAI");
        transaksiRepository.save(transaksi);

        Mobil mobil = transaksi.getMobil();
        mobil.setStatus("TERSEDIA");
        mobilRepository.save(mobil);

        return totalDenda;
    }
}
