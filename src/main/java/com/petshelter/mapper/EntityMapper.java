package com.petshelter.mapper;

import com.petshelter.dto.*;
import com.petshelter.entity.*;
import org.springframework.stereotype.Component;

@Component
public class EntityMapper {

    public BreedResponse toBreedResponse(Breed breed) {
        return BreedResponse.builder()
                .id(breed.getId())
                .name(breed.getName())
                .size(breed.getSize())
                .build();
    }

    public PetResponse toPetResponse(Pet pet) {
        return PetResponse.builder()
                .id(pet.getId())
                .name(pet.getName())
                .breed(toBreedResponse(pet.getBreed()))
                .age(pet.getAge())
                .description(pet.getDescription())
                .status(pet.getStatus())
                .arrivalDate(pet.getArrivalDate())
                .createdAt(pet.getCreatedAt())
                .build();
    }

    public AdopterResponse toAdopterResponse(Adopter adopter) {
        return AdopterResponse.builder()
                .id(adopter.getId())
                .firstName(adopter.getFirstName())
                .lastName(adopter.getLastName())
                .email(adopter.getEmail())
                .phone(adopter.getPhone())
                .address(adopter.getAddress())
                .createdAt(adopter.getCreatedAt())
                .build();
    }

    public AdoptionApplicationResponse toApplicationResponse(AdoptionApplication application) {
        return AdoptionApplicationResponse.builder()
                .id(application.getId())
                .pet(toPetResponse(application.getPet()))
                .adopter(toAdopterResponse(application.getAdopter()))
                .status(application.getStatus())
                .applicationDate(application.getApplicationDate())
                .decisionDate(application.getDecisionDate())
                .decisionReason(application.getDecisionReason())
                .createdAt(application.getCreatedAt())
                .build();
    }
}
