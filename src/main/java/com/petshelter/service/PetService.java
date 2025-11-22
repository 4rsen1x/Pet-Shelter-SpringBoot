package com.petshelter.service;

import com.petshelter.dto.PetRequest;
import com.petshelter.dto.PetResponse;
import com.petshelter.entity.Breed;
import com.petshelter.entity.Pet;
import com.petshelter.entity.PetStatus;
import com.petshelter.exception.ResourceNotFoundException;
import com.petshelter.mapper.EntityMapper;
import com.petshelter.repository.PetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PetService {

    private final PetRepository petRepository;
    private final BreedService breedService;
    private final EntityMapper entityMapper;

    @Transactional
    public PetResponse createPet(PetRequest request) {
        Breed breed = breedService.getBreedEntityById(request.getBreedId());

        Pet pet = Pet.builder()
                .name(request.getName())
                .breed(breed)
                .age(request.getAge())
                .description(request.getDescription())
                .status(request.getStatus() != null ? request.getStatus() : PetStatus.AVAILABLE)
                .arrivalDate(request.getArrivalDate())
                .build();

        Pet saved = petRepository.save(pet);
        return entityMapper.toPetResponse(saved);
    }

    public List<PetResponse> getAllPets(Long breedId, Integer age) {
        return petRepository.findByFilters(breedId, age).stream()
                .map(entityMapper::toPetResponse)
                .collect(Collectors.toList());
    }

    public PetResponse getPetById(Long id) {
        Pet pet = findPetById(id);
        return entityMapper.toPetResponse(pet);
    }

    @Transactional
    public PetResponse updatePet(Long id, PetRequest request) {
        Pet pet = findPetById(id);
        Breed breed = breedService.getBreedEntityById(request.getBreedId());

        pet.setName(request.getName());
        pet.setBreed(breed);
        pet.setAge(request.getAge());
        pet.setDescription(request.getDescription());
        if (request.getStatus() != null) {
            pet.setStatus(request.getStatus());
        }
        pet.setArrivalDate(request.getArrivalDate());

        Pet updated = petRepository.save(pet);
        return entityMapper.toPetResponse(updated);
    }

    @Transactional
    public void deletePet(Long id) {
        Pet pet = findPetById(id);
        petRepository.delete(pet);
    }

    private Pet findPetById(Long id) {
        return petRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pet with id " + id + " not found"));
    }
}
