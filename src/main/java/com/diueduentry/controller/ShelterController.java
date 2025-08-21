package com.diueduentry.controller;
import org.springframework.web.bind.annotation.ResponseBody;
import java.util.List;
import com.diueduentry.model.Shelter;
import com.diueduentry.repository.ShelterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;

@Controller
@RequestMapping("/admin")
public class ShelterController {

    // ✅ Use static directory that Spring Boot serves automatically
    private static final String UPLOAD_DIR = "src/main/resources/static/uploads/";

    @Autowired
    private ShelterRepository shelterRepository;

    // ✅ Show form to add shelter
    @GetMapping("/add-shelter")
    public String showAddShelterForm(Model model) {
        model.addAttribute("shelter", new Shelter());
        return "add-shelter";
    }

    // ✅ Handle form submission
    @PostMapping("/add-shelter")
    public String addShelter(@RequestParam("name") String name,
                             @RequestParam("location") String location,
                             @RequestParam("availableDate") String availableDate,
                             @RequestParam("rent") double rent,
                             @RequestParam("description") String description,
                             @RequestParam("photo") MultipartFile photoFile) {

        Shelter shelter = new Shelter();
        shelter.setName(name);
        shelter.setLocation(location);
        shelter.setAvailableDate(LocalDate.parse(availableDate));
        shelter.setRent(rent);
        shelter.setDescription(description);

        // ✅ Handle photo upload
        if (!photoFile.isEmpty()) {
            try {
                String fileName = System.currentTimeMillis() + "_" + photoFile.getOriginalFilename();

                // Use the same uploads directory as WebConfig
                String uploadDir = System.getProperty("user.dir") + "/uploads/";
                File uploadDirFile = new File(uploadDir);

                if (!uploadDirFile.exists()) {
                    uploadDirFile.mkdirs();
                }

                // Save file to uploads folder
                File destFile = new File(uploadDirFile, fileName);
                photoFile.transferTo(destFile);

                // Store relative URL
                shelter.setPhotoUrl("/uploads/" + fileName);

                // Debug logging
                System.out.println("✅ File saved: " + destFile.getAbsolutePath());
                System.out.println("✅ Photo URL set: " + shelter.getPhotoUrl());

            } catch (IOException e) {
                System.err.println("❌ Error saving file: " + e.getMessage());
                e.printStackTrace();
            }
        } else {
            System.out.println("⚠️ No photo file provided");
        }

        // Save in DB
        shelterRepository.save(shelter);

        return "redirect:/admin/shelters";
    }

    // ✅ Debug endpoint to check files
    @GetMapping("/debug-files")
    @ResponseBody
    public String debugFiles() {
        StringBuilder debug = new StringBuilder();
        String uploadDir = System.getProperty("user.dir") + "/uploads/";

        debug.append("=== FILE DEBUG INFO ===<br><br>");
        debug.append("Upload directory: ").append(uploadDir).append("<br><br>");

        // Check if uploads directory exists
        File uploadDirFile = new File(uploadDir);
        debug.append("Upload directory exists: ").append(uploadDirFile.exists()).append("<br>");
        debug.append("Upload directory is directory: ").append(uploadDirFile.isDirectory()).append("<br><br>");

        // List all files in uploads directory
        if (uploadDirFile.exists() && uploadDirFile.isDirectory()) {
            File[] files = uploadDirFile.listFiles();
            debug.append("Files in uploads directory: ").append(files != null ? files.length : 0).append("<br>");
            if (files != null) {
                for (File file : files) {
                    debug.append("- ").append(file.getName())
                            .append(" (").append(file.length()).append(" bytes)")
                            .append(" exists: ").append(file.exists())
                            .append(" readable: ").append(file.canRead())
                            .append("<br>");
                }
            }
        }

        debug.append("<br>=== DATABASE ENTRIES ===<br><br>");

        // Check database entries
        List<Shelter> shelters = shelterRepository.findAll();
        for (Shelter shelter : shelters) {
            debug.append("Shelter: ").append(shelter.getName()).append("<br>");
            debug.append("Photo URL: ").append(shelter.getPhotoUrl()).append("<br>");

            if (shelter.getPhotoUrl() != null && !shelter.getPhotoUrl().isEmpty()) {
                String fileName = shelter.getPhotoUrl().replace("/uploads/", "");
                File file = new File(uploadDir + fileName);
                debug.append("Expected file: ").append(file.getAbsolutePath()).append("<br>");
                debug.append("File exists: ").append(file.exists()).append("<br>");
            }
            debug.append("<br>");
        }

        return debug.toString();
    }

    // ✅ List all shelters
    @GetMapping("/shelters")
    public String listShelters(Model model) {
        model.addAttribute("shelters", shelterRepository.findAll());
        return "shelter-list";
    }
}