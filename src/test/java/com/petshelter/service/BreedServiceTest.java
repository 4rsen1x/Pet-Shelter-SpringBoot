package com.petshelter.service;

import com.petshelter.dto.BreedRequest;
import com.petshelter.dto.BreedResponse;
import com.petshelter.entity.Breed;
import com.petshelter.entity.BreedSize;
import com.petshelter.exception.DuplicateResourceException;
import com.petshelter.exception.ResourceNotFoundException;
import com.petshelter.mapper.EntityMapper;
import com.petshelter.repository.BreedRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BreedServiceTest {

    @Mock
    private BreedRepository breedRepository;

    @Mock
    private EntityMapper entityMapper;

    @InjectMocks
    private BreedService breedService;

    @Test
    void shouldCreateBreed() {
        BreedRequest request = BreedRequest.builder()
                .name("Labrador")
                .size(BreedSize.LARGE)
                .build();

        Breed breed = Breed.builder()
                .id(1L)
                .name("Labrador")
                .size(BreedSize.LARGE)
                .build();

        BreedResponse expectedResponse = BreedResponse.builder()
                .id(1L)
                .name("Labrador")
                .size(BreedSize.LARGE)
                .build();

        when(breedRepository.existsByName("Labrador")).thenReturn(false);
        when(breedRepository.save(any(Breed.class))).thenReturn(breed);
        when(entityMapper.toBreedResponse(breed)).thenReturn(expectedResponse);

        BreedResponse response = breedService.createBreed(request);

        assertThat(response).isNotNull();
        assertThat(response.getName()).isEqualTo("Labrador");
        verify(breedRepository).save(any(Breed.class));
    }

    @Test
    void shouldThrowExceptionWhenCreatingDuplicateBreed() {
        BreedRequest request = BreedRequest.builder()
                .name("Labrador")
                .size(BreedSize.LARGE)
                .build();

        when(breedRepository.existsByName("Labrador")).thenReturn(true);

        assertThatThrownBy(() -> breedService.createBreed(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("already exists");

        verify(breedRepository, never()).save(any(Breed.class));
    }

    @Test
    void shouldGetAllBreeds() {
        Breed breed1 = Breed.builder().id(1L).name("Labrador").size(BreedSize.LARGE).build();
        Breed breed2 = Breed.builder().id(2L).name("Beagle").size(BreedSize.SMALL).build();

        BreedResponse response1 = BreedResponse.builder().id(1L).name("Labrador").size(BreedSize.LARGE).build();
        BreedResponse response2 = BreedResponse.builder().id(2L).name("Beagle").size(BreedSize.SMALL).build();

        when(breedRepository.findAll()).thenReturn(Arrays.asList(breed1, breed2));
        when(entityMapper.toBreedResponse(breed1)).thenReturn(response1);
        when(entityMapper.toBreedResponse(breed2)).thenReturn(response2);

        List<BreedResponse> responses = breedService.getAllBreeds();

        assertThat(responses).hasSize(2);
        verify(breedRepository).findAll();
    }

    @Test
    void shouldGetBreedById() {
        Breed breed = Breed.builder().id(1L).name("Labrador").size(BreedSize.LARGE).build();
        BreedResponse expectedResponse = BreedResponse.builder().id(1L).name("Labrador").size(BreedSize.LARGE).build();

        when(breedRepository.findById(1L)).thenReturn(Optional.of(breed));
        when(entityMapper.toBreedResponse(breed)).thenReturn(expectedResponse);

        BreedResponse response = breedService.getBreedById(1L);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
    }

    @Test
    void shouldThrowExceptionWhenBreedNotFound() {
        when(breedRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> breedService.getBreedById(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("not found");
    }
}
