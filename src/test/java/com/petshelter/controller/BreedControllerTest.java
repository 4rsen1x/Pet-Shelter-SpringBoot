package com.petshelter.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.petshelter.dto.BreedRequest;
import com.petshelter.dto.BreedResponse;
import com.petshelter.entity.BreedSize;
import com.petshelter.exception.DuplicateResourceException;
import com.petshelter.exception.GlobalExceptionHandler;
import com.petshelter.service.BreedService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BreedController.class)
@Import(GlobalExceptionHandler.class)
class BreedControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BreedService breedService;

    @Test
    void shouldCreateBreed() throws Exception {
        BreedRequest request = BreedRequest.builder()
                .name("Labrador")
                .size(BreedSize.LARGE)
                .build();

        BreedResponse response = BreedResponse.builder()
                .id(1L)
                .name("Labrador")
                .size(BreedSize.LARGE)
                .build();

        when(breedService.createBreed(any(BreedRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/breeds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Labrador"));
    }

    @Test
    void shouldReturnBadRequestWhenBreedNameIsInvalid() throws Exception {
        BreedRequest request = BreedRequest.builder()
                .name("L")
                .size(BreedSize.LARGE)
                .build();

        mockMvc.perform(post("/api/breeds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnConflictWhenBreedAlreadyExists() throws Exception {
        BreedRequest request = BreedRequest.builder()
                .name("Labrador")
                .size(BreedSize.LARGE)
                .build();

        when(breedService.createBreed(any(BreedRequest.class)))
                .thenThrow(new DuplicateResourceException("Breed already exists"));

        mockMvc.perform(post("/api/breeds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldGetAllBreeds() throws Exception {
        BreedResponse breed1 = BreedResponse.builder().id(1L).name("Labrador").size(BreedSize.LARGE).build();
        BreedResponse breed2 = BreedResponse.builder().id(2L).name("Beagle").size(BreedSize.SMALL).build();

        when(breedService.getAllBreeds()).thenReturn(Arrays.asList(breed1, breed2));

        mockMvc.perform(get("/api/breeds"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Labrador"));
    }
}
