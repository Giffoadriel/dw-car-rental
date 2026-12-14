package com.dwcarrental.service;

import com.dwcarrental.model.Member;
import com.dwcarrental.model.Mobil;
import com.dwcarrental.model.Pegawai;
import com.dwcarrental.model.TransaksiSewa;
import com.dwcarrental.repository.MemberRepository;
import com.dwcarrental.repository.MobilRepository;
import com.dwcarrental.repository.PegawaiRepository;
import com.dwcarrental.repository.TransaksiRepository;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class TransaksiService {

    private final TransaksiRepository transaksiRepository;
    private final MemberRepository memberRepository;
    private final MobilRepository mobilRepository;
    private final PegawaiRepository pegawaiRepository;

    public TransaksiService(TransaksiRepository transaksiRepository,
            MemberRepository memberRepository, MobilRepository mobilRepository,
            PegawaiRepository pegawaiRepository) {
        this.transaksiRepository = transaksiRepository;
        this.memberRepository = memberRepository;
        this.mobilRepository = mobilRepository;
        this.pegawaiRepository = pegawaiRepository;
    }

    public List<TransaksiSewa> ambilSemua() {
        return transaksiRepository.ambilSemuaDenganRelasi();
    }

    public List<Member> ambilSemuaMember() {
        return memberRepository.findAll(Sort.by("nama"));
    }

    public List<Mobil> ambilMobilTersedia() {
        return mobilRepository.findAll(Sort.by("platNomor")).stream()
                .filter(mobil -> "TERSEDIA".equals(mobil.getStatus()))
                .toList();
    }

    @Transactional
    public void buatTransaksi(Integer idMember, Integer idMobil, Integer idPegawai,
            LocalDateTime tglPinjam, LocalDateTime tglRencanaKembali) {

        if (tglPinjam == null || tglRencanaKembali == null) {
            throw new IllegalArgumentException("Tanggal dan waktu peminjaman wajib diisi.");
        }
        if (!tglRencanaKembali.isAfter(tglPinjam)) {
            throw new IllegalArgumentException("Waktu pengembalian harus setelah waktu peminjaman.");
        }

        Member member = memberRepository.findById(idMember)
                .orElseThrow(() -> new IllegalArgumentException("Member tidak ditemukan."));
        Mobil mobil = mobilRepository.findById(idMobil)
                .orElseThrow(() -> new IllegalArgumentException("Mobil tidak ditemukan."));
        Pegawai pegawai = pegawaiRepository.findById(idPegawai)
                .orElseThrow(() -> new IllegalArgumentException("Pegawai tidak ditemukan."));

        if (!"TERSEDIA".equals(mobil.getStatus())) {
            throw new IllegalArgumentException("Mobil yang dipilih sedang tidak tersedia.");
        }

        long jadwalBentrok = transaksiRepository.hitungJadwalBentrok(
                idMobil, tglPinjam, tglRencanaKembali);
        if (jadwalBentrok > 0) {
            throw new IllegalArgumentException("Mobil sudah memiliki transaksi pada rentang waktu tersebut.");
        }

        long jumlahMenit = Duration.between(tglPinjam, tglRencanaKembali).toMinutes();
        long jumlahHari = Math.max(1, (jumlahMenit + 1439) / 1440);
        BigDecimal tarif = mobil.getJenisMobil().getTarifSewaPerHari();
        BigDecimal totalSewa = tarif.multiply(BigDecimal.valueOf(jumlahHari));

        TransaksiSewa transaksi = new TransaksiSewa();
        transaksi.setMember(member);
        transaksi.setMobil(mobil);
        transaksi.setPegawai(pegawai);
        transaksi.setTglPinjam(tglPinjam);
        transaksi.setTglRencanaKembali(tglRencanaKembali);
        transaksi.setTotalSewa(totalSewa);
        transaksi.setDenda(BigDecimal.ZERO);
        transaksiRepository.save(transaksi);

        mobil.setStatus("DISEWA");
        mobilRepository.save(mobil);
    }
}
