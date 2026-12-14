package com.dwcarrental.service;

import com.dwcarrental.model.Member; // Mengimpor entitas Member
import com.dwcarrental.repository.MemberRepository; // Mengimpor MemberRepository
import java.time.LocalDate; // Mengimpor LocalDate untuk tanggal daftar default
import java.util.List; // Mengimpor List untuk daftar data
import org.springframework.dao.DataIntegrityViolationException; // Mengimpor exception pelanggaran foreign key di database
import org.springframework.data.domain.Sort; // Mengimpor Sort untuk pengurutan
import org.springframework.stereotype.Service; // Menandai class sebagai Spring Service
import org.springframework.transaction.annotation.Transactional; // Mengelola transaksi database

@Service // Mendaftarkan MemberService sebagai bean Spring
@Transactional(readOnly = true) // Membaca data secara read-only secara default
public class MemberService {

    private final MemberRepository memberRepository; // Repository akses data member

    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository; // Menyuntikkan MemberRepository via constructor
    }

    public List<Member> ambilSemua() {
        return memberRepository.findAll(Sort.by("nama")); // Mengambil seluruh data member terurut nama
    }

    public Member ambilBerdasarkanId(Integer idMember) {
        return memberRepository.findById(idMember) // Mencari member berdasarkan ID
                .orElseThrow(() -> new IllegalArgumentException("Data member tidak ditemukan.")); // Melempar error jika ID tidak ada
    }

    @Transactional // Membuka transaksi tulis untuk menyimpan member baru
    public void simpanBaru(String nama, String noIdentitas, String telepon,
                           String email, String alamat, LocalDate tglDaftar) {
        String namaBersih = wajibDiisi(nama, "Nama member wajib diisi."); // Validasi nama wajib diisi
        String identitasBersih = wajibDiisi(noIdentitas, "Nomor identitas wajib diisi."); // Validasi nomor identitas wajib diisi
        String teleponBersih = wajibDiisi(telepon, "Nomor telepon wajib diisi."); // Validasi telepon wajib diisi

        if (memberRepository.existsByNoIdentitas(identitasBersih)) { // Mencegah duplikasi nomor identitas
            throw new IllegalArgumentException("Nomor identitas sudah terdaftar pada member lain.");
        }

        Member member = new Member(); // Membuat objek entitas Member baru
        member.setNama(namaBersih); // Mengisi nama member
        member.setNoIdentitas(identitasBersih); // Mengisi nomor identitas
        member.setTelepon(teleponBersih); // Mengisi nomor telepon
        member.setEmail(kosongKeNull(email)); // Mengisi email atau null jika kosong
        member.setAlamat(kosongKeNull(alamat)); // Mengisi alamat atau null jika kosong
        member.setTglDaftar(tglDaftar != null ? tglDaftar : LocalDate.now()); // Memakai tanggal input atau hari ini jika kosong

        memberRepository.save(member); // Menyimpan member baru ke database
    }

    @Transactional // Membuka transaksi tulis untuk memperbarui data member
    public void perbarui(Integer idMember, String nama, String noIdentitas, String telepon,
                         String email, String alamat, LocalDate tglDaftar) {
        String namaBersih = wajibDiisi(nama, "Nama member wajib diisi."); // Validasi nama wajib diisi
        String identitasBersih = wajibDiisi(noIdentitas, "Nomor identitas wajib diisi."); // Validasi nomor identitas wajib diisi
        String teleponBersih = wajibDiisi(telepon, "Nomor telepon wajib diisi."); // Validasi telepon wajib diisi

        if (memberRepository.existsByNoIdentitasAndIdMemberNot(identitasBersih, idMember)) { // Mengecek bentrok nomor identitas dengan member lain
            throw new IllegalArgumentException("Nomor identitas sudah digunakan oleh member lain.");
        }

        Member member = ambilBerdasarkanId(idMember); // Mengambil data member yang akan diperbarui
        member.setNama(namaBersih); // Memperbarui nama member
        member.setNoIdentitas(identitasBersih); // Memperbarui nomor identitas member
        member.setTelepon(teleponBersih); // Memperbarui nomor telepon member
        member.setEmail(kosongKeNull(email)); // Memperbarui email member
        member.setAlamat(kosongKeNull(alamat)); // Memperbarui alamat member
        if (tglDaftar != null) { // Memperbarui tanggal daftar jika diisi
            member.setTglDaftar(tglDaftar);
        }

        memberRepository.save(member); // Menyimpan perubahan data member ke database
    }

    @Transactional // Membuka transaksi tulis untuk menghapus member sambil mempertahankan riwayat transaksi
    public void hapus(Integer idMember) {
        Member member = ambilBerdasarkanId(idMember); // Memastikan member ada sebelum dihapus

        try {
            memberRepository.delete(member); // Menghapus data member (id_member pada transaksi_sewa menjadi NULL jika FK ON DELETE SET NULL)
            memberRepository.flush(); // Mengeksekusi delete sebelum transaksi commit
        } catch (DataIntegrityViolationException ex) { // Ditangkap jika foreign key di database belum mengizinkan delete
            throw new IllegalArgumentException(
                    "Member tidak dapat dihapus karena constraint foreign key di database belum mengizinkan penghapusan.");
        }
    }

    private String wajibDiisi(String nilai, String pesanError) {
        if (nilai == null || nilai.trim().isEmpty()) { // Mengecek null atau string kosong/spasi saja
            throw new IllegalArgumentException(pesanError);
        }
        return nilai.trim(); // Mengembalikan teks yang sudah di-trim
    }

    private String kosongKeNull(String nilai) {
        if (nilai == null || nilai.trim().isEmpty()) { // Mengubah string kosong menjadi null untuk kolom opsional
            return null;
        }
        return nilai.trim(); // Mengembalikan teks yang sudah di-trim
    }
}