package com.dwcarrental.config;

import org.springframework.context.annotation.Configuration; // Menandai kelas konfigurasi Spring MVC
import org.springframework.web.servlet.config.annotation.InterceptorRegistry; // Mengimpor registry pendaftaran interceptor
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer; // Mengimpor antarmuka kustomisasi konfigurasi MVC

@Configuration // Mengaktifkan konfigurasi MVC saat aplikasi berjalan
public class WebConfig implements WebMvcConfigurer {

    @Override // Mendaftarkan LoginInterceptor ke alur request aplikasi
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new LoginInterceptor()) // Mendaftarkan interceptor pengecekan sesi dan hak akses
                .addPathPatterns("/**") // Menerapkan pengecekan ke seluruh rute aplikasi
                .excludePathPatterns(
                        "/login", // Mengecualikan rute /login utama
                        "/login/**", // Mengecualikan seluruh sub-rute login (/login/admin, /login/petugas, dll.) agar tidak terjadi loop redirect
                        "/css/**", // Mengecualikan file CSS statis
                        "/js/**", // Mengecualikan file JavaScript statis
                        "/images/**", // Mengecualikan folder gambar statis
                        "/error", // Mengecualikan rute error bawaan Spring
                        "/favicon.ico" // Mengecualikan permintaan ikon browser
                );
    }
}