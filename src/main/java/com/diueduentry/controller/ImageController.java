package com.diueduentry.controller;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

@Controller
public class ImageController {

    private static final String UPLOAD_DIR = System.getProperty("user.dir") + "/uploads/";

    @GetMapping("/uploads/{filename}")
    public ResponseEntity<Resource> getImage(@PathVariable String filename) {
        try {
            System.out.println("🖼️ Image request: " + filename);
            System.out.println("🔍 Looking in: " + UPLOAD_DIR);

            Path filePath = Paths.get(UPLOAD_DIR).resolve(filename);
            File file = filePath.toFile();

            System.out.println("📁 Full path: " + file.getAbsolutePath());
            System.out.println("✅ Exists: " + file.exists());
            System.out.println("📖 Can read: " + file.canRead());

            Resource resource = new FileSystemResource(file);

            if (resource.exists() && resource.isReadable()) {
                // Determine content type based on file extension
                MediaType contentType = MediaType.IMAGE_JPEG;
                String fileName = filename.toLowerCase();
                if (fileName.endsWith(".png")) {
                    contentType = MediaType.IMAGE_PNG;
                } else if (fileName.endsWith(".gif")) {
                    contentType = MediaType.IMAGE_GIF;
                }

                System.out.println("✅ Serving image: " + filename);
                return ResponseEntity.ok()
                        .contentType(contentType)
                        .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                        .body(resource);
            } else {
                System.out.println("❌ File not found or not readable: " + filename);
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            System.out.println("💥 Error serving image: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.notFound().build();
        }
    }
}