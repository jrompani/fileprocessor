package com.kinetic.filesprocessorkinetic.controller;

import com.kinetic.filesprocessorkinetic.dto.*;
import com.kinetic.filesprocessorkinetic.service.ProcessService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/process")
@Tag(name = "Process Management", description = "APIs for managing file processing operations")
public class ProcessController {

    private final ProcessService service;

    public ProcessController(ProcessService service) {
        this.service = service;
    }

    @PostMapping("/start")
    @Operation(
        summary = "Start a new file processing job",
        description = "Creates and starts a new asynchronous file processing job with multiple parallel workers. " +
                      "The process will scan the input folder and process all matching files."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Process started successfully",
            content = @Content(schema = @Schema(implementation = StartProcessResponse.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid request parameters",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    public StartProcessResponse start(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Process configuration",
                required = true,
                content = @Content(schema = @Schema(implementation = StartProcessRequest.class))
            )
            @jakarta.validation.Valid @RequestBody StartProcessRequest request) {
        return service.start(request);
    }

    @GetMapping("/status/{id}")
    @Operation(
        summary = "Get process status",
        description = "Retrieves the current status and progress information for a specific process."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Status retrieved successfully",
            content = @Content(schema = @Schema(implementation = ProcessStatusResponse.class))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Process not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    public ProcessStatusResponse status(
            @Parameter(description = "Process UUID", required = true)
            @PathVariable UUID id) {
        return service.status(id);
    }

    @PostMapping("/stop/{id}")
    @Operation(
        summary = "Stop a running process",
        description = "Immediately stops a running process by interrupting all worker threads. " +
                      "Files currently being processed may be incomplete."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Process stopped successfully",
            content = @Content(schema = @Schema(implementation = StopProcessResponse.class))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Process not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    public StopProcessResponse stop(
            @Parameter(description = "Process UUID", required = true)
            @PathVariable UUID id) {
        return service.stop(id);
    }

    @PostMapping("/pause/{id}")
    @Operation(
        summary = "Pause a running process",
        description = "Pauses a running process gracefully. Workers will complete their current file " +
                      "and then stop. Can be resumed later."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Process paused successfully",
            content = @Content(schema = @Schema(implementation = StopProcessResponse.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Cannot pause process in current state",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Process not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    public StopProcessResponse pause(
            @Parameter(description = "Process UUID", required = true)
            @PathVariable UUID id) {
        return service.pause(id);
    }

    @PostMapping("/resume/{id}")
    @Operation(
        summary = "Resume a paused process",
        description = "Resumes a previously paused or stopped process by restarting the workers. " +
                      "The process will continue from where it left off, skipping already processed files."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Process resumed successfully",
            content = @Content(schema = @Schema(implementation = StartProcessResponse.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Cannot resume process in current state",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Process not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    public StartProcessResponse resume(
            @Parameter(description = "Process UUID", required = true)
            @PathVariable UUID id) {
        return service.resume(id);
    }

    @GetMapping("/list")
    @Operation(
        summary = "List all processes",
        description = "Retrieves a list of all file processing jobs with their current status and progress."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "List retrieved successfully",
            content = @Content(schema = @Schema(implementation = ProcessListResponse.class))
        )
    })
    public List<ProcessListResponse> list() {
        return service.list();
    }

    @GetMapping("/results/{id}")
    @Operation(
        summary = "Get process results",
        description = "Retrieves detailed processing results including statistics, word frequencies, " +
                      "and summaries for all files processed in the job."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Results retrieved successfully",
            content = @Content(schema = @Schema(implementation = ProcessResultsResponse.class))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Process not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    public ProcessResultsResponse results(
            @Parameter(description = "Process UUID", required = true)
            @PathVariable UUID id) {
        return service.results(id);
    }
}
