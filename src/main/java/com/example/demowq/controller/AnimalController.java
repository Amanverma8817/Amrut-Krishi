package com.example.demowq.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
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
            model.addAttribute("animals", animalRepository.findAll());
        } else {
            model.addAttribute("animals", animalRepository.findByCategory(category));
        }
        model.addAttribute("selected", category);
        return "animals";
    }
}