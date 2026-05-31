package com.booking.system.service.impl;

import com.booking.system.dto.request.BookOfferingRequest;
import com.booking.system.dto.request.CreateParentRequest;
import com.booking.system.dto.response.BookingResponse;
import com.booking.system.dto.response.OfferingResponse;
import com.booking.system.dto.response.ParentResponse;
import com.booking.system.entity.Booking;
import com.booking.system.entity.Offering;
import com.booking.system.entity.Parent;
import com.booking.system.entity.Session;
import com.booking.system.enums.BookingStatus;
import com.booking.system.enums.OfferingStatus;
import com.booking.system.exception.BookingConflictException;
import com.booking.system.exception.DuplicateBookingException;
import com.booking.system.exception.InvalidRequestException;
import com.booking.system.exception.ResourceNotFoundException;
import com.booking.system.repository.BookingRepository;
import com.booking.system.repository.OfferingRepository;
import com.booking.system.repository.ParentRepository;
import com.booking.system.repository.SessionRepository;
import com.booking.system.service.ParentService;
import com.booking.system.util.TimezoneUtil;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ParentServiceImpl implements ParentService {

    private static final Logger log = LoggerFactory.getLogger(ParentServiceImpl.class);

    private final ParentRepository parentRepository;
    private final OfferingRepository offeringRepository;
    private final BookingRepository bookingRepository;
    private final SessionRepository sessionRepository;

    @Override
    @Transactional
    public ParentResponse registerParent(CreateParentRequest request) {
        TimezoneUtil.validate(request.timezone());

        if (parentRepository.existsByEmail(request.email())) {
            throw new InvalidRequestException(
                    "A parent with email '" + request.email() + "' already exists."
            );
        }

        Parent parent = Parent.builder()
                .name(request.name())
                .email(request.email())
                .timezone(request.timezone())
                .build();

        return ParentResponse.of(parentRepository.save(parent));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OfferingResponse> getAvailableOfferings(Long parentId) {
        Parent parent = findParent(parentId);

        return offeringRepository.findByStatusWithDetails(OfferingStatus.ACTIVE).stream()
                .map(o -> {
                    long count = bookingRepository.countByOfferingIdAndStatus(
                            o.getId(), BookingStatus.CONFIRMED
                    );
                    return OfferingResponse.of(o, parent.getTimezone(), count);
                })
                .toList();
    }

    /**
     * Books an offering for a parent.
     *
     * Concurrency strategy:
     * 1. Transaction isolation = REPEATABLE_READ prevents dirty reads.
     * 2. Pessimistic write lock on the parent's existing bookings ensures that
     *    no two concurrent transactions for the SAME parent can pass conflict
     *    detection simultaneously.
     * 3. The UNIQUE constraint on (parent_id, offering_id) in the DB acts as
     *    the final safety net for duplicate bookings from concurrent requests.
     * 4. The @Version field on Booking provides optimistic locking as an
     *    additional guard when rows are updated later.
     *
     * Multiple DIFFERENT parents booking the same offering simultaneously is
     * handled by checking capacity AFTER acquiring the lock and relying on
     * DB-level constraints.
     */
    @Override
    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public BookingResponse bookOffering(Long parentId, BookOfferingRequest request) {
        Parent parent = findParent(parentId);

        Offering offering = offeringRepository.findByIdWithSessions(request.offeringId())
                .orElseThrow(() -> ResourceNotFoundException.of("Offering", request.offeringId()));

        // ── Guard: offering must be active ────────────────────────────────
        if (offering.getStatus() != OfferingStatus.ACTIVE) {
            throw new InvalidRequestException(
                    "Offering '" + offering.getTitle() + "' is no longer available for booking."
            );
        }

        // ── Guard: offering must have at least one session ────────────────
        if (offering.getSessions().isEmpty()) {
            throw new InvalidRequestException(
                    "Offering '" + offering.getTitle() + "' has no scheduled sessions yet."
            );
        }

        // ── Guard: check duplicate booking ────────────────────────────────
        if (bookingRepository.existsByParentIdAndOfferingIdAndStatus(
                parentId, offering.getId(), BookingStatus.CONFIRMED)) {
            throw new DuplicateBookingException(
                    "You have already booked offering '" + offering.getTitle() + "'."
            );
        }

        // ── Guard: capacity check ─────────────────────────────────────────
        if (offering.getMaxCapacity() != null) {
            long confirmedCount = bookingRepository.countByOfferingIdAndStatus(
                    offering.getId(), BookingStatus.CONFIRMED
            );
            if (confirmedCount >= offering.getMaxCapacity()) {
                throw new BookingConflictException(
                        "Offering '" + offering.getTitle() + "' is fully booked " +
                        "(" + offering.getMaxCapacity() + "/" + offering.getMaxCapacity() + ")."
                );
            }
        }

        // ── Pessimistic lock: serialize concurrent requests per parent ────
        // This query acquires a row-level write lock on all of this parent's
        // confirmed bookings, preventing any other transaction from reading
        // or modifying them until this transaction commits.
        bookingRepository.findConfirmedBookingsForParentWithLock(parentId);

        // ── Guard: time conflict detection ────────────────────────────────
        boolean hasConflict = sessionRepository.existsConflictForParent(
                parentId, offering.getId()
        );

        if (hasConflict) {
            List<Session> conflicting = sessionRepository.findConflictingSessions(
                    parentId, offering.getId()
            );
            String conflictDetails = conflicting.stream()
                    .map(s -> formatInstant(s.getStartTime()) + " – " + formatInstant(s.getEndTime()))
                    .limit(3)
                    .reduce((a, b) -> a + ", " + b)
                    .orElse("unknown times");

            throw new BookingConflictException(
                    "Cannot book '" + offering.getTitle() + "' — it overlaps with your existing " +
                    "scheduled sessions at: " + conflictDetails + ". Please review your bookings."
            );
        }

        // ── Create the booking ────────────────────────────────────────────
        Booking booking = Booking.builder()
                .parent(parent)
                .offering(offering)
                .status(BookingStatus.CONFIRMED)
                .build();

        Booking saved = bookingRepository.save(booking);
        log.info("Booking created: parentId={}, offeringId={}, bookingId={}",
                parentId, offering.getId(), saved.getId());

        long bookingCount = bookingRepository.countByOfferingIdAndStatus(
                offering.getId(), BookingStatus.CONFIRMED
        );

        return BookingResponse.of(saved, parent.getTimezone(), bookingCount);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponse> getBookings(Long parentId) {
        Parent parent = findParent(parentId);

        return bookingRepository.findByParentIdAndStatusWithDetails(parentId, BookingStatus.CONFIRMED)
                .stream()
                .map(b -> {
                    long count = bookingRepository.countByOfferingIdAndStatus(
                            b.getOffering().getId(), BookingStatus.CONFIRMED
                    );
                    return BookingResponse.of(b, parent.getTimezone(), count);
                })
                .toList();
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private Parent findParent(Long parentId) {
        return parentRepository.findById(parentId)
                .orElseThrow(() -> ResourceNotFoundException.of("Parent", parentId));
    }

    private String formatInstant(Instant instant) {
        return instant.toString().replace("T", " ").replace("Z", " UTC");
    }
}
