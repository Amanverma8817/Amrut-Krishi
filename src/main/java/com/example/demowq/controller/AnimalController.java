package com.example.demowq.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demowq.repository.AnimalRepository;

@Controller
public class AnimalController {

    private final AnimalRepository animalRepository;

    public AnimalController(AnimalRepository animalRepository) {
        this.animalRepository = animalRepository;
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
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("a", animalRepository.findById(id).orElseThrow());
        return "animal-detail";
    }
}