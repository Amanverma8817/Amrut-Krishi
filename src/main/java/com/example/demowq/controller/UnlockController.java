package com.example.demowq.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.demowq.repository.AnimalRepository;
import com.example.demowq.repository.MachineryRepository;
import com.example.demowq.service.UnlockService;

@Controller
public class UnlockController {

    private final UnlockService unlockService;
    private final AnimalRepository animalRepository;
    private final MachineryRepository machineryRepository;

    public UnlockController(UnlockService unlockService,
                            AnimalRepository animalRepository,
                            MachineryRepository machineryRepository) {
        this.unlockService = unlockService;
        this.animalRepository = animalRepository;
        this.machineryRepository = machineryRepository;
    }

    @PostMapping("/unlock/{type}/{id}")
    public String unlock(@PathVariable String type, @PathVariable Long id, Principal principal) {
        if (principal == null) return "redirect:/login";

        boolean animal = "animal".equals(type);
        boolean machinery = "machinery".equals(type);
        if (!animal && !machinery) return "redirect:/";

        boolean exists = animal ? animalRepository.existsById(id) : machineryRepository.existsById(id);
        if (!exists) return "redirect:/";

        boolean ok = unlockService.unlockFree(principal.getName(), type, id);
        String back = (animal ? "/animals/" : "/machinery/") + id;
        return "redirect:" + back + (ok ? "" : "?pay");
    }
}