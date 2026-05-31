package com.booking.system.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Request payload to create a new course")
public record CreateCourseRequest(

        @NotBlank(message = "Course title is required")
        @Schema(description = "Title of the course", example = "Python Coding")
        String title,

        @Schema(description = "Optional description of the course", example = "Learn Python from scratch")
        String description
) {}
