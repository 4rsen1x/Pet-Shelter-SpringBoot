package com.petshelter.controller;

import com.petshelter.dto.AdoptionApplicationRequest;
import com.petshelter.dto.AdoptionApplicationResponse;
import com.petshelter.dto.ApplicationDecisionRequest;
import com.petshelter.entity.ApplicationStatus;
import com.petshelter.service.AdoptionApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class AdoptionApplicationController {

    private final AdoptionApplicationService applicationService;

    @PostMapping
    public ResponseEntity<AdoptionApplicationResponse> createApplication(
            @Valid @RequestBody AdoptionApplicationRequest request) {
        AdoptionApplicationResponse response = applicationService.createApplication(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<AdoptionApplicationResponse>> getAllApplications(
            @RequestParam(required = false) ApplicationStatus status) {
        List<AdoptionApplicationResponse> responses = applicationService.getAllApplications(status);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AdoptionApplicationResponse> getApplicationById(@PathVariable Long id) {
        AdoptionApplicationResponse response = applicationService.getApplicationById(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<AdoptionApplicationResponse> approveApplication(
            @PathVariable Long id,
            @RequestBody(required = false) ApplicationDecisionRequest decision) {
        ApplicationDecisionRequest finalDecision = decision != null
                ? decision
                : new ApplicationDecisionRequest();
        AdoptionApplicationResponse response = applicationService.approveApplication(id, finalDecision);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<AdoptionApplicationResponse> rejectApplication(
            @PathVariable Long id,
            @RequestBody(required = false) ApplicationDecisionRequest decision) {
        ApplicationDecisionRequest finalDecision = decision != null
                ? decision
                : new ApplicationDecisionRequest();
        AdoptionApplicationResponse response = applicationService.rejectApplication(id, finalDecision);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<AdoptionApplicationResponse> cancelApplication(@PathVariable Long id) {
        AdoptionApplicationResponse response = applicationService.cancelApplication(id);
        return ResponseEntity.ok(response);
    }
}
