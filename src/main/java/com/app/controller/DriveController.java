package com.app.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.app.model.Drive;
import com.app.repository.DriveRepository;

@RestController
@RequestMapping("/drives")
public class DriveController {

    private final DriveRepository driveRepository;

    public DriveController(DriveRepository driveRepository) {
        this.driveRepository = driveRepository;
    }

    @GetMapping
    public List<Drive> all() {
        return driveRepository.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Drive create(@RequestBody Drive drive) {
        if (drive.getEmergency() == null) {
            drive.setEmergency(false);
        }
        if (drive.getStatus() == null || drive.getStatus().isBlank()) {
            drive.setStatus("ACTIVE");
        }
        return driveRepository.save(drive);
    }
}
