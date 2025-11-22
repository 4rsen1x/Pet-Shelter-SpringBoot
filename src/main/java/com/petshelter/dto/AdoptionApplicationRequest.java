package com.petshelter.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdoptionApplicationRequest {

    @NotNull(message = "Pet ID is required")
    private Long petId;

    @NotNull(message = "Adopter ID is required")
    private Long adopterId;

    @NotNull(message = "Application date is required")
    private LocalDate applicationDate;
}
