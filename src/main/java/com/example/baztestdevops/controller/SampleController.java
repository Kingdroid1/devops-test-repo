package com.example.baztestdevops.controller;

import com.example.baztestdevops.dto.SampleRequest;
import com.example.baztestdevops.dto.SampleResponse;
import com.example.baztestdevops.entity.SampleEntity;
import com.example.baztestdevops.repository.SampleEntityRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/samples")
@Tag(name = "Sample", description = "Sample entity API")
public class SampleController {

    private final SampleEntityRepository repository;

    public SampleController(SampleEntityRepository repository) {
        this.repository = repository;
    }

    @Operation(summary = "Get all samples", description = "Returns a list of all sample entities")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved list")
    })
    @GetMapping
    public List<SampleResponse> findAll() {
        return repository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Operation(summary = "Get sample by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Found the sample"),
            @ApiResponse(responseCode = "404", description = "Sample not found", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<SampleResponse> findById(
            @Parameter(description = "Sample entity ID") @PathVariable Long id) {
        return repository.findById(id)
                .map(entity -> ResponseEntity.ok(toResponse(entity)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Create a new sample")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Sample created",
                    content = @Content(schema = @Schema(implementation = SampleResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request body", content = @Content)
    })
    @PostMapping
    public ResponseEntity<SampleResponse> create(@Valid @RequestBody SampleRequest request) {
        SampleEntity entity = new SampleEntity();
        entity.setName(request.getName());
        entity.setDescription(request.getDescription());
        SampleEntity saved = repository.save(entity);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved));
    }

    @Operation(summary = "Update an existing sample")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Sample updated"),
            @ApiResponse(responseCode = "404", description = "Sample not found", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid request body", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<SampleResponse> update(
            @Parameter(description = "Sample entity ID") @PathVariable Long id,
            @Valid @RequestBody SampleRequest request) {
        return repository.findById(id)
                .map(entity -> {
                    entity.setName(request.getName());
                    entity.setDescription(request.getDescription());
                    return ResponseEntity.ok(toResponse(repository.save(entity)));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Delete a sample")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Sample deleted"),
            @ApiResponse(responseCode = "404", description = "Sample not found", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Sample entity ID") @PathVariable Long id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    private SampleResponse toResponse(SampleEntity entity) {
        SampleResponse response = new SampleResponse();
        response.setId(entity.getId());
        response.setName(entity.getName());
        response.setDescription(entity.getDescription());
        response.setCreatedAt(entity.getCreatedAt());
        response.setUpdatedAt(entity.getUpdatedAt());
        return response;
    }
}
