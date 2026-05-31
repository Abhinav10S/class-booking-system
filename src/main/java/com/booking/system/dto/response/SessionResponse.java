package com.booking.system.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

@Schema(description = "Session details with optional timezone-converted times")
public record SessionResponse(

        @Schema(description = "Session ID", example = "1")
        Long id,

        @Schema(description = "Offering ID this session belongs to", example = "1")
        Long offeringId,

        @Schema(description = "Teacher ID", example = "1")
        Long teacherId,

        @Schema(description = "Start time in UTC", example = "2025-06-07T10:00:00Z")
        Instant startTimeUtc,

        @Schema(description = "End time in UTC", example = "2025-06-07T11:00:00Z")
        Instant endTimeUtc,

        @Schema(description = "Start time in viewer's local timezone", example = "2025-06-07T15:30:00+05:30")
        String startTimeLocal,

        @Schema(description = "End time in viewer's local timezone", example = "2025-06-07T16:30:00+05:30")
        String endTimeLocal,

        @Schema(description = "Timezone used for local time display", example = "Asia/Kolkata")
        String timezone
) {
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssxxx");

    public static SessionResponse of(
            com.booking.system.entity.Session session,
            String timezone
    ) {
        ZoneId zoneId = ZoneId.of(timezone);
        ZonedDateTime startLocal = session.getStartTime().atZone(zoneId);
        ZonedDateTime endLocal = session.getEndTime().atZone(zoneId);

        return new SessionResponse(
                session.getId(),
                session.getOffering().getId(),
                session.getTeacher().getId(),
                session.getStartTime(),
                session.getEndTime(),
                startLocal.format(FORMATTER),
                endLocal.format(FORMATTER),
                timezone
        );
    }
}
