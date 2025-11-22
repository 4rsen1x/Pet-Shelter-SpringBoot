package com.petshelter.controller;

import com.petshelter.dto.BreedRequest;
import com.petshelter.dto.BreedResponse;
import com.petshelter.service.BreedService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/breeds")
@RequiredArgsConstructor
public class BreedController {

    private final BreedService breedService;

    @PostMapping
    public ResponseEntity<BreedResponse> createBreed(@Valid @RequestBody BreedRequest request) {
        BreedResponse response = breedService.createBreed(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<BreedResponse>> getAllBreeds() {
        List<BreedResponse> responses = breedService.getAllBreeds();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BreedResponse> getBreedById(@PathVariable Long id) {
        BreedResponse response = breedService.getBreedById(id);
        return ResponseEntity.ok(response);
    }
}
