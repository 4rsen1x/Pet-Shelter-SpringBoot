package com.petshelter.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.petshelter.dto.PetRequest;
import com.petshelter.dto.PetResponse;
import com.petshelter.entity.PetStatus;
import com.petshelter.exception.GlobalExceptionHandler;
import com.petshelter.exception.ResourceNotFoundException;
import com.petshelter.service.PetService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PetController.class)
@Import(GlobalExceptionHandler.class)
class PetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PetService petService;

    @Test
    void shouldCreatePet() throws Exception {
        PetRequest request = PetRequest.builder()
                .name("Max")
                .breedId(1L)
                .age(3)
                .description("Friendly dog")
                .arrivalDate(LocalDate.now())
                .build();

        PetResponse response = PetResponse.builder()
                .id(1L)
                .name("Max")
                .age(3)
                .status(PetStatus.AVAILABLE)
                .build();

        when(petService.createPet(any(PetRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Max"));
    }

    @Test
    void shouldGetAllPets() throws Exception {
        PetResponse pet1 = PetResponse.builder().id(1L).name("Max").build();
        PetResponse pet2 = PetResponse.builder().id(2L).name("Buddy").build();

        when(petService.getAllPets(null, null)).thenReturn(Arrays.asList(pet1, pet2));

        mockMvc.perform(get("/api/pets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void shouldGetPetsWithFilters() throws Exception {
        PetResponse pet = PetResponse.builder().id(1L).name("Max").build();

        when(petService.getAllPets(1L, 3)).thenReturn(Arrays.asList(pet));

        mockMvc.perform(get("/api/pets")
                        .param("breedId", "1")
                        .param("age", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void shouldGetPetById() throws Exception {
        PetResponse response = PetResponse.builder().id(1L).name("Max").build();

        when(petService.getPetById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/pets/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Max"));
    }

    @Test
    void shouldReturnNotFoundWhenPetDoesNotExist() throws Exception {
        when(petService.getPetById(999L))
                .thenThrow(new ResourceNotFoundException("Pet not found"));

        mockMvc.perform(get("/api/pets/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldUpdatePet() throws Exception {
        PetRequest request = PetRequest.builder()
                .name("Maximus")
                .breedId(1L)
                .age(4)
                .arrivalDate(LocalDate.now())
                .build();

        PetResponse response = PetResponse.builder()
                .id(1L)
                .name("Maximus")
                .age(4)
                .build();

        when(petService.updatePet(eq(1L), any(PetRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/pets/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Maximus"));
    }

    @Test
    void shouldDeletePet() throws Exception {
        doNothing().when(petService).deletePet(1L);

        mockMvc.perform(delete("/api/pets/1"))
                .andExpect(status().isNoContent());
    }
}
