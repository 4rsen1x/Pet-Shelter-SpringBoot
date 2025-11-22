package com.petshelter.controller;

import com.petshelter.dto.AdopterRequest;
import com.petshelter.dto.AdopterResponse;
import com.petshelter.service.AdopterService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/adopters")
@RequiredArgsConstructor
public class AdopterController {

    private final AdopterService adopterService;

    @PostMapping
    public ResponseEntity<AdopterResponse> createAdopter(@Valid @RequestBody AdopterRequest request) {
        AdopterResponse response = adopterService.createAdopter(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<AdopterResponse>> getAllAdopters() {
        List<AdopterResponse> responses = adopterService.getAllAdopters();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AdopterResponse> getAdopterById(@PathVariable Long id) {
        AdopterResponse response = adopterService.getAdopterById(id);
        return ResponseEntity.ok(response);
    }
}
