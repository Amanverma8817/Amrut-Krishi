package com.example.demowq.controller;

import java.security.Principal;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import com.example.demowq.repository.AnimalRepository;
import com.example.demowq.repository.MachineryRepository;
import com.example.demowq.service.PaymentService;
import com.example.demowq.service.UnlockService;

@Controller
public class PaymentController {

    private final PaymentService paymentService;
    private final UnlockService unlockService;
    private final AnimalRepository animalRepository;
    private final MachineryRepository machineryRepository;

    public PaymentController(PaymentService paymentService, UnlockService unlockService,
                             AnimalRepository animalRepository, MachineryRepository machineryRepository) {
        this.paymentService = paymentService;
        this.unlockService = unlockService;
        this.animalRepository = animalRepository;
        this.machineryRepository = machineryRepository;
    }

    private boolean validItem(String type, Long id) {
        if ("animal".equals(type)) return animalRepository.existsById(id);
        if ("machinery".equals(type)) return machineryRepository.existsById(id);
        return false;
    }

    @PostMapping("/pay/order/{type}/{id}")
    @ResponseBody
    public ResponseEntity<?> createOrder(@PathVariable String type, @PathVariable Long id, Principal principal) {
        if (principal == null) return ResponseEntity.status(401).body(Map.of("error", "login"));
        if (!validItem(type, id)) return ResponseEntity.badRequest().body(Map.of("error", "item"));
        if (!paymentService.configured()) {
            return ResponseEntity.status(500).body(Map.of("error", "Razorpay key सेट नहीं है"));
        }
        try {
            String orderId = paymentService.createOrder(type + "-" + id);
            return ResponseEntity.ok(Map.of(
                    "orderId", orderId,
                    "keyId", paymentService.getKeyId(),
                    "amount", paymentService.getPricePaise()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "ऑर्डर नहीं बन पाया"));
        }
    }

    public record VerifyRequest(String orderId, String paymentId, String signature) {}

    @PostMapping("/pay/verify/{type}/{id}")
    @ResponseBody
    public ResponseEntity<?> verify(@PathVariable String type, @PathVariable Long id,
                                    @RequestBody VerifyRequest body, Principal principal) {
        if (principal == null) return ResponseEntity.status(401).body(Map.of("ok", false));
        if (!validItem(type, id)) return ResponseEntity.badRequest().body(Map.of("ok", false));
        if (body.orderId() == null || body.paymentId() == null || body.signature() == null) {
            return ResponseEntity.badRequest().body(Map.of("ok", false));
        }
        if (!paymentService.verify(body.orderId(), body.paymentId(), body.signature())) {
            return ResponseEntity.badRequest().body(Map.of("ok", false));
        }
        unlockService.unlockPaid(principal.getName(), type, id, body.paymentId());
        return ResponseEntity.ok(Map.of("ok", true));
    }
}