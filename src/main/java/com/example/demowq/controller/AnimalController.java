package com.example.demowq.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demowq.repository.AnimalRepository;
import com.example.demowq.service.UnlockService;

import jakarta.servlet.http.HttpServletRequest;

@Controller
public class AnimalController {

    private final AnimalRepository animalRepository;
    private final UnlockService unlockService;

    public AnimalController(AnimalRepository animalRepository, UnlockService unlockService) {
        this.animalRepository = animalRepository;
        this.unlockService = unlockService;
    }

    @GetMapping("/animals")
    public String list(@RequestParam(required = false) String category, Model model) {
        if (category == null || category.isBlank()) {
            model.addAttribute("animals", animalRepository.findBySoldFalse());
        } else {
            model.addAttribute("animals", animalRepository.findByCategoryAndSoldFalse(category));
        }
        model.addAttribute("selected", category);
        return "animals";
    }

    @GetMapping("/animals/{id}")
    public String detail(@PathVariable Long id, Model model,
                         Principal principal, HttpServletRequest request) {
        model.addAttribute("a", animalRepository.findById(id).orElseThrow());

        boolean admin = request.isUserInRole("ADMIN");
        boolean unlocked = admin
                || (principal != null && unlockService.isUnlocked(principal.getName(), "animal", id));
        model.addAttribute("unlocked", unlocked);
        model.addAttribute("freeLeft", principal == null ? 0L : unlockService.freeLeft(principal.getName()));
        return "animal-detail";
    }
}