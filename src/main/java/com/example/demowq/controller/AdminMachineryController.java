package com.example.demowq.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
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

import com.example.demowq.model.Machinery;
import com.example.demowq.repository.AnimalRepository;
import com.example.demowq.repository.MachineryRepository;

@Controller
public class AdminMachineryController {

    private static final Set<String> ALLOWED = Set.of("jpg", "jpeg", "png", "webp");
    private static final String TRACTOR = "ट्रैक्टर";
    private static final List<String> IMPLEMENT_CATEGORIES = List.of("बोनी मशीन", "बखर", "अन्य औज़ार");

    private final MachineryRepository machineryRepository;
    private final AnimalRepository animalRepository;

    @Value("${app.upload-dir}")
    private String uploadDir;

    public AdminMachineryController(MachineryRepository machineryRepository, AnimalRepository animalRepository) {
        this.machineryRepository = machineryRepository;
        this.animalRepository = animalRepository;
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

    private String backTo(String category) {
        return TRACTOR.equals(category) ? "redirect:/admin/tractors" : "redirect:/admin/implements";
    }

    // एडमिन का होम: तीन कार्ड
    @GetMapping("/admin")
    public String dashboard(Model model) {
        model.addAttribute("animalCount", animalRepository.count());
        model.addAttribute("tractorCount", machineryRepository.findByCategory(TRACTOR).size());
        model.addAttribute("implementCount", machineryRepository.findByCategoryNot(TRACTOR).size());
        return "admin/dashboard";
    }

    @GetMapping("/admin/tractors")
    public String tractors(Model model) {
        model.addAttribute("items", machineryRepository.findByCategory(TRACTOR));
        model.addAttribute("tractor", true);
        return "admin/machinery-list";
    }

    @GetMapping("/admin/implements")
    public String implementsList(Model model) {
        model.addAttribute("items", machineryRepository.findByCategoryNot(TRACTOR));
        model.addAttribute("tractor", false);
        return "admin/machinery-list";
    }

    @GetMapping("/admin/machinery/new")
    public String form(@RequestParam(defaultValue = "tractor") String type, Model model) {
        boolean tractor = "tractor".equals(type);
        Machinery m = new Machinery();
        if (tractor) m.setCategory(TRACTOR);
        model.addAttribute("machinery", m);
        model.addAttribute("tractor", tractor);
        model.addAttribute("categories", tractor ? List.of(TRACTOR) : IMPLEMENT_CATEGORIES);
        model.addAttribute("editing", false);
        return "admin/machinery-form";
    }

    @GetMapping("/admin/machinery/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Machinery m = machineryRepository.findById(id).orElseThrow();
        boolean tractor = TRACTOR.equals(m.getCategory());
        model.addAttribute("machinery", m);
        model.addAttribute("tractor", tractor);
        model.addAttribute("categories", tractor ? List.of(TRACTOR) : IMPLEMENT_CATEGORIES);
        model.addAttribute("editing", true);
        return "admin/machinery-form";
    }

    @PostMapping("/admin/machinery")
    public String save(@ModelAttribute Machinery machinery,
                       @RequestParam("photo") MultipartFile photo) throws IOException {

        String newUrl = savePhoto(photo);

        if (machinery.getId() != null) {
            Machinery old = machineryRepository.findById(machinery.getId()).orElseThrow();
            machinery.setImageUrl(newUrl != null ? newUrl : old.getImageUrl());
            machinery.setSold(old.isSold());
        } else if (newUrl != null) {
            machinery.setImageUrl(newUrl);
        }

        machineryRepository.save(machinery);
        return backTo(machinery.getCategory());
    }

    @PostMapping("/admin/machinery/{id}/sold")
    public String toggleSold(@PathVariable Long id) {
        Machinery m = machineryRepository.findById(id).orElseThrow();
        m.setSold(!m.isSold());
        machineryRepository.save(m);
        return backTo(m.getCategory());
    }

    @PostMapping("/admin/machinery/{id}/delete")
    public String delete(@PathVariable Long id) {
        Machinery m = machineryRepository.findById(id).orElseThrow();
        String category = m.getCategory();
        machineryRepository.deleteById(id);
        return backTo(category);
    }
}