package com.booking.system.util;

import java.time.ZoneId;
import java.util.Set;

/**
 * Utility class for timezone validation and conversion.
 */
public final class TimezoneUtil {

    private static final Set<String> VALID_TIMEZONES = ZoneId.getAvailableZoneIds();

    private TimezoneUtil() {}

    /**
     * Validates that the given string is a valid IANA timezone identifier.
     * Examples of valid IDs: "America/New_York", "Asia/Kolkata", "Europe/London", "UTC"
     */
    public static boolean isValid(String timezone) {
        if (timezone == null || timezone.isBlank()) return false;
        return VALID_TIMEZONES.contains(timezone);
    }

    /**
     * Validates and throws if the timezone is invalid.
     */
    public static void validate(String timezone) {
        if (!isValid(timezone)) {
            throw new com.booking.system.exception.InvalidRequestException(
                    "Invalid timezone: '" + timezone + "'. " +
                    "Use an IANA timezone identifier (e.g., 'America/New_York', 'Asia/Kolkata', 'UTC')."
            );
        }
    }
}
