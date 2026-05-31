package com.booking.system.dto.response;

import com.booking.system.entity.Booking;
import com.booking.system.enums.BookingStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;

@Schema(description = "Booking confirmation details")
public record BookingResponse(

        @Schema(description = "Booking ID", example = "1")
        Long id,

        @Schema(description = "Offering that was booked")
        OfferingResponse offering,

        @Schema(description = "Booking status")
        BookingStatus status,

        @Schema(description = "When the booking was created")
        Instant bookedAt
) {
    public static BookingResponse of(Booking booking, String parentTimezone, long bookingCount) {
        return new BookingResponse(
                booking.getId(),
                OfferingResponse.of(booking.getOffering(), parentTimezone, bookingCount),
                booking.getStatus(),
                booking.getCreatedAt()
        );
    }
}
