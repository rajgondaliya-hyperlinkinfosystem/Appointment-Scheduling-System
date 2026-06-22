package com.healthcare.controller;

import com.healthcare.dto.request.ConsultationFeeUpdateRequest;
import com.healthcare.dto.request.DoctorLeaveRequest;
import com.healthcare.dto.request.DoctorRequest;
import com.healthcare.dto.response.ApiResponse;
import com.healthcare.dto.response.AppointmentResponse;
import com.healthcare.dto.response.DoctorLeaveResponse;
import com.healthcare.dto.response.DoctorResponse;
import com.healthcare.dto.response.DoctorStatisticsResponse;
import com.healthcare.dto.response.PageResponse;
import com.healthcare.dto.response.TimeSlotResponse;
import com.healthcare.service.AppointmentService;
import com.healthcare.service.DoctorService;
import com.healthcare.service.SlotService;
import com.healthcare.service.StatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/doctors")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Doctors", description = "Doctor management, availability, leave and statistics")
public class DoctorController {

    private final DoctorService doctorService;
    private final SlotService slotService;
    private final AppointmentService appointmentService;
    private final StatisticsService statisticsService;

    public DoctorController(DoctorService doctorService,
                            SlotService slotService,
                            AppointmentService appointmentService,
                            StatisticsService statisticsService) {
        this.doctorService = doctorService;
        this.slotService = slotService;
        this.appointmentService = appointmentService;
        this.statisticsService = statisticsService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a doctor (admin only)")
    public ResponseEntity<ApiResponse<DoctorResponse>> create(@Valid @RequestBody DoctorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.of("Doctor created", doctorService.create(request)));
    }

    @GetMapping
    @Operation(summary = "List/search doctors (paginated)")
    public ResponseEntity<ApiResponse<PageResponse<DoctorResponse>>> list(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String specialization,
            @RequestParam(required = false) Integer minExperience,
            @RequestParam(required = false) Boolean active,
            @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.of(
                doctorService.search(name, specialization, minExperience, active, pageable)));
    }

    @GetMapping("/search")
    @Operation(summary = "Search doctors by criteria (paginated)")
    public ResponseEntity<ApiResponse<PageResponse<DoctorResponse>>> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String specialization,
            @RequestParam(required = false) Integer minExperience,
            @RequestParam(required = false) Boolean active,
            @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.of(
                doctorService.search(name, specialization, minExperience, active, pageable)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a doctor by id")
    public ResponseEntity<ApiResponse<DoctorResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.of(doctorService.getById(id)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update a doctor (admin only)")
    public ResponseEntity<ApiResponse<DoctorResponse>> update(@PathVariable Long id,
                                                              @Valid @RequestBody DoctorRequest request) {
        return ResponseEntity.ok(ApiResponse.of("Doctor updated", doctorService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a doctor (soft delete, admin only)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        doctorService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/availability")
    @Operation(summary = "Get a doctor's slots for a date")
    public ResponseEntity<ApiResponse<List<TimeSlotResponse>>> availability(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(ApiResponse.of(slotService.getAvailability(id, date)));
    }

    @GetMapping("/{id}/appointments")
    @Operation(summary = "List a doctor's appointments (owner or admin)")
    public ResponseEntity<ApiResponse<PageResponse<AppointmentResponse>>> appointments(
            @PathVariable Long id, @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.of(appointmentService.getForDoctor(id, pageable)));
    }

    @GetMapping("/{id}/statistics")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('DOCTOR') and #id == principal.doctorId)")
    @Operation(summary = "Get a doctor's statistics (owner or admin)")
    public ResponseEntity<ApiResponse<DoctorStatisticsResponse>> statistics(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.of(statisticsService.getDoctorStatistics(id)));
    }

    @PostMapping("/{id}/leave")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('DOCTOR') and #id == principal.doctorId)")
    @Operation(summary = "Record a doctor's leave (owner or admin)")
    public ResponseEntity<ApiResponse<DoctorLeaveResponse>> addLeave(@PathVariable Long id,
                                                                     @Valid @RequestBody DoctorLeaveRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.of("Leave recorded", doctorService.addLeave(id, request)));
    }

    @PutMapping("/{id}/consultation-fee")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('DOCTOR') and #id == principal.doctorId)")
    @Operation(summary = "Update a doctor's consultation fee (owner or admin)")
    public ResponseEntity<ApiResponse<DoctorResponse>> updateFee(@PathVariable Long id,
                                                                 @Valid @RequestBody ConsultationFeeUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.of("Consultation fee updated",
                doctorService.updateConsultationFee(id, request)));
    }
}
