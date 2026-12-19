package com.example.demowq.controller;

import java.io.IOException;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.example.demowq.model.Animal;
import com.example.demowq.repository.AnimalRepository;
import com.example.demowq.service.ImageService;

@Controller
public class AdminController {

    private final AnimalRepository animalRepository;
    private final ImageService imageService;

    public AdminController(AnimalRepository animalRepository, ImageService imageService) {
        this.animalRepository = animalRepository;
        this.imageService = imageService;
    }

    @GetMapping("/admin/animals")
    public String list(Model model) {
        model.addAttribute("animals", animalRepository.findAll());
        return "admin/animals";
    }

    @GetMapping("/admin/animals/new")
    public String form(Model model) {
        model.addAttribute("animal", new Animal());
        model.addAttribute("editing", false);
        return "admin/add-animal";
    }

    @GetMapping("/admin/animals/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("animal", animalRepository.findById(id).orElseThrow());
        model.addAttribute("editing", true);
        return "admin/add-animal";
    }

    @PostMapping("/admin/animals")
    public String save(@ModelAttribute Animal animal,
                       @RequestParam("photo") MultipartFile photo) throws IOException {

        String newUrl = imageService.save(photo);

        if (animal.getId() != null) {
            Animal old = animalRepository.findById(animal.getId()).orElseThrow();
            animal.setImageUrl(newUrl != null ? newUrl : old.getImageUrl());
            animal.setSold(old.isSold());
        } else if (newUrl != null) {
            animal.setImageUrl(newUrl);
        }

        animalRepository.save(animal);
        return "redirect:/admin/animals";
    }

    @PostMapping("/admin/animals/{id}/sold")
    public String toggleSold(@PathVariable Long id) {
        Animal a = animalRepository.findById(id).orElseThrow();
        a.setSold(!a.isSold());
        animalRepository.save(a);
        return "redirect:/admin/animals";
    }

    @PostMapping("/admin/animals/{id}/delete")
    public String delete(@PathVariable Long id) {
        animalRepository.deleteById(id);
        return "redirect:/admin/animals";
    }
}