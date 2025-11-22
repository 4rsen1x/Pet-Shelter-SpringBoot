package com.petshelter.dto;

import com.petshelter.entity.PetStatus;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PetRequest {

    @NotBlank(message = "Pet name is required")
    @Size(min = 2, max = 50, message = "Pet name must be between 2 and 50 characters")
    private String name;

    @NotNull(message = "Breed ID is required")
    private Long breedId;

    @NotNull(message = "Age is required")
    @Min(value = 0, message = "Age must be at least 0")
    @Max(value = 50, message = "Age must not exceed 50")
    private Integer age;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;

    private PetStatus status;

    @NotNull(message = "Arrival date is required")
    private LocalDate arrivalDate;
}
