package com.booking.system.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Request payload for a parent to book an offering")
public record BookOfferingRequest(

        @NotNull(message = "Offering ID is required")
        @Schema(description = "ID of the offering to book", example = "1")
        Long offeringId
) {}
