package com.booking.system.dto.response;

import com.booking.system.entity.Offering;
import com.booking.system.enums.OfferingStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;

@Schema(description = "Full details of an offering including sessions")
public record OfferingResponse(

        @Schema(description = "Offering ID", example = "1")
        Long id,

        @Schema(description = "Offering title", example = "Saturday Batch")
        String title,

        @Schema(description = "Description", example = "8-week Saturday morning batch")
        String description,

        @Schema(description = "Course ID", example = "1")
        Long courseId,

        @Schema(description = "Course title", example = "Minecraft Coding")
        String courseTitle,

        @Schema(description = "Teacher ID", example = "1")
        Long teacherId,

        @Schema(description = "Teacher name", example = "Alice Johnson")
        String teacherName,

        @Schema(description = "Teacher timezone", example = "America/New_York")
        String teacherTimezone,

        @Schema(description = "Max student capacity (null = unlimited)", example = "20")
        Integer maxCapacity,

        @Schema(description = "Current confirmed booking count", example = "5")
        Long confirmedBookingCount,

        @Schema(description = "Offering status")
        OfferingStatus status,

        @Schema(description = "Sessions in the viewer's timezone")
        List<SessionResponse> sessions,

        @Schema(description = "When the offering was created")
        Instant createdAt
) {
    public static OfferingResponse of(Offering offering, String viewerTimezone, long bookingCount) {
        List<SessionResponse> sessionResponses = offering.getSessions().stream()
                .map(s -> SessionResponse.of(s, viewerTimezone))
                .sorted((a, b) -> a.startTimeUtc().compareTo(b.startTimeUtc()))
                .toList();

        return new OfferingResponse(
                offering.getId(),
                offering.getTitle(),
                offering.getDescription(),
                offering.getCourse().getId(),
                offering.getCourse().getTitle(),
                offering.getTeacher().getId(),
                offering.getTeacher().getName(),
                offering.getTeacher().getTimezone(),
                offering.getMaxCapacity(),
                bookingCount,
                offering.getStatus(),
                sessionResponses,
                offering.getCreatedAt()
        );
    }
}
