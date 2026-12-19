package com.example.demowq.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demowq.repository.CropRepository;

@Controller
public class CropController {

    private final CropRepository cropRepository;

    public CropController(CropRepository cropRepository) {
        this.cropRepository = cropRepository;
    }

    @GetMapping("/crops")
    public String list(@RequestParam(required = false) String season, Model model) {
        if (season == null || season.isBlank()) {
            model.addAttribute("crops", cropRepository.findAll());
        } else {
            model.addAttribute("crops", cropRepository.findBySeason(season));
        }
        return "crops";
    }

    @GetMapping("/crops/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("c", cropRepository.findById(id).orElseThrow());
        return "crop-detail";
    }
}