package com.kinetic.filesprocessorkinetic.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kinetic.filesprocessorkinetic.domain.enums.FileType;
import com.kinetic.filesprocessorkinetic.domain.enums.ProcessStatus;
import com.kinetic.filesprocessorkinetic.dto.StartProcessRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ProcessControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void start_ShouldCreateNewProcess() throws Exception {
        // Given
        StartProcessRequest request = new StartProcessRequest(FileType.TXT, "input");

        // When & Then
        mockMvc.perform(post("/process/start")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.processId").isNotEmpty())
                .andExpect(jsonPath("$.status").value(ProcessStatus.PENDING.name()))
                .andExpect(jsonPath("$.message").value(containsString("started")));
    }

    @Test
    void list_ShouldReturnAllProcesses() throws Exception {
        // When & Then
        mockMvc.perform(get("/process/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void status_ShouldReturn404_WhenProcessNotFound() throws Exception {
        // Given
        String nonExistentId = "00000000-0000-0000-0000-000000000000";

        // When & Then
        mockMvc.perform(get("/process/status/" + nonExistentId))
                .andExpect(status().isNotFound());
    }

    @Test
    void fullWorkflow_StartStatusStopResults() throws Exception {
        // 1. Start process
        StartProcessRequest request = new StartProcessRequest(FileType.TXT, "input");

        MvcResult startResult = mockMvc.perform(post("/process/start")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn();

        String responseBody = startResult.getResponse().getContentAsString();
        String processId = objectMapper.readTree(responseBody).get("processId").asText();

        // 2. Check status
        mockMvc.perform(get("/process/status/" + processId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.processId").value(processId))
                .andExpect(jsonPath("$.status").isNotEmpty());

        // 3. Wait a bit for processing to start
        Thread.sleep(1000);

        // 4. Stop process
        mockMvc.perform(post("/process/stop/" + processId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.processId").value(processId));

        // 5. Get results
        mockMvc.perform(get("/process/results/" + processId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.files").isArray());
    }
}
