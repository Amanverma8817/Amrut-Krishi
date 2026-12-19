package com.example.demowq.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {

    private static final Pattern ORDER_ID = Pattern.compile("\"id\"\\s*:\\s*\"(order_[A-Za-z0-9]+)\"");

    private final String keyId;
    private final String keySecret;
    private final int pricePaise;
    private final HttpClient http = HttpClient.newHttpClient();

    public PaymentService(@Value("${razorpay.key-id:}") String keyId,
                          @Value("${razorpay.key-secret:}") String keySecret,
                          @Value("${app.unlock-price-paise:5000}") int pricePaise) {
        this.keyId = keyId;
        this.keySecret = keySecret;
        this.pricePaise = pricePaise;
    }

    public String getKeyId() { return keyId; }
    public int getPricePaise() { return pricePaise; }

    public boolean configured() {
        return keyId != null && !keyId.isBlank() && keySecret != null && !keySecret.isBlank();
    }

    /** Razorpay में ऑर्डर बनाता है और order id लौटाता है */
    public String createOrder(String receipt) throws Exception {
        String body = "{\"amount\":" + pricePaise + ",\"currency\":\"INR\",\"receipt\":\"" + receipt + "\"}";
        String auth = Base64.getEncoder()
                .encodeToString((keyId + ":" + keySecret).getBytes(StandardCharsets.UTF_8));

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("https://api.razorpay.com/v1/orders"))
                .header("Content-Type", "application/json")
                .header("Authorization", "Basic " + auth)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() != 200) {
            throw new IllegalStateException("Razorpay order failed: " + res.statusCode());
        }
        Matcher m = ORDER_ID.matcher(res.body());
        if (!m.find()) {
            throw new IllegalStateException("Razorpay order id not found");
        }
        return m.group(1);
    }

    /** भुगतान असली है या नहीं, signature से जाँचता है */
    public boolean verify(String orderId, String paymentId, String signature) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(keySecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] hash = mac.doFinal((orderId + "|" + paymentId).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return MessageDigest.isEqual(
                    sb.toString().getBytes(StandardCharsets.UTF_8),
                    signature.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            return false;
        }
    }
}