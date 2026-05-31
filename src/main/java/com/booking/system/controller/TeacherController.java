package com.booking.system.controller;

import com.booking.system.dto.request.AddSessionRequest;
import com.booking.system.dto.request.BulkAddSessionsRequest;
import com.booking.system.dto.request.CreateOfferingRequest;
import com.booking.system.dto.request.CreateTeacherRequest;
import com.booking.system.dto.response.ApiResponse;
import com.booking.system.dto.response.OfferingResponse;
import com.booking.system.dto.response.SessionResponse;
import com.booking.system.dto.response.TeacherResponse;
import com.booking.system.service.TeacherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/teachers")
@RequiredArgsConstructor
@Tag(name = "Teacher APIs", description = "APIs for teachers to manage offerings and sessions")
public class TeacherController {

    private final TeacherService teacherService;

    // ── Registration ─────────────────────────────────────────────────────────

    @PostMapping("/register")
    @Operation(
        summary = "Register a new teacher",
        description = "Registers a new teacher with their timezone. The timezone must be a valid IANA identifier (e.g., 'America/New_York')."
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Teacher registered successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation error or duplicate email")
    })
    public ResponseEntity<ApiResponse<TeacherResponse>> registerTeacher(
            @Valid @RequestBody CreateTeacherRequest request) {
        TeacherResponse response = teacherService.registerTeacher(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Teacher registered successfully"));
    }

    // ── Offerings ─────────────────────────────────────────────────────────────

    @PostMapping("/{teacherId}/offerings")
    @Operation(
        summary = "Create an offering",
        description = "Creates a new offering/batch for an existing course. The teacher must specify the course ID."
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Offering created successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Teacher or course not found")
    })
    public ResponseEntity<ApiResponse<OfferingResponse>> createOffering(
            @Parameter(description = "Teacher ID", example = "1")
            @PathVariable Long teacherId,
            @Valid @RequestBody CreateOfferingRequest request) {
        OfferingResponse response = teacherService.createOffering(teacherId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Offering created successfully"));
    }

    @GetMapping("/{teacherId}/offerings")
    @Operation(
        summary = "Get teacher's offerings",
        description = "Returns all offerings created by this teacher, with their sessions shown in the teacher's timezone."
    )
    public ResponseEntity<ApiResponse<List<OfferingResponse>>> getTeacherOfferings(
            @Parameter(description = "Teacher ID", example = "1")
            @PathVariable Long teacherId) {
        List<OfferingResponse> offerings = teacherService.getTeacherOfferings(teacherId);
        return ResponseEntity.ok(ApiResponse.success(offerings));
    }

    // ── Sessions ──────────────────────────────────────────────────────────────

    @PostMapping("/{teacherId}/offerings/{offeringId}/sessions")
    @Operation(
        summary = "Add a single session to an offering",
        description = """
            Adds one session to an offering. Times must be provided in UTC (ISO-8601).
            The response shows times in the teacher's local timezone for convenience.
            
            Example: a teacher in 'America/New_York' (UTC-5) who wants a 6 PM session
            should pass startTime as '2025-06-07T23:00:00Z'.
            """
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Session added"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid time range"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Teacher or offering not found")
    })
    public ResponseEntity<ApiResponse<SessionResponse>> addSession(
            @Parameter(description = "Teacher ID", example = "1") @PathVariable Long teacherId,
            @Parameter(description = "Offering ID", example = "1") @PathVariable Long offeringId,
            @Valid @RequestBody AddSessionRequest request) {
        SessionResponse response = teacherService.addSession(teacherId, offeringId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Session added successfully"));
    }

    @PostMapping("/{teacherId}/offerings/{offeringId}/sessions/bulk")
    @Operation(
        summary = "Add multiple sessions to an offering at once",
        description = "Bulk-adds sessions to an offering. Useful for creating a full weekly/monthly schedule in one request."
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Sessions added"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation error")
    })
    public ResponseEntity<ApiResponse<List<SessionResponse>>> addSessions(
            @Parameter(description = "Teacher ID", example = "1") @PathVariable Long teacherId,
            @Parameter(description = "Offering ID", example = "1") @PathVariable Long offeringId,
            @Valid @RequestBody BulkAddSessionsRequest request) {
        List<SessionResponse> sessions = teacherService.addSessions(teacherId, offeringId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(sessions,
                        sessions.size() + " session(s) added successfully"));
    }
}
