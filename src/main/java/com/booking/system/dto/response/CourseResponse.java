package com.booking.system.dto.response;

import com.booking.system.entity.Course;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Course details")
public record CourseResponse(
        Long id,
        String title,
        String description
) {
    public static CourseResponse of(Course course) {
        return new CourseResponse(course.getId(), course.getTitle(), course.getDescription());
    }
}
