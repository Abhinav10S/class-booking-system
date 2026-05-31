package com.booking.system.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

@Schema(description = "Request payload to add multiple sessions to an offering at once")
public record BulkAddSessionsRequest(

        @NotEmpty(message = "At least one session is required")
        @Valid
        @Schema(description = "List of sessions to add")
        List<AddSessionRequest> sessions
) {}
