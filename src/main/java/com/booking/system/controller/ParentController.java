package com.booking.system.controller;

import com.booking.system.dto.request.BookOfferingRequest;
import com.booking.system.dto.request.CreateParentRequest;
import com.booking.system.dto.response.ApiResponse;
import com.booking.system.dto.response.BookingResponse;
import com.booking.system.dto.response.OfferingResponse;
import com.booking.system.dto.response.ParentResponse;
import com.booking.system.service.ParentService;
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
@RequestMapping("/v1/parents")
@RequiredArgsConstructor
@Tag(name = "Parent APIs", description = "APIs for parents/students to browse and book offerings")
public class ParentController {

    private final ParentService parentService;

    // ── Registration ─────────────────────────────────────────────────────────

    @PostMapping("/register")
    @Operation(
        summary = "Register a new parent/student",
        description = "Registers a new parent with their timezone. Session times will always be shown in this timezone."
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Parent registered"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation error or duplicate email")
    })
    public ResponseEntity<ApiResponse<ParentResponse>> registerParent(
            @Valid @RequestBody CreateParentRequest request) {
        ParentResponse response = parentService.registerParent(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Parent registered successfully"));
    }

    // ── Browse Offerings ──────────────────────────────────────────────────────

    @GetMapping("/{parentId}/offerings")
    @Operation(
        summary = "Get available offerings",
        description = """
            Returns all active offerings available for booking.
            All session times are shown in the **parent's registered timezone**.
            
            This enables a parent in 'Asia/Kolkata' to see all times localized,
            even if the teacher is in 'America/New_York'.
            """
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "List of available offerings"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Parent not found")
    })
    public ResponseEntity<ApiResponse<List<OfferingResponse>>> getAvailableOfferings(
            @Parameter(description = "Parent ID", example = "1")
            @PathVariable Long parentId) {
        List<OfferingResponse> offerings = parentService.getAvailableOfferings(parentId);
        return ResponseEntity.ok(ApiResponse.success(offerings));
    }

    // ── Booking ───────────────────────────────────────────────────────────────

    @PostMapping("/{parentId}/bookings")
    @Operation(
        summary = "Book an offering",
        description = """
            Books an entire offering for the parent (all sessions included).
            
            **Booking Rules enforced:**
            - Parent cannot book the same offering twice.
            - Parent cannot book an offering if any of its sessions overlap with an already-booked session.
            - Fully-booked offerings (at max capacity) cannot be booked.
            - Concurrent booking attempts are handled safely using DB-level locking.
            """
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Booking confirmed"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Conflict: duplicate booking, time overlap, or full capacity"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Parent or offering not found")
    })
    public ResponseEntity<ApiResponse<BookingResponse>> bookOffering(
            @Parameter(description = "Parent ID", example = "1")
            @PathVariable Long parentId,
            @Valid @RequestBody BookOfferingRequest request) {
        BookingResponse booking = parentService.bookOffering(parentId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(booking, "Offering booked successfully"));
    }

    // ── View Bookings ─────────────────────────────────────────────────────────

    @GetMapping("/{parentId}/bookings")
    @Operation(
        summary = "Get parent's bookings",
        description = "Returns all confirmed bookings for the parent. Session times are shown in the parent's timezone."
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "List of bookings"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Parent not found")
    })
    public ResponseEntity<ApiResponse<List<BookingResponse>>> getBookings(
            @Parameter(description = "Parent ID", example = "1")
            @PathVariable Long parentId) {
        List<BookingResponse> bookings = parentService.getBookings(parentId);
        return ResponseEntity.ok(ApiResponse.success(bookings));
    }
}
