package com.healthcare.controller;

import com.healthcare.dto.request.MedicalRecordRequest;
import com.healthcare.dto.response.ApiResponse;
import com.healthcare.dto.response.MedicalRecordResponse;
import com.healthcare.dto.response.PageResponse;
import com.healthcare.service.MedicalRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/medical-records")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Medical Records", description = "Clinical records created after completed appointments")
public class MedicalRecordController {

    private final MedicalRecordService medicalRecordService;

    public MedicalRecordController(MedicalRecordService medicalRecordService) {
        this.medicalRecordService = medicalRecordService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    @Operation(summary = "Create a medical record for a completed appointment (owning doctor or admin)")
    public ResponseEntity<ApiResponse<MedicalRecordResponse>> create(@Valid @RequestBody MedicalRecordRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.of("Medical record created", medicalRecordService.create(request)));
    }

    @GetMapping("/patient/{id}")
    @Operation(summary = "List a patient's medical records (owner or admin)")
    public ResponseEntity<ApiResponse<PageResponse<MedicalRecordResponse>>> forPatient(
            @PathVariable Long id, @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.of(medicalRecordService.getForPatient(id, pageable)));
    }

    @GetMapping("/doctor/{id}")
    @Operation(summary = "List medical records authored by a doctor (owner or admin)")
    public ResponseEntity<ApiResponse<PageResponse<MedicalRecordResponse>>> forDoctor(
            @PathVariable Long id, @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.of(medicalRecordService.getForDoctor(id, pageable)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a medical record by id (participant or admin)")
    public ResponseEntity<ApiResponse<MedicalRecordResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.of(medicalRecordService.getById(id)));
    }
}
