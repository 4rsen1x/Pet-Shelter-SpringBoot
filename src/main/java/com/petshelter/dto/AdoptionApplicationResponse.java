package com.petshelter.dto;

import com.petshelter.entity.ApplicationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdoptionApplicationResponse {
    private Long id;
    private PetResponse pet;
    private AdopterResponse adopter;
    private ApplicationStatus status;
    private LocalDate applicationDate;
    private LocalDate decisionDate;
    private String decisionReason;
    private LocalDateTime createdAt;
}
