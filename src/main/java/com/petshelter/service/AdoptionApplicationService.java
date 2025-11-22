package com.petshelter.service;

import com.petshelter.dto.AdoptionApplicationRequest;
import com.petshelter.dto.AdoptionApplicationResponse;
import com.petshelter.dto.ApplicationDecisionRequest;
import com.petshelter.entity.*;
import com.petshelter.exception.InvalidApplicationException;
import com.petshelter.exception.ResourceNotFoundException;
import com.petshelter.mapper.EntityMapper;
import com.petshelter.repository.AdoptionApplicationRepository;
import com.petshelter.repository.PetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdoptionApplicationService {

    private final AdoptionApplicationRepository applicationRepository;
    private final PetRepository petRepository;
    private final AdopterService adopterService;
    private final EntityMapper entityMapper;

    @Transactional
    public AdoptionApplicationResponse createApplication(AdoptionApplicationRequest request) {
        Pet pet = petRepository.findById(request.getPetId())
                .orElseThrow(() -> new ResourceNotFoundException("Pet with id " + request.getPetId() + " not found"));

        Adopter adopter = adopterService.getAdopterEntityById(request.getAdopterId());

        if (applicationRepository.hasActiveApplicationForPet(pet.getId(), adopter.getId())) {
            throw new InvalidApplicationException(
                    "Adopter already has an active application for this pet");
        }

        AdoptionApplication application = AdoptionApplication.builder()
                .pet(pet)
                .adopter(adopter)
                .status(ApplicationStatus.PENDING)
                .applicationDate(request.getApplicationDate())
                .build();

        AdoptionApplication saved = applicationRepository.save(application);
        return entityMapper.toApplicationResponse(saved);
    }

    public List<AdoptionApplicationResponse> getAllApplications(ApplicationStatus status) {
        List<AdoptionApplication> applications = status == null
                ? applicationRepository.findAll()
                : applicationRepository.findByStatus(status);

        return applications.stream()
                .map(entityMapper::toApplicationResponse)
                .collect(Collectors.toList());
    }

    public AdoptionApplicationResponse getApplicationById(Long id) {
        AdoptionApplication application = findApplicationById(id);
        return entityMapper.toApplicationResponse(application);
    }

    @Transactional
    public AdoptionApplicationResponse approveApplication(Long id, ApplicationDecisionRequest decision) {
        AdoptionApplication application = findApplicationById(id);

        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new InvalidApplicationException(
                    "Application can only be approved if it is pending");
        }

        application.setStatus(ApplicationStatus.APPROVED);
        application.setDecisionDate(LocalDate.now());
        application.setDecisionReason(decision.getReason());

        Pet pet = application.getPet();
        pet.setStatus(PetStatus.ADOPTED);
        petRepository.save(pet);

        AdoptionApplication updated = applicationRepository.save(application);
        return entityMapper.toApplicationResponse(updated);
    }

    @Transactional
    public AdoptionApplicationResponse rejectApplication(Long id, ApplicationDecisionRequest decision) {
        AdoptionApplication application = findApplicationById(id);

        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new InvalidApplicationException(
                    "Application can only be rejected if it is pending");
        }

        application.setStatus(ApplicationStatus.REJECTED);
        application.setDecisionDate(LocalDate.now());
        application.setDecisionReason(decision.getReason());

        AdoptionApplication updated = applicationRepository.save(application);
        return entityMapper.toApplicationResponse(updated);
    }

    @Transactional
    public AdoptionApplicationResponse cancelApplication(Long id) {
        AdoptionApplication application = findApplicationById(id);

        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new InvalidApplicationException(
                    "Only pending applications can be cancelled");
        }

        application.setStatus(ApplicationStatus.CANCELLED);

        AdoptionApplication updated = applicationRepository.save(application);
        return entityMapper.toApplicationResponse(updated);
    }

    private AdoptionApplication findApplicationById(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Adoption application with id " + id + " not found"));
    }
}
