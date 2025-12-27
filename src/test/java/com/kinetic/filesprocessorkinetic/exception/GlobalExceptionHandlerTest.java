package com.kinetic.filesprocessorkinetic.exception;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.kinetic.filesprocessorkinetic.controller.ProcessController;
import com.kinetic.filesprocessorkinetic.service.ProcessService;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProcessController.class)
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProcessService processService;

    @Test
    void handleProcessNotFoundException_ShouldReturn404() throws Exception {
        // Given
        UUID processId = UUID.randomUUID();
        when(processService.status(processId))
                .thenThrow(new ProcessNotFoundException(processId));

        // When & Then
        mockMvc.perform(get("/process/status/" + processId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Process not found with id: " + processId));
    }

    @Test
    void handleIllegalArgumentException_ShouldReturn400() throws Exception {
        // Given
        when(processService.start(any()))
                .thenThrow(new IllegalArgumentException("Invalid input"));

        // When & Then
        mockMvc.perform(post("/process/start")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fileType\":\"TXT\",\"inputFolder\":\"input\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid input"));
    }

    @Test
    void handleHttpMessageNotReadable_ShouldReturn400() throws Exception {
        // When & Then - Invalid JSON
        mockMvc.perform(post("/process/start")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void handleInvalidRequestException_ShouldReturn400() throws Exception {
        // Given
        when(processService.start(any()))
                .thenThrow(new InvalidRequestException("Invalid request"));

        // When & Then
        mockMvc.perform(post("/process/start")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fileType\":\"TXT\",\"inputFolder\":\"input\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid request"));
    }
}
