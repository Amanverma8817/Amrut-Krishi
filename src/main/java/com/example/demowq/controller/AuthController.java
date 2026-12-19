package com.example.demowq.controller;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demowq.model.AppUser;
import com.example.demowq.repository.AppUserRepository;

@Controller
public class AuthController {

    private final AppUserRepository userRepository;
    private final PasswordEncoder encoder;

    @Value("${app.admin.username}")
    private String adminUsername;

    public AuthController(AppUserRepository userRepository, PasswordEncoder encoder) {
        this.userRepository = userRepository;
        this.encoder = encoder;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registerForm() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String name,
                           @RequestParam String phone,
                           @RequestParam String username,
                           @RequestParam String password,
                           @RequestParam(required = false) String agree,
                           Model model) {

        String email = username.trim().toLowerCase();
        String error = null;

        if (name.isBlank() || name.length() > 80) {
            error = "कृपया सही नाम लिखिए।";
        } else if (!phone.matches("\\d{10}")) {
            error = "मोबाइल नंबर ठीक 10 अंकों का होना चाहिए।";
        } else if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$") || email.length() > 120) {
            error = "कृपया सही ईमेल लिखिए।";
        } else if (password.length() < 8 || password.length() > 72) {
            error = "पासवर्ड कम से कम 8 अक्षरों का होना चाहिए।";
        } else if (agree == null) {
            error = "आगे बढ़ने के लिए नियम और शर्तें मानना ज़रूरी है।";
        } else if (email.equals(adminUsername) || userRepository.existsByUsername(email)) {
            error = "यह ईमेल पहले से रजिस्टर है।";
        }

        if (error != null) {
            model.addAttribute("error", error);
            model.addAttribute("fName", name);
            model.addAttribute("fPhone", phone);
            model.addAttribute("fEmail", username);
            return "register";
        }

        AppUser u = new AppUser();
        u.setName(name.trim());
        u.setPhone(phone);
        u.setUsername(email);
        u.setPasswordHash(encoder.encode(password));
        userRepository.save(u);

        return "redirect:/login?registered";
    }

    @GetMapping("/terms")
    public String terms() {
        return "terms";
    }
}