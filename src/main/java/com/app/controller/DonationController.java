package com.app.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.app.model.Donation;
import com.app.repository.DonationRepository;

@RestController
@RequestMapping("/donations")
public class DonationController {

    private final DonationRepository donationRepository;
    private final Path uploadDir;

    public DonationController(DonationRepository donationRepository,
            @Value("${app.upload-dir:uploads}") String uploadDir) {
        this.donationRepository = donationRepository;
        this.uploadDir = Path.of(uploadDir);
    }

    @GetMapping
    public List<Donation> all() {
        return donationRepository.findAll();
    }

    @PostMapping("/upload")
    @ResponseStatus(HttpStatus.CREATED)
    public Donation upload(
            @RequestParam String itemName,
            @RequestParam Integer quantity,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String donorName,
            @RequestParam(required = false) String donorEmail,
            @RequestParam(required = false) String driveTitle,
            @RequestParam(defaultValue = "false") Boolean emergencyDrive,
            @RequestParam MultipartFile file) throws IOException {
        Files.createDirectories(uploadDir);

        String originalName = file.getOriginalFilename() == null ? "donation" : file.getOriginalFilename();
        String filename = UUID.randomUUID() + "-" + originalName.replaceAll("[^a-zA-Z0-9._-]", "_");
        Path target = uploadDir.resolve(filename);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

        Donation donation = new Donation();
        donation.setItemName(itemName);
        donation.setQuantity(quantity);
        donation.setCategory(category);
        donation.setDonorName(donorName);
        donation.setDonorEmail(donorEmail);
        donation.setDriveTitle(driveTitle);
        donation.setEmergencyDrive(emergencyDrive);
        donation.setStatus("RECEIVED");
        donation.setImageUrl("/uploads/" + filename);
        return donationRepository.save(donation);
    }
}
