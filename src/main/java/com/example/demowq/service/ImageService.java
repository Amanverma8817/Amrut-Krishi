package com.example.demowq.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ImageService {

    private static final Set<String> ALLOWED = Set.of("jpg", "jpeg", "png", "webp");
    private static final Pattern SECURE_URL = Pattern.compile("\"secure_url\"\\s*:\\s*\"([^\"]+)\"");
    private static final String FOLDER = "amrut-krishi";

    private final String cloudName;
    private final String apiKey;
    private final String apiSecret;
    private final String uploadDir;
    private final HttpClient http = HttpClient.newHttpClient();

    public ImageService(@Value("${cloudinary.cloud-name:}") String cloudName,
                        @Value("${cloudinary.api-key:}") String apiKey,
                        @Value("${cloudinary.api-secret:}") String apiSecret,
                        @Value("${app.upload-dir}") String uploadDir) {
        this.cloudName = cloudName;
        this.apiKey = apiKey;
        this.apiSecret = apiSecret;
        this.uploadDir = uploadDir;
    }

    private boolean cloudEnabled() {
        return !cloudName.isBlank() && !apiKey.isBlank() && !apiSecret.isBlank();
    }

    /** फोटो सेव करके उसका पता (URL) लौटाता है। फोटो न हो या गलत प्रकार की हो तो null। */
    public String save(MultipartFile photo) throws IOException {
        if (photo == null || photo.isEmpty()) return null;

        String original = photo.getOriginalFilename() == null ? "" : photo.getOriginalFilename();
        int dot = original.lastIndexOf('.');
        String ext = dot >= 0 ? original.substring(dot + 1).toLowerCase() : "";
        if (!ALLOWED.contains(ext)) return null;

        if (cloudEnabled()) {
            return uploadToCloudinary(photo, ext);
        }

        Path dir = Paths.get(uploadDir).toAbsolutePath();
        Files.createDirectories(dir);
        String fileName = UUID.randomUUID() + "." + ext;
        Files.copy(photo.getInputStream(), dir.resolve(fileName));
        return "/uploads/" + fileName;
    }

    private String uploadToCloudinary(MultipartFile photo, String ext) throws IOException {
        String timestamp = String.valueOf(System.currentTimeMillis() / 1000);
        String signature = sha1("folder=" + FOLDER + "&timestamp=" + timestamp + apiSecret);
        String boundary = "----AmrutKrishi" + UUID.randomUUID();

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        writeField(out, boundary, "api_key", apiKey);
        writeField(out, boundary, "timestamp", timestamp);
        writeField(out, boundary, "folder", FOLDER);
        writeField(out, boundary, "signature", signature);

        String fileName = UUID.randomUUID() + "." + ext;
        String contentType = "jpg".equals(ext) ? "image/jpeg" : "image/" + ext;
        out.write(("--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"file\"; filename=\"" + fileName + "\"\r\n"
                + "Content-Type: " + contentType + "\r\n\r\n").getBytes(StandardCharsets.UTF_8));
        out.write(photo.getBytes());
        out.write(("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("https://api.cloudinary.com/v1_1/" + cloudName + "/image/upload"))
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofByteArray(out.toByteArray()))
                .build();

        try {
            HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() != 200) {
                throw new IOException("Cloudinary upload failed: " + res.statusCode());
            }
            Matcher m = SECURE_URL.matcher(res.body());
            if (!m.find()) {
                throw new IOException("Cloudinary URL not found");
            }
            return m.group(1).replace("\\/", "/");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Upload interrupted", e);
        }
    }

    private void writeField(ByteArrayOutputStream out, String boundary, String name, String value) throws IOException {
        out.write(("--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"" + name + "\"\r\n\r\n"
                + value + "\r\n").getBytes(StandardCharsets.UTF_8));
    }

    private String sha1(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] hash = md.digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}