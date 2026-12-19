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

import com.example.demowq.model.Crop;
import com.example.demowq.repository.CropRepository;
import com.example.demowq.service.ImageService;

@Controller
public class AdminCropController {

    private final CropRepository cropRepository;
    private final ImageService imageService;

    public AdminCropController(CropRepository cropRepository, ImageService imageService) {
        this.cropRepository = cropRepository;
        this.imageService = imageService;
    }

    @GetMapping("/admin/crops")
    public String list(Model model) {
        model.addAttribute("crops", cropRepository.findAll());
        return "admin/crop-list";
    }

    @GetMapping("/admin/crops/new")
    public String form(Model model) {
        model.addAttribute("crop", new Crop());
        model.addAttribute("editing", false);
        return "admin/crop-form";
    }

    @GetMapping("/admin/crops/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("crop", cropRepository.findById(id).orElseThrow());
        model.addAttribute("editing", true);
        return "admin/crop-form";
    }

    @PostMapping("/admin/crops")
    public String save(@ModelAttribute Crop crop,
                       @RequestParam("photo") MultipartFile photo) throws IOException {

        String newUrl = imageService.save(photo);

        if (crop.getId() != null) {
            Crop old = cropRepository.findById(crop.getId()).orElseThrow();
            crop.setImageUrl(newUrl != null ? newUrl : old.getImageUrl());
        } else if (newUrl != null) {
            crop.setImageUrl(newUrl);
        }

        cropRepository.save(crop);
        return "redirect:/admin/crops";
    }

    @PostMapping("/admin/crops/{id}/delete")
    public String delete(@PathVariable Long id) {
        cropRepository.deleteById(id);
        return "redirect:/admin/crops";
    }
}