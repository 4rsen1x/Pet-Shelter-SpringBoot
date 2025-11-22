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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdoptionApplicationServiceTest {

    @Mock
    private AdoptionApplicationRepository applicationRepository;

    @Mock
    private PetRepository petRepository;

    @Mock
    private AdopterService adopterService;

    @Mock
    private EntityMapper entityMapper;

    @InjectMocks
    private AdoptionApplicationService applicationService;

    @Test
    void shouldCreateApplication() {
        Breed breed = Breed.builder().id(1L).name("Labrador").build();
        Pet pet = Pet.builder().id(1L).name("Max").breed(breed).status(PetStatus.AVAILABLE).build();
        Adopter adopter = Adopter.builder().id(1L).firstName("John").build();

        AdoptionApplicationRequest request = AdoptionApplicationRequest.builder()
                .petId(1L)
                .adopterId(1L)
                .applicationDate(LocalDate.now())
                .build();

        AdoptionApplication application = AdoptionApplication.builder()
                .id(1L)
                .pet(pet)
                .adopter(adopter)
                .status(ApplicationStatus.PENDING)
                .applicationDate(LocalDate.now())
                .build();

        AdoptionApplicationResponse expectedResponse = AdoptionApplicationResponse.builder()
                .id(1L)
                .status(ApplicationStatus.PENDING)
                .build();

        when(petRepository.findById(1L)).thenReturn(Optional.of(pet));
        when(adopterService.getAdopterEntityById(1L)).thenReturn(adopter);
        when(applicationRepository.hasActiveApplicationForPet(1L, 1L)).thenReturn(false);
        when(applicationRepository.save(any(AdoptionApplication.class))).thenReturn(application);
        when(entityMapper.toApplicationResponse(application)).thenReturn(expectedResponse);

        AdoptionApplicationResponse response = applicationService.createApplication(request);

        assertThat(response).isNotNull();
        assertThat(response.getStatus()).isEqualTo(ApplicationStatus.PENDING);
        verify(applicationRepository).save(any(AdoptionApplication.class));
    }

    @Test
    void shouldThrowExceptionWhenActiveApplicationExists() {
        AdoptionApplicationRequest request = AdoptionApplicationRequest.builder()
                .petId(1L)
                .adopterId(1L)
                .applicationDate(LocalDate.now())
                .build();

        Pet pet = Pet.builder().id(1L).name("Max").build();
        Adopter adopter = Adopter.builder().id(1L).firstName("John").build();

        when(petRepository.findById(1L)).thenReturn(Optional.of(pet));
        when(adopterService.getAdopterEntityById(1L)).thenReturn(adopter);
        when(applicationRepository.hasActiveApplicationForPet(1L, 1L)).thenReturn(true);

        assertThatThrownBy(() -> applicationService.createApplication(request))
                .isInstanceOf(InvalidApplicationException.class)
                .hasMessageContaining("already has an active application");

        verify(applicationRepository, never()).save(any(AdoptionApplication.class));
    }

    @Test
    void shouldApproveApplication() {
        Breed breed = Breed.builder().id(1L).name("Labrador").build();
        Pet pet = Pet.builder().id(1L).name("Max").breed(breed).status(PetStatus.AVAILABLE).build();
        Adopter adopter = Adopter.builder().id(1L).firstName("John").build();

        AdoptionApplication application = AdoptionApplication.builder()
                .id(1L)
                .pet(pet)
                .adopter(adopter)
                .status(ApplicationStatus.PENDING)
                .applicationDate(LocalDate.now())
                .build();

        ApplicationDecisionRequest decision = ApplicationDecisionRequest.builder()
                .reason("Good match")
                .build();

        AdoptionApplicationResponse expectedResponse = AdoptionApplicationResponse.builder()
                .id(1L)
                .status(ApplicationStatus.APPROVED)
                .build();

        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));
        when(applicationRepository.save(application)).thenReturn(application);
        when(petRepository.save(pet)).thenReturn(pet);
        when(entityMapper.toApplicationResponse(application)).thenReturn(expectedResponse);

        AdoptionApplicationResponse response = applicationService.approveApplication(1L, decision);

        assertThat(response.getStatus()).isEqualTo(ApplicationStatus.APPROVED);
        assertThat(pet.getStatus()).isEqualTo(PetStatus.ADOPTED);
        verify(petRepository).save(pet);
    }

    @Test
    void shouldThrowExceptionWhenApprovingNonPendingApplication() {
        AdoptionApplication application = AdoptionApplication.builder()
                .id(1L)
                .status(ApplicationStatus.APPROVED)
                .build();

        ApplicationDecisionRequest decision = ApplicationDecisionRequest.builder().build();

        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));

        assertThatThrownBy(() -> applicationService.approveApplication(1L, decision))
                .isInstanceOf(InvalidApplicationException.class)
                .hasMessageContaining("can only be approved if it is pending");
    }

    @Test
    void shouldRejectApplication() {
        Breed breed = Breed.builder().id(1L).name("Labrador").build();
        Pet pet = Pet.builder().id(1L).name("Max").breed(breed).build();
        Adopter adopter = Adopter.builder().id(1L).firstName("John").build();

        AdoptionApplication application = AdoptionApplication.builder()
                .id(1L)
                .pet(pet)
                .adopter(adopter)
                .status(ApplicationStatus.PENDING)
                .applicationDate(LocalDate.now())
                .build();

        ApplicationDecisionRequest decision = ApplicationDecisionRequest.builder()
                .reason("Not suitable")
                .build();

        AdoptionApplicationResponse expectedResponse = AdoptionApplicationResponse.builder()
                .id(1L)
                .status(ApplicationStatus.REJECTED)
                .build();

        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));
        when(applicationRepository.save(application)).thenReturn(application);
        when(entityMapper.toApplicationResponse(application)).thenReturn(expectedResponse);

        AdoptionApplicationResponse response = applicationService.rejectApplication(1L, decision);

        assertThat(response.getStatus()).isEqualTo(ApplicationStatus.REJECTED);
    }

    @Test
    void shouldCancelApplication() {
        AdoptionApplication application = AdoptionApplication.builder()
                .id(1L)
                .status(ApplicationStatus.PENDING)
                .build();

        AdoptionApplicationResponse expectedResponse = AdoptionApplicationResponse.builder()
                .id(1L)
                .status(ApplicationStatus.CANCELLED)
                .build();

        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));
        when(applicationRepository.save(application)).thenReturn(application);
        when(entityMapper.toApplicationResponse(application)).thenReturn(expectedResponse);

        AdoptionApplicationResponse response = applicationService.cancelApplication(1L);

        assertThat(response.getStatus()).isEqualTo(ApplicationStatus.CANCELLED);
    }

    @Test
    void shouldGetAllApplications() {
        AdoptionApplication application = AdoptionApplication.builder().id(1L).build();
        AdoptionApplicationResponse response = AdoptionApplicationResponse.builder().id(1L).build();

        when(applicationRepository.findAll()).thenReturn(Arrays.asList(application));
        when(entityMapper.toApplicationResponse(application)).thenReturn(response);

        List<AdoptionApplicationResponse> responses = applicationService.getAllApplications(null);

        assertThat(responses).hasSize(1);
        verify(applicationRepository).findAll();
    }

    @Test
    void shouldGetApplicationsByStatus() {
        AdoptionApplication application = AdoptionApplication.builder().id(1L).build();
        AdoptionApplicationResponse response = AdoptionApplicationResponse.builder().id(1L).build();

        when(applicationRepository.findByStatus(ApplicationStatus.PENDING))
                .thenReturn(Arrays.asList(application));
        when(entityMapper.toApplicationResponse(application)).thenReturn(response);

        List<AdoptionApplicationResponse> responses = applicationService
                .getAllApplications(ApplicationStatus.PENDING);

        assertThat(responses).hasSize(1);
        verify(applicationRepository).findByStatus(ApplicationStatus.PENDING);
    }
}
