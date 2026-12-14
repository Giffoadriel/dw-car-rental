package com.dwcarrental.service;

import com.dwcarrental.model.KondisiMobil;
import com.dwcarrental.model.TransaksiSewa;
import com.dwcarrental.repository.KondisiMobilRepository;
import com.dwcarrental.repository.TransaksiRepository;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@Transactional(readOnly = true)
public class InspeksiService {

    private static final long BATAS_FOTO = 5 * 1024 * 1024;
    private final KondisiMobilRepository kondisiRepository;
    private final TransaksiRepository transaksiRepository;
    private final Path folderUpload;

    public InspeksiService(KondisiMobilRepository kondisiRepository,
            TransaksiRepository transaksiRepository,
            @Value("${app.upload-dir:uploads}") String uploadDir) {
        this.kondisiRepository = kondisiRepository;
        this.transaksiRepository = transaksiRepository;
        this.folderUpload = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    public List<KondisiMobil> ambilSemua() {
        return kondisiRepository.ambilSemuaDenganRelasi();
    }

    public List<KondisiMobil> cariBerdasarkanTransaksi(Integer idTransaksi) {
        return kondisiRepository.cariBerdasarkanTransaksi(idTransaksi);
    }

    public List<TransaksiSewa> ambilSemuaTransaksi() {
        return transaksiRepository.ambilSemuaDenganRelasi();
    }

    @Transactional(rollbackFor = Exception.class)
    public void simpanInspeksi(Integer idTransaksi, String tipeCatatan,
            String deskripsi, List<MultipartFile> daftarFoto) throws IOException {

        if (idTransaksi == null) {
            throw new IllegalArgumentException("Transaksi wajib dipilih.");
        }
        if (!"SEBELUM".equals(tipeCatatan) && !"SESUDAH".equals(tipeCatatan)) {
            throw new IllegalArgumentException("Tipe inspeksi harus SEBELUM atau SESUDAH.");
        }
        if (deskripsi == null || deskripsi.trim().isEmpty()) {
            throw new IllegalArgumentException("Deskripsi kondisi mobil wajib diisi.");
        }
        if (deskripsi.trim().length() > 255) {
            throw new IllegalArgumentException("Deskripsi maksimal 255 karakter.");
        }

        List<MultipartFile> fotoValid = new ArrayList<>();
        if (daftarFoto != null) {
            for (MultipartFile foto : daftarFoto) {
                if (foto != null && !foto.isEmpty()) {
                    validasiFoto(foto);
                    fotoValid.add(foto);
                }
            }
        }
        if (fotoValid.isEmpty()) {
            throw new IllegalArgumentException("Unggah minimal satu foto kondisi mobil.");
        }

        TransaksiSewa transaksi = transaksiRepository.findById(idTransaksi)
                .orElseThrow(() -> new IllegalArgumentException("Transaksi tidak ditemukan."));

        String folderTipe = tipeCatatan.toLowerCase();
        Path folderTujuan = folderUpload.resolve("kondisi")
                .resolve(String.valueOf(idTransaksi)).resolve(folderTipe).normalize();
        if (!folderTujuan.startsWith(folderUpload)) {
            throw new IllegalArgumentException("Lokasi penyimpanan foto tidak valid.");
        }
        Files.createDirectories(folderTujuan);

        List<Path> fileTersimpan = new ArrayList<>();
        try {
            for (MultipartFile foto : fotoValid) {
                String namaAsli = foto.getOriginalFilename() == null ? "" : foto.getOriginalFilename();
                String ekstensi = ambilEkstensi(namaAsli);
                String namaFile = UUID.randomUUID().toString() + "." + ekstensi;
                Path tujuan = folderTujuan.resolve(namaFile).normalize();
                if (!tujuan.startsWith(folderTujuan)) {
                    throw new IllegalArgumentException("Nama file tidak valid.");
                }
                try (var inputStream = foto.getInputStream()) {
                    Files.copy(inputStream, tujuan);
                }
                fileTersimpan.add(tujuan);

                String pathRelatif = "kondisi/" + idTransaksi + "/" + folderTipe + "/" + namaFile;
                KondisiMobil kondisi = new KondisiMobil();
                kondisi.setTransaksi(transaksi);
                kondisi.setTipeCatatan(tipeCatatan);
                kondisi.setDeskripsi(deskripsi.trim());
                kondisi.setPathFoto(pathRelatif);
                kondisi.setWaktuCatat(LocalDateTime.now());
                kondisiRepository.save(kondisi);
            }
        } catch (IOException | RuntimeException e) {
            for (Path file : fileTersimpan) {
                try {
                    Files.deleteIfExists(file);
                } catch (IOException ignored) {
                }
            }
            throw e;
        }
    }

    private void validasiFoto(MultipartFile foto) {
        if (foto.getSize() > BATAS_FOTO) {
            throw new IllegalArgumentException("Ukuran setiap foto maksimal 5 MB.");
        }
        String nama = foto.getOriginalFilename() == null ? "" : foto.getOriginalFilename();
        String ekstensi = ambilEkstensi(nama);
        if (!"jpg".equals(ekstensi) && !"jpeg".equals(ekstensi) && !"png".equals(ekstensi)) {
            throw new IllegalArgumentException("Format foto harus JPG, JPEG, atau PNG.");
        }
        String tipeKonten = foto.getContentType();
        if (tipeKonten != null && !tipeKonten.startsWith("image/")) {
            throw new IllegalArgumentException("File yang diunggah harus berupa gambar.");
        }
    }

    private String ambilEkstensi(String namaFile) {
        int titikTerakhir = namaFile.lastIndexOf('.');
        if (titikTerakhir < 0 || titikTerakhir == namaFile.length() - 1) {
            throw new IllegalArgumentException("File foto harus memiliki ekstensi JPG, JPEG, atau PNG.");
        }
        return namaFile.substring(titikTerakhir + 1).toLowerCase();
    }
}