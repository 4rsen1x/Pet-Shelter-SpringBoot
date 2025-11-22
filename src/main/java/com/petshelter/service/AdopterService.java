package com.petshelter.service;

import com.petshelter.dto.AdopterRequest;
import com.petshelter.dto.AdopterResponse;
import com.petshelter.entity.Adopter;
import com.petshelter.exception.DuplicateResourceException;
import com.petshelter.exception.ResourceNotFoundException;
import com.petshelter.mapper.EntityMapper;
import com.petshelter.repository.AdopterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdopterService {

    private final AdopterRepository adopterRepository;
    private final EntityMapper entityMapper;

    @Transactional
    public AdopterResponse createAdopter(AdopterRequest request) {
        if (adopterRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email '" + request.getEmail() + "' is already registered");
        }

        if (adopterRepository.existsByPhone(request.getPhone())) {
            throw new DuplicateResourceException("Phone number '" + request.getPhone() + "' is already registered");
        }

        Adopter adopter = Adopter.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .address(request.getAddress())
                .build();

        Adopter saved = adopterRepository.save(adopter);
        return entityMapper.toAdopterResponse(saved);
    }

    public List<AdopterResponse> getAllAdopters() {
        return adopterRepository.findAll().stream()
                .map(entityMapper::toAdopterResponse)
                .collect(Collectors.toList());
    }

    public AdopterResponse getAdopterById(Long id) {
        Adopter adopter = findAdopterById(id);
        return entityMapper.toAdopterResponse(adopter);
    }

    public Adopter getAdopterEntityById(Long id) {
        return findAdopterById(id);
    }

    private Adopter findAdopterById(Long id) {
        return adopterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Adopter with id " + id + " not found"));
    }
}
