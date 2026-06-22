package com.healthcare.controller;

import com.healthcare.dto.request.PatientRequest;
import com.healthcare.dto.response.ApiResponse;
import com.healthcare.dto.response.AppointmentResponse;
import com.healthcare.dto.response.MedicalRecordResponse;
import com.healthcare.dto.response.PageResponse;
import com.healthcare.dto.response.PatientResponse;
import com.healthcare.service.AppointmentService;
import com.healthcare.service.MedicalRecordService;
import com.healthcare.service.PatientService;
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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/patients")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Patients", description = "Patient profiles, their appointments and medical history")
public class PatientController {

    private final PatientService patientService;
    private final AppointmentService appointmentService;
    private final MedicalRecordService medicalRecordService;

    public PatientController(PatientService patientService,
                            AppointmentService appointmentService,
                            MedicalRecordService medicalRecordService) {
        this.patientService = patientService;
        this.appointmentService = appointmentService;
        this.medicalRecordService = medicalRecordService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a patient profile (admin only)")
    public ResponseEntity<ApiResponse<PatientResponse>> create(@Valid @RequestBody PatientRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.of("Patient created", patientService.create(request)));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List patients (admin only, paginated)")
    public ResponseEntity<ApiResponse<PageResponse<PatientResponse>>> list(
            @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.of(patientService.list(pageable)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a patient by id (owner or admin)")
    public ResponseEntity<ApiResponse<PatientResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.of(patientService.getById(id)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a patient (owner or admin)")
    public ResponseEntity<ApiResponse<PatientResponse>> update(@PathVariable Long id,
                                                              @Valid @RequestBody PatientRequest request) {
        return ResponseEntity.ok(ApiResponse.of("Patient updated", patientService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a patient (soft delete, admin only)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        patientService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/appointments")
    @Operation(summary = "List a patient's appointments (owner or admin)")
    public ResponseEntity<ApiResponse<PageResponse<AppointmentResponse>>> appointments(
            @PathVariable Long id, @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.of(appointmentService.getForPatient(id, pageable)));
    }

    @GetMapping("/{id}/upcoming")
    @Operation(summary = "List a patient's upcoming appointments (owner or admin)")
    public ResponseEntity<ApiResponse<PageResponse<AppointmentResponse>>> upcoming(
            @PathVariable Long id, @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.of(appointmentService.getUpcomingForPatient(id, pageable)));
    }

    @GetMapping("/{id}/history")
    @Operation(summary = "List a patient's medical records (owner or admin)")
    public ResponseEntity<ApiResponse<PageResponse<MedicalRecordResponse>>> history(
            @PathVariable Long id, @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.of(medicalRecordService.getForPatient(id, pageable)));
    }
}
