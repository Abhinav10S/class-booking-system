package com.booking.system.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Request payload to register a new parent/student")
public record CreateParentRequest(

        @NotBlank(message = "Name is required")
        @Schema(description = "Full name of the parent/student", example = "ABC XYZ")
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        @Schema(description = "Unique email address", example = "abc@example.com")
        String email,

        @NotBlank(message = "Timezone is required")
        @Schema(description = "IANA timezone identifier", example = "Asia/Kolkata")
        String timezone
) {}
