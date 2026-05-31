package com.booking.system.dto.response;

import com.booking.system.entity.Parent;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Parent/student profile details")
public record ParentResponse(
        Long id,
        String name,
        String email,
        String timezone
) {
    public static ParentResponse of(Parent parent) {
        return new ParentResponse(
                parent.getId(),
                parent.getName(),
                parent.getEmail(),
                parent.getTimezone()
        );
    }
}
