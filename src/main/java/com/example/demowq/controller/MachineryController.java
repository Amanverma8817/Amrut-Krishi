package com.example.demowq.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demowq.repository.MachineryRepository;
import com.example.demowq.service.UnlockService;

import jakarta.servlet.http.HttpServletRequest;

@Controller
public class MachineryController {

    private final MachineryRepository machineryRepository;
    private final UnlockService unlockService;

    public MachineryController(MachineryRepository machineryRepository, UnlockService unlockService) {
        this.machineryRepository = machineryRepository;
        this.unlockService = unlockService;
    }

    @GetMapping("/machinery")
    public String list(@RequestParam(required = false) String category, Model model) {
        if (category == null || category.isBlank()) {
            model.addAttribute("items", machineryRepository.findBySoldFalse());
        } else {
            model.addAttribute("items", machineryRepository.findByCategoryAndSoldFalse(category));
        }
        model.addAttribute("selected", category);
        return "machinery";
    }

    @GetMapping("/machinery/{id}")
    public String detail(@PathVariable Long id, Model model,
                         Principal principal, HttpServletRequest request) {
        model.addAttribute("m", machineryRepository.findById(id).orElseThrow());

        boolean admin = request.isUserInRole("ADMIN");
        boolean unlocked = admin
                || (principal != null && unlockService.isUnlocked(principal.getName(), "machinery", id));
        model.addAttribute("unlocked", unlocked);
        model.addAttribute("freeLeft", principal == null ? 0L : unlockService.freeLeft(principal.getName()));
        return "machinery-detail";
    }
}