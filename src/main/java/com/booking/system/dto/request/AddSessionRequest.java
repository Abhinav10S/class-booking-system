package com.booking.system.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

@Schema(description = "Request payload to add a single session to an offering")
public record AddSessionRequest(

        @NotNull(message = "Start time is required")
        @Schema(description = "Session start time in ISO-8601 UTC format", example = "2025-06-07T10:00:00Z")
        Instant startTime,

        @NotNull(message = "End time is required")
        @Schema(
            description = "Session end time in ISO-8601 UTC format",
            example = "2025-06-07T11:00:00Z"
        )
        Instant endTime
) {}
