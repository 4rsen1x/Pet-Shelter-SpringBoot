package com.petshelter.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.petshelter.dto.AdoptionApplicationRequest;
import com.petshelter.dto.AdoptionApplicationResponse;
import com.petshelter.dto.ApplicationDecisionRequest;
import com.petshelter.entity.ApplicationStatus;
import com.petshelter.exception.GlobalExceptionHandler;
import com.petshelter.exception.InvalidApplicationException;
import com.petshelter.service.AdoptionApplicationService;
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
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdoptionApplicationController.class)
@Import(GlobalExceptionHandler.class)
class AdoptionApplicationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AdoptionApplicationService applicationService;

    @Test
    void shouldCreateApplication() throws Exception {
        AdoptionApplicationRequest request = AdoptionApplicationRequest.builder()
                .petId(1L)
                .adopterId(1L)
                .applicationDate(LocalDate.now())
                .build();

        AdoptionApplicationResponse response = AdoptionApplicationResponse.builder()
                .id(1L)
                .status(ApplicationStatus.PENDING)
                .build();

        when(applicationService.createApplication(any(AdoptionApplicationRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void shouldReturnBadRequestWhenActiveApplicationExists() throws Exception {
        AdoptionApplicationRequest request = AdoptionApplicationRequest.builder()
                .petId(1L)
                .adopterId(1L)
                .applicationDate(LocalDate.now())
                .build();

        when(applicationService.createApplication(any(AdoptionApplicationRequest.class)))
                .thenThrow(new InvalidApplicationException("Active application exists"));

        mockMvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldGetAllApplications() throws Exception {
        AdoptionApplicationResponse app1 = AdoptionApplicationResponse.builder()
                .id(1L)
                .status(ApplicationStatus.PENDING)
                .build();

        when(applicationService.getAllApplications(null)).thenReturn(Arrays.asList(app1));

        mockMvc.perform(get("/api/applications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void shouldGetApplicationsByStatus() throws Exception {
        AdoptionApplicationResponse app1 = AdoptionApplicationResponse.builder()
                .id(1L)
                .status(ApplicationStatus.PENDING)
                .build();

        when(applicationService.getAllApplications(ApplicationStatus.PENDING))
                .thenReturn(Arrays.asList(app1));

        mockMvc.perform(get("/api/applications")
                        .param("status", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void shouldApproveApplication() throws Exception {
        ApplicationDecisionRequest decision = ApplicationDecisionRequest.builder()
                .reason("Good match")
                .build();

        AdoptionApplicationResponse response = AdoptionApplicationResponse.builder()
                .id(1L)
                .status(ApplicationStatus.APPROVED)
                .build();

        when(applicationService.approveApplication(eq(1L), any(ApplicationDecisionRequest.class)))
                .thenReturn(response);

        mockMvc.perform(put("/api/applications/1/approve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(decision)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    void shouldRejectApplication() throws Exception {
        ApplicationDecisionRequest decision = ApplicationDecisionRequest.builder()
                .reason("Not suitable")
                .build();

        AdoptionApplicationResponse response = AdoptionApplicationResponse.builder()
                .id(1L)
                .status(ApplicationStatus.REJECTED)
                .build();

        when(applicationService.rejectApplication(eq(1L), any(ApplicationDecisionRequest.class)))
                .thenReturn(response);

        mockMvc.perform(put("/api/applications/1/reject")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(decision)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REJECTED"));
    }

    @Test
    void shouldCancelApplication() throws Exception {
        AdoptionApplicationResponse response = AdoptionApplicationResponse.builder()
                .id(1L)
                .status(ApplicationStatus.CANCELLED)
                .build();

        when(applicationService.cancelApplication(1L)).thenReturn(response);

        mockMvc.perform(put("/api/applications/1/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }
}
