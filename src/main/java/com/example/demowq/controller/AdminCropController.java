package com.example.demowq.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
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

@Controller
public class AdminCropController {

    private static final Set<String> ALLOWED = Set.of("jpg", "jpeg", "png", "webp");

    private final CropRepository cropRepository;

    @Value("${app.upload-dir}")
    private String uploadDir;

    public AdminCropController(CropRepository cropRepository) {
        this.cropRepository = cropRepository;
    }

    private String savePhoto(MultipartFile photo) throws IOException {
        if (photo == null || photo.isEmpty()) return null;
        String original = photo.getOriginalFilename() == null ? "" : photo.getOriginalFilename();
        int dot = original.lastIndexOf('.');
        String ext = dot >= 0 ? original.substring(dot + 1).toLowerCase() : "";
        if (!ALLOWED.contains(ext)) return null;
        Path dir = Paths.get(uploadDir).toAbsolutePath();
        Files.createDirectories(dir);
        String fileName = UUID.randomUUID() + "." + ext;
        Files.copy(photo.getInputStream(), dir.resolve(fileName));
        return "/uploads/" + fileName;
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

        String newUrl = savePhoto(photo);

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