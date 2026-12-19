package com.example.demowq.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.demowq.repository.MachineryRepository;

@Controller
public class HomeController {

    private final MachineryRepository machineryRepository;

    public HomeController(MachineryRepository machineryRepository) {
        this.machineryRepository = machineryRepository;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("tractors",
            machineryRepository.findByCategoryAndSoldFalse("ट्रैक्टर").stream().limit(3).toList());
        return "home";
    }
}