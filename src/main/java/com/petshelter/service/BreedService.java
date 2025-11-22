package com.petshelter.service;

import com.petshelter.dto.BreedRequest;
import com.petshelter.dto.BreedResponse;
import com.petshelter.entity.Breed;
import com.petshelter.exception.DuplicateResourceException;
import com.petshelter.exception.ResourceNotFoundException;
import com.petshelter.mapper.EntityMapper;
import com.petshelter.repository.BreedRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BreedService {

    private final BreedRepository breedRepository;
    private final EntityMapper entityMapper;

    @Transactional
    public BreedResponse createBreed(BreedRequest request) {
        if (breedRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException("Breed with name '" + request.getName() + "' already exists");
        }

        Breed breed = Breed.builder()
                .name(request.getName())
                .size(request.getSize())
                .build();

        Breed saved = breedRepository.save(breed);
        return entityMapper.toBreedResponse(saved);
    }

    public List<BreedResponse> getAllBreeds() {
        return breedRepository.findAll().stream()
                .map(entityMapper::toBreedResponse)
                .collect(Collectors.toList());
    }

    public BreedResponse getBreedById(Long id) {
        Breed breed = breedRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Breed with id " + id + " not found"));
        return entityMapper.toBreedResponse(breed);
    }

    public Breed getBreedEntityById(Long id) {
        return breedRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Breed with id " + id + " not found"));
    }
}
