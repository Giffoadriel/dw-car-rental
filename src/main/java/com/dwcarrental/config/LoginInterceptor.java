package com.dwcarrental.config;

import com.dwcarrental.model.SesiPegawai;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

public class LoginInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        SesiPegawai sesi = session == null ? null : (SesiPegawai) session.getAttribute(SesiPegawai.KUNCI);
        if (sesi == null) {
            response.sendRedirect("/login");
            return false;
        }
        if (request.getRequestURI().startsWith("/pegawai") && !sesi.isAdmin()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return false;
        }
        return true;
    }
}