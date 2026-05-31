package com.booking.system.dto.response;

import com.booking.system.entity.Teacher;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Teacher profile details")
public record TeacherResponse(
        Long id,
        String name,
        String email,
        String timezone
) {
    public static TeacherResponse of(Teacher teacher) {
        return new TeacherResponse(
                teacher.getId(),
                teacher.getName(),
                teacher.getEmail(),
                teacher.getTimezone()
        );
    }
}
