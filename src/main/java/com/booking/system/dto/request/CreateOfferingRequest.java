package com.booking.system.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(description = "Request payload to create a new offering/section for a course")
public record CreateOfferingRequest(

        @NotBlank(message = "Offering title is required")
        @Schema(description = "Title of the offering/batch", example = "Saturday Batch")
        String title,

        @Schema(description = "Optional description", example = "8-week Saturday morning batch")
        String description,

        @NotNull(message = "Course ID is required")
        @Schema(description = "ID of the course this offering belongs to", example = "1")
        Long courseId,

        @Positive(message = "Max capacity must be a positive number")
        @Schema(description = "Optional max number of students (null = unlimited)", example = "20")
        Integer maxCapacity
) {}
