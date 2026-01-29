package com.leenhouse.backend1.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.MediaType;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

@RestController
@RequestMapping("/api/upload")
@CrossOrigin("*")
public class UploadController {

    @PostMapping(value = "/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, String> uploadImage(@RequestParam("image") MultipartFile file) {
        try {
            // Tạo tên file duy nhất
            String filename = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path uploadPath = Paths.get("uploads/" + filename);

            // Tạo folder nếu chưa có
            Files.createDirectories(uploadPath.getParent());
            // Lưu file
            Files.write(uploadPath, file.getBytes());

            // Trả về URL để frontend lưu vào product.imageUrl
            String url = "http://localhost:8080/uploads/" + filename;
            return Map.of("url", url);
        } catch (Exception e) {
            throw new RuntimeException("Lỗi upload ảnh", e);
        }
    }
}
