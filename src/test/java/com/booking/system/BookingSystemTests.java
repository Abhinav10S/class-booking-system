package com.booking.system;

import com.booking.system.dto.response.SessionResponse;
import com.booking.system.entity.Offering;
import com.booking.system.entity.Session;
import com.booking.system.entity.Teacher;
import com.booking.system.util.TimezoneUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Instant;

import static org.assertj.core.api.Assertions.*;

class BookingSystemTests {

    // ─── Timezone Validation ─────────────────────────────────────────────────

    @Test
    @DisplayName("Valid IANA timezones should pass validation")
    void validTimezones_shouldPass() {
        assertThatNoException().isThrownBy(() -> TimezoneUtil.validate("America/New_York"));
        assertThatNoException().isThrownBy(() -> TimezoneUtil.validate("Asia/Kolkata"));
        assertThatNoException().isThrownBy(() -> TimezoneUtil.validate("Europe/London"));
        assertThatNoException().isThrownBy(() -> TimezoneUtil.validate("UTC"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"EST", "IST", "invalid/zone", "GMT+5:30", ""})
    @DisplayName("Non-IANA or ambiguous timezone strings should fail validation")
    void invalidTimezones_shouldFail(String tz) {
        assertThat(TimezoneUtil.isValid(tz)).isFalse();
    }

    // ─── Session Timezone Conversion ─────────────────────────────────────────

    @Test
    @DisplayName("Session in UTC should be correctly displayed in Asia/Kolkata (+5:30)")
    void sessionResponse_convertsUtcToKolkata() {
        // 2025-06-07T22:00:00Z = 2025-06-08T03:30:00+05:30
        Instant start = Instant.parse("2025-06-07T22:00:00Z");
        Instant end   = Instant.parse("2025-06-07T23:00:00Z");

        Session session = buildSession(start, end);
        SessionResponse resp = SessionResponse.of(session, "Asia/Kolkata");

        assertThat(resp.startTimeUtc()).isEqualTo(start);
        assertThat(resp.startTimeLocal()).startsWith("2025-06-08T03:30:00");
        assertThat(resp.endTimeLocal()).startsWith("2025-06-08T04:30:00");
        assertThat(resp.timezone()).isEqualTo("Asia/Kolkata");
    }

    @Test
    @DisplayName("Session in UTC should be correctly displayed in America/New_York (UTC-4 in summer)")
    void sessionResponse_convertsUtcToNewYork() {
        // 2025-06-07T22:00:00Z = 2025-06-07T18:00:00-04:00
        Instant start = Instant.parse("2025-06-07T22:00:00Z");
        Instant end   = Instant.parse("2025-06-07T23:00:00Z");

        Session session = buildSession(start, end);
        SessionResponse resp = SessionResponse.of(session, "America/New_York");

        assertThat(resp.startTimeLocal()).startsWith("2025-06-07T18:00:00");
        assertThat(resp.endTimeLocal()).startsWith("2025-06-07T19:00:00");
    }

    // ─── Overlap Logic ───────────────────────────────────────────────────────

    @Test
    @DisplayName("Non-overlapping sessions should not conflict")
    void nonOverlappingSessions_shouldNotConflict() {
        // Session A: 10:00–11:00 UTC
        // Session B: 11:00–12:00 UTC (starts exactly when A ends — NOT an overlap)
        Instant aStart = Instant.parse("2025-06-07T10:00:00Z");
        Instant aEnd   = Instant.parse("2025-06-07T11:00:00Z");
        Instant bStart = Instant.parse("2025-06-07T11:00:00Z");
        Instant bEnd   = Instant.parse("2025-06-07T12:00:00Z");

        boolean overlaps = aStart.isBefore(bEnd) && aEnd.isAfter(bStart);
        assertThat(overlaps).isFalse();
    }

    @Test
    @DisplayName("Overlapping sessions should be detected")
    void overlappingSessions_shouldConflict() {
        // Session A: 10:00–11:00 UTC
        // Session B: 10:30–11:30 UTC — overlaps by 30 minutes
        Instant aStart = Instant.parse("2025-06-07T10:00:00Z");
        Instant aEnd   = Instant.parse("2025-06-07T11:00:00Z");
        Instant bStart = Instant.parse("2025-06-07T10:30:00Z");
        Instant bEnd   = Instant.parse("2025-06-07T11:30:00Z");

        boolean overlaps = aStart.isBefore(bEnd) && aEnd.isAfter(bStart);
        assertThat(overlaps).isTrue();
    }

    @Test
    @DisplayName("Session B fully contained in A should overlap")
    void containedSession_shouldConflict() {
        // Session A: 09:00–12:00 UTC
        // Session B: 10:00–11:00 UTC — fully inside A
        Instant aStart = Instant.parse("2025-06-07T09:00:00Z");
        Instant aEnd   = Instant.parse("2025-06-07T12:00:00Z");
        Instant bStart = Instant.parse("2025-06-07T10:00:00Z");
        Instant bEnd   = Instant.parse("2025-06-07T11:00:00Z");

        boolean overlaps = aStart.isBefore(bEnd) && aEnd.isAfter(bStart);
        assertThat(overlaps).isTrue();
    }

    @Test
    @DisplayName("Sessions on different days should not conflict")
    void differentDaySessions_shouldNotConflict() {
        Instant aStart = Instant.parse("2025-06-07T22:00:00Z");
        Instant aEnd   = Instant.parse("2025-06-07T23:00:00Z");
        Instant bStart = Instant.parse("2025-06-14T22:00:00Z");
        Instant bEnd   = Instant.parse("2025-06-14T23:00:00Z");

        boolean overlaps = aStart.isBefore(bEnd) && aEnd.isAfter(bStart);
        assertThat(overlaps).isFalse();
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private Session buildSession(Instant start, Instant end) {
        Teacher teacher = Teacher.builder()
                .id(1L).name("Alice").email("alice@example.com").timezone("UTC").build();
        Offering offering = Offering.builder()
                .id(1L).title("Saturday Batch").teacher(teacher).build();
        // Using a minimal offering without course to keep test simple
        return Session.builder()
                .id(1L)
                .offering(offering)
                .teacher(teacher)
                .startTime(start)
                .endTime(end)
                .build();
    }
}
