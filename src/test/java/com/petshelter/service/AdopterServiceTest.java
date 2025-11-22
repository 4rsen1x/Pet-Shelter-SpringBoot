package com.petshelter.service;

import com.petshelter.dto.AdopterRequest;
import com.petshelter.dto.AdopterResponse;
import com.petshelter.entity.Adopter;
import com.petshelter.exception.DuplicateResourceException;
import com.petshelter.exception.ResourceNotFoundException;
import com.petshelter.mapper.EntityMapper;
import com.petshelter.repository.AdopterRepository;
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
class AdopterServiceTest {

    @Mock
    private AdopterRepository adopterRepository;

    @Mock
    private EntityMapper entityMapper;

    @InjectMocks
    private AdopterService adopterService;

    @Test
    void shouldCreateAdopter() {
        AdopterRequest request = AdopterRequest.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phone("+1234567890")
                .address("123 Main St")
                .build();

        Adopter adopter = Adopter.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phone("+1234567890")
                .address("123 Main St")
                .build();

        AdopterResponse expectedResponse = AdopterResponse.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .build();

        when(adopterRepository.existsByEmail("john.doe@example.com")).thenReturn(false);
        when(adopterRepository.existsByPhone("+1234567890")).thenReturn(false);
        when(adopterRepository.save(any(Adopter.class))).thenReturn(adopter);
        when(entityMapper.toAdopterResponse(adopter)).thenReturn(expectedResponse);

        AdopterResponse response = adopterService.createAdopter(request);

        assertThat(response).isNotNull();
        assertThat(response.getFirstName()).isEqualTo("John");
        verify(adopterRepository).save(any(Adopter.class));
    }

    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {
        AdopterRequest request = AdopterRequest.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phone("+1234567890")
                .address("123 Main St")
                .build();

        when(adopterRepository.existsByEmail("john.doe@example.com")).thenReturn(true);

        assertThatThrownBy(() -> adopterService.createAdopter(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("Email");

        verify(adopterRepository, never()).save(any(Adopter.class));
    }

    @Test
    void shouldThrowExceptionWhenPhoneAlreadyExists() {
        AdopterRequest request = AdopterRequest.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phone("+1234567890")
                .address("123 Main St")
                .build();

        when(adopterRepository.existsByEmail("john.doe@example.com")).thenReturn(false);
        when(adopterRepository.existsByPhone("+1234567890")).thenReturn(true);

        assertThatThrownBy(() -> adopterService.createAdopter(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("Phone");

        verify(adopterRepository, never()).save(any(Adopter.class));
    }

    @Test
    void shouldGetAllAdopters() {
        Adopter adopter = Adopter.builder().id(1L).firstName("John").build();
        AdopterResponse response = AdopterResponse.builder().id(1L).firstName("John").build();

        when(adopterRepository.findAll()).thenReturn(Arrays.asList(adopter));
        when(entityMapper.toAdopterResponse(adopter)).thenReturn(response);

        List<AdopterResponse> responses = adopterService.getAllAdopters();

        assertThat(responses).hasSize(1);
        verify(adopterRepository).findAll();
    }

    @Test
    void shouldGetAdopterById() {
        Adopter adopter = Adopter.builder().id(1L).firstName("John").build();
        AdopterResponse response = AdopterResponse.builder().id(1L).firstName("John").build();

        when(adopterRepository.findById(1L)).thenReturn(Optional.of(adopter));
        when(entityMapper.toAdopterResponse(adopter)).thenReturn(response);

        AdopterResponse result = adopterService.getAdopterById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    void shouldThrowExceptionWhenAdopterNotFound() {
        when(adopterRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> adopterService.getAdopterById(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("not found");
    }
}
