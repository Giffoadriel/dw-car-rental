package com.dwcarrental.config;

import com.dwcarrental.model.SesiPegawai;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class SesiAdvice {
    @ModelAttribute("sesi")
    public SesiPegawai sesi(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session == null ? null : (SesiPegawai) session.getAttribute(SesiPegawai.KUNCI);
    }
}