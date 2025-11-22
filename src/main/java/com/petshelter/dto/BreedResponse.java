package com.petshelter.dto;

import com.petshelter.entity.BreedSize;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BreedResponse {
    private Long id;
    private String name;
    private BreedSize size;
}
