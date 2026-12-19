package com.example.demowq.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demowq.repository.MachineryRepository;

@Controller
public class MachineryController {

    private final MachineryRepository machineryRepository;

    public MachineryController(MachineryRepository machineryRepository) {
        this.machineryRepository = machineryRepository;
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
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("m", machineryRepository.findById(id).orElseThrow());
        return "machinery-detail";
    }
}