package com.dwcarrental.config;

import com.dwcarrental.model.SesiPegawai; // Mengimpor kunci dan tipe data sesi pegawai
import jakarta.servlet.http.HttpServletRequest; // Mengimpor objek request HTTP
import jakarta.servlet.http.HttpServletResponse; // Mengimpor objek response HTTP
import jakarta.servlet.http.HttpSession; // Mengimpor HttpSession untuk membaca sesi login
import org.springframework.web.servlet.HandlerInterceptor; // Mengimpor antarmuka interceptor Spring MVC

public class LoginInterceptor implements HandlerInterceptor {

    @Override // Menjalankan pengecekan sebelum controller memproses request
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {
        HttpSession session = request.getSession(false); // Mengambil session yang sudah ada tanpa membuat session baru
        Object rawSesi = session == null ? null : session.getAttribute(SesiPegawai.KUNCI); // Membaca atribut sesi dari session
        SesiPegawai sesi = rawSesi instanceof SesiPegawai castSesi ? castSesi : null; // Memastikan tipe objek sesuai SesiPegawai

        String contextPath = request.getContextPath(); // Mengambil context path aplikasi bila ada
        String safeContextPath = contextPath == null ? "" : contextPath; // Menjaga context path tetap non-null

        if (sesi == null) { // Jika belum memiliki sesi aktif
            response.sendRedirect(safeContextPath + "/login"); // Mengarahkan ke halaman login
            return false; // Menghentikan request agar tidak masuk ke controller
        }

        String requestUri = request.getRequestURI(); // Mengambil URI yang diminta pengguna
        String path = !safeContextPath.isEmpty() && requestUri.startsWith(safeContextPath)
                ? requestUri.substring(safeContextPath.length()) // Membuang awalan context path agar pencocokan rute akurat
                : requestUri; // Menggunakan URI langsung bila tanpa context path

        if (path.startsWith("/pegawai") && !sesi.isAdmin()) { // Membatasi akses rute /pegawai hanya untuk role ADMIN
            response.sendError(HttpServletResponse.SC_FORBIDDEN); // Mengembalikan status 403 Forbidden jika bukan ADMIN
            return false; // Menghentikan request non-admin ke rute /pegawai
        }

        if (path.startsWith("/cabang") && !"GET".equalsIgnoreCase(request.getMethod()) && !sesi.isAdmin()) { // Membatasi perubahan data cabang hanya untuk ADMIN
            response.sendError(HttpServletResponse.SC_FORBIDDEN); // Mengembalikan status 403 Forbidden jika non-admin mengirim POST/perubahan cabang
            return false; // Menghentikan request non-admin
        }

        return true; // Mengizinkan request lanjut ke controller tujuan
    }
}