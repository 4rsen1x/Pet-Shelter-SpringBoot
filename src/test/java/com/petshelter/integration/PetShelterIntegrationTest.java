package com.petshelter.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.petshelter.dto.*;
import com.petshelter.entity.ApplicationStatus;
import com.petshelter.entity.BreedSize;
import com.petshelter.entity.PetStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class PetShelterIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private Long breedId;
    private Long petId;
    private Long adopterId;

    @BeforeEach
    void setUp() throws Exception {
        BreedRequest breedRequest = BreedRequest.builder()
                .name("Labrador-" + System.currentTimeMillis())
                .size(BreedSize.LARGE)
                .build();

        MvcResult breedResult = mockMvc.perform(post("/api/breeds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(breedRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        BreedResponse breedResponse = objectMapper.readValue(
                breedResult.getResponse().getContentAsString(),
                BreedResponse.class);
        breedId = breedResponse.getId();

        PetRequest petRequest = PetRequest.builder()
                .name("Max")
                .breedId(breedId)
                .age(3)
                .description("Friendly dog")
                .arrivalDate(LocalDate.now())
                .build();

        MvcResult petResult = mockMvc.perform(post("/api/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(petRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        PetResponse petResponse = objectMapper.readValue(
                petResult.getResponse().getContentAsString(),
                PetResponse.class);
        petId = petResponse.getId();

        AdopterRequest adopterRequest = AdopterRequest.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe" + System.currentTimeMillis() + "@example.com")
                .phone("+123" + System.currentTimeMillis())
                .address("123 Main St")
                .build();

        MvcResult adopterResult = mockMvc.perform(post("/api/adopters")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(adopterRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        AdopterResponse adopterResponse = objectMapper.readValue(
                adopterResult.getResponse().getContentAsString(),
                AdopterResponse.class);
        adopterId = adopterResponse.getId();
    }

    @Test
    void shouldCompleteAdoptionWorkflow() throws Exception {
        AdoptionApplicationRequest applicationRequest = AdoptionApplicationRequest.builder()
                .petId(petId)
                .adopterId(adopterId)
                .applicationDate(LocalDate.now())
                .build();

        MvcResult applicationResult = mockMvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(applicationRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn();

        AdoptionApplicationResponse applicationResponse = objectMapper.readValue(
                applicationResult.getResponse().getContentAsString(),
                AdoptionApplicationResponse.class);
        Long applicationId = applicationResponse.getId();

        ApplicationDecisionRequest decision = ApplicationDecisionRequest.builder()
                .reason("Perfect match")
                .build();

        mockMvc.perform(put("/api/applications/" + applicationId + "/approve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(decision)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        mockMvc.perform(get("/api/pets/" + petId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ADOPTED"));
    }

    @Test
    void shouldPreventDuplicateActiveApplications() throws Exception {
        AdoptionApplicationRequest request = AdoptionApplicationRequest.builder()
                .petId(petId)
                .adopterId(adopterId)
                .applicationDate(LocalDate.now())
                .build();

        mockMvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldFilterPetsByBreedAndAge() throws Exception {
        mockMvc.perform(get("/api/pets")
                        .param("breedId", breedId.toString())
                        .param("age", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void shouldUpdatePet() throws Exception {
        PetRequest updateRequest = PetRequest.builder()
                .name("Maximus")
                .breedId(breedId)
                .age(4)
                .arrivalDate(LocalDate.now())
                .build();

        mockMvc.perform(put("/api/pets/" + petId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Maximus"))
                .andExpect(jsonPath("$.age").value(4));
    }

    @Test
    void shouldRejectApplication() throws Exception {
        AdoptionApplicationRequest request = AdoptionApplicationRequest.builder()
                .petId(petId)
                .adopterId(adopterId)
                .applicationDate(LocalDate.now())
                .build();

        MvcResult result = mockMvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();

        AdoptionApplicationResponse response = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                AdoptionApplicationResponse.class);

        ApplicationDecisionRequest decision = ApplicationDecisionRequest.builder()
                .reason("Not suitable")
                .build();

        mockMvc.perform(put("/api/applications/" + response.getId() + "/reject")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(decision)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REJECTED"));
    }
}
