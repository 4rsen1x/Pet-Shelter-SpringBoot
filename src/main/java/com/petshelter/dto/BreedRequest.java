package com.petshelter.dto;

import com.petshelter.entity.BreedSize;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BreedRequest {

    @NotBlank(message = "Breed name is required")
    @Size(min = 2, max = 30, message = "Breed name must be between 2 and 30 characters")
    private String name;

    @NotNull(message = "Breed size is required")
    private BreedSize size;
}
