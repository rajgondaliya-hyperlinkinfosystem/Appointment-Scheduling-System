package com.healthcare.controller;

import com.healthcare.constants.AppConstants;
import com.healthcare.dto.request.BookAppointmentRequest;
import com.healthcare.dto.request.RescheduleRequest;
import com.healthcare.dto.response.ApiResponse;
import com.healthcare.dto.response.AppointmentResponse;
import com.healthcare.dto.response.PageResponse;
import com.healthcare.entity.enums.AppointmentStatus;
import com.healthcare.security.SecurityUtils;
import com.healthcare.service.AppointmentService;
import com.healthcare.service.IdempotencyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/appointments")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Appointments", description = "Booking and lifecycle management of appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final IdempotencyService idempotencyService;

    public AppointmentController(AppointmentService appointmentService, IdempotencyService idempotencyService) {
        this.appointmentService = appointmentService;
        this.idempotencyService = idempotencyService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('PATIENT','ADMIN')")
    @Operation(summary = "Book an appointment (idempotent via Idempotency-Key header)")
    @Parameter(in = ParameterIn.HEADER, name = AppConstants.IDEMPOTENCY_KEY_HEADER,
            description = "Optional client-supplied key to make booking idempotent")
    public ResponseEntity<ApiResponse<AppointmentResponse>> book(
            @Valid @RequestBody BookAppointmentRequest request,
            @RequestHeader(value = AppConstants.IDEMPOTENCY_KEY_HEADER, required = false) String idempotencyKey) {
        Long userId = SecurityUtils.requirePrincipal().getId();
        AppointmentResponse response = idempotencyService.execute(
                idempotencyKey, userId, request, AppointmentResponse.class,
                () -> appointmentService.book(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.of("Appointment booked", response));
    }

    @GetMapping
    @Operation(summary = "Search appointments (role-scoped, paginated)")
    public ResponseEntity<ApiResponse<PageResponse<AppointmentResponse>>> search(
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) Long patientId,
            @RequestParam(required = false) AppointmentStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.of(
                appointmentService.search(doctorId, patientId, status, fromDate, toDate, pageable)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an appointment by id (participant or admin)")
    public ResponseEntity<ApiResponse<AppointmentResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.of(appointmentService.getById(id)));
    }

    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('PATIENT','ADMIN')")
    @Operation(summary = "Cancel an appointment (owner or admin, before the cutoff)")
    public ResponseEntity<ApiResponse<AppointmentResponse>> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.of("Appointment cancelled", appointmentService.cancel(id)));
    }

    @PutMapping("/{id}/reschedule")
    @PreAuthorize("hasAnyRole('PATIENT','ADMIN')")
    @Operation(summary = "Reschedule an appointment to a new slot (owner or admin)")
    public ResponseEntity<ApiResponse<AppointmentResponse>> reschedule(@PathVariable Long id,
                                                                       @Valid @RequestBody RescheduleRequest request) {
        return ResponseEntity.ok(ApiResponse.of("Appointment rescheduled", appointmentService.reschedule(id, request)));
    }

    @PutMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    @Operation(summary = "Mark an appointment completed (owning doctor or admin)")
    public ResponseEntity<ApiResponse<AppointmentResponse>> complete(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.of("Appointment completed", appointmentService.complete(id)));
    }

    @PutMapping("/{id}/no-show")
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    @Operation(summary = "Mark an appointment as no-show (owning doctor or admin)")
    public ResponseEntity<ApiResponse<AppointmentResponse>> noShow(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.of("Appointment marked as no-show", appointmentService.markNoShow(id)));
    }
}
