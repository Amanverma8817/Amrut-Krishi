package com.example.demowq.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/privacy")
    public String privacy() {
        return "privacy";
    }

    @GetMapping("/refund")
    public String refund() {
        return "refund";
    }

    @GetMapping("/contact")
    public String contact() {
        return "contact";
    }
}