package com.dwcarrental.controller;

import com.dwcarrental.model.Pegawai;
import com.dwcarrental.model.SesiPegawai;
import com.dwcarrental.service.AuthService;
import jakarta.servlet.http.HttpSession;
import java.util.Optional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {
    private final AuthService authService;
    public LoginController(AuthService authService) {
        this.authService = authService;
    }
    @GetMapping("/login")
    public String formLogin(HttpSession session) {
        if (session.getAttribute(SesiPegawai.KUNCI) != null) {
            return "redirect:/";
        }
        return "auth/login";
    }
    @PostMapping("/login")
    public String proses(@RequestParam("username") String username,
                         @RequestParam("password") String password,
                         HttpSession session, Model model) {
        Optional<Pegawai> hasil = authService.login(username, password);
        if (hasil.isEmpty()) {
            model.addAttribute("error", "Username atau password salah");
            model.addAttribute("username", username);
            return "auth/login";
        }
        Pegawai p = hasil.get();
        session.setAttribute(SesiPegawai.KUNCI, new SesiPegawai(p.getIdPegawai(), p.getNama(), p.getRole()));
        return "redirect:/";
    }
    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}