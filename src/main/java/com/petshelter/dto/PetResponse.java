package com.petshelter.dto;

import com.petshelter.entity.PetStatus;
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
public class PetResponse {
    private Long id;
    private String name;
    private BreedResponse breed;
    private Integer age;
    private String description;
    private PetStatus status;
    private LocalDate arrivalDate;
    private LocalDateTime createdAt;
}
