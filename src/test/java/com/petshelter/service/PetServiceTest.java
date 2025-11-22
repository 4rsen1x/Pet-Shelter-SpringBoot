package com.petshelter.service;

import com.petshelter.dto.PetRequest;
import com.petshelter.dto.PetResponse;
import com.petshelter.entity.Breed;
import com.petshelter.entity.BreedSize;
import com.petshelter.entity.Pet;
import com.petshelter.entity.PetStatus;
import com.petshelter.exception.ResourceNotFoundException;
import com.petshelter.mapper.EntityMapper;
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
class PetServiceTest {

    @Mock
    private PetRepository petRepository;

    @Mock
    private BreedService breedService;

    @Mock
    private EntityMapper entityMapper;

    @InjectMocks
    private PetService petService;

    @Test
    void shouldCreatePet() {
        Breed breed = Breed.builder().id(1L).name("Labrador").size(BreedSize.LARGE).build();

        PetRequest request = PetRequest.builder()
                .name("Max")
                .breedId(1L)
                .age(3)
                .description("Friendly dog")
                .arrivalDate(LocalDate.now())
                .build();

        Pet pet = Pet.builder()
                .id(1L)
                .name("Max")
                .breed(breed)
                .age(3)
                .status(PetStatus.AVAILABLE)
                .arrivalDate(LocalDate.now())
                .build();

        PetResponse expectedResponse = PetResponse.builder()
                .id(1L)
                .name("Max")
                .age(3)
                .build();

        when(breedService.getBreedEntityById(1L)).thenReturn(breed);
        when(petRepository.save(any(Pet.class))).thenReturn(pet);
        when(entityMapper.toPetResponse(pet)).thenReturn(expectedResponse);

        PetResponse response = petService.createPet(request);

        assertThat(response).isNotNull();
        assertThat(response.getName()).isEqualTo("Max");
        verify(petRepository).save(any(Pet.class));
    }

    @Test
    void shouldGetAllPetsWithFilters() {
        Pet pet = Pet.builder().id(1L).name("Max").build();
        PetResponse response = PetResponse.builder().id(1L).name("Max").build();

        when(petRepository.findByFilters(1L, 3)).thenReturn(Arrays.asList(pet));
        when(entityMapper.toPetResponse(pet)).thenReturn(response);

        List<PetResponse> responses = petService.getAllPets(1L, 3);

        assertThat(responses).hasSize(1);
        verify(petRepository).findByFilters(1L, 3);
    }

    @Test
    void shouldGetPetById() {
        Pet pet = Pet.builder().id(1L).name("Max").build();
        PetResponse response = PetResponse.builder().id(1L).name("Max").build();

        when(petRepository.findById(1L)).thenReturn(Optional.of(pet));
        when(entityMapper.toPetResponse(pet)).thenReturn(response);

        PetResponse result = petService.getPetById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    void shouldThrowExceptionWhenPetNotFound() {
        when(petRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> petService.getPetById(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("not found");
    }

    @Test
    void shouldUpdatePet() {
        Breed breed = Breed.builder().id(1L).name("Labrador").size(BreedSize.LARGE).build();
        Pet existingPet = Pet.builder()
                .id(1L)
                .name("Max")
                .breed(breed)
                .age(3)
                .status(PetStatus.AVAILABLE)
                .arrivalDate(LocalDate.now())
                .build();

        PetRequest request = PetRequest.builder()
                .name("Maximus")
                .breedId(1L)
                .age(4)
                .arrivalDate(LocalDate.now())
                .build();

        PetResponse expectedResponse = PetResponse.builder()
                .id(1L)
                .name("Maximus")
                .age(4)
                .build();

        when(petRepository.findById(1L)).thenReturn(Optional.of(existingPet));
        when(breedService.getBreedEntityById(1L)).thenReturn(breed);
        when(petRepository.save(any(Pet.class))).thenReturn(existingPet);
        when(entityMapper.toPetResponse(existingPet)).thenReturn(expectedResponse);

        PetResponse response = petService.updatePet(1L, request);

        assertThat(response.getName()).isEqualTo("Maximus");
        verify(petRepository).save(existingPet);
    }

    @Test
    void shouldDeletePet() {
        Pet pet = Pet.builder().id(1L).name("Max").build();

        when(petRepository.findById(1L)).thenReturn(Optional.of(pet));
        doNothing().when(petRepository).delete(pet);

        petService.deletePet(1L);

        verify(petRepository).delete(pet);
    }
}
