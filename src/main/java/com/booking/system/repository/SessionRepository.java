package com.booking.system.repository;

import com.booking.system.entity.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface SessionRepository extends JpaRepository<Session, Long> {

    List<Session> findByOfferingId(Long offeringId);

    /**
     * Find all sessions belonging to confirmed bookings of a given parent.
     * Used for conflict detection: checks if the parent already has sessions
     * in any confirmed booking that overlap with a new offering's session times.
     */
    @Query("""
        SELECT s FROM Session s
        WHERE s.offering.id IN (
            SELECT b.offering.id FROM Booking b
            WHERE b.parent.id = :parentId
            AND b.status = 'CONFIRMED'
        )
    """)
    List<Session> findSessionsByParentBookings(@Param("parentId") Long parentId);

    /**
     * Check whether any session in a given offering overlaps with any
     * of the time slots already locked by the parent's confirmed bookings.
     *
     * Two intervals [A_start, A_end) and [B_start, B_end) overlap when:
     *   A_start < B_end AND A_end > B_start
     */
    @Query("""
        SELECT COUNT(s) > 0 FROM Session s
        WHERE s.offering.id = :newOfferingId
        AND EXISTS (
            SELECT s2 FROM Session s2
            WHERE s2.offering.id IN (
                SELECT b.offering.id FROM Booking b
                WHERE b.parent.id = :parentId
                AND b.status = 'CONFIRMED'
            )
            AND s.startTime < s2.endTime
            AND s.endTime > s2.startTime
        )
    """)
    boolean existsConflictForParent(
            @Param("parentId") Long parentId,
            @Param("newOfferingId") Long newOfferingId
    );

    /**
     * Find the overlapping sessions for detailed error reporting.
     */
    @Query("""
        SELECT s FROM Session s
        WHERE s.offering.id = :newOfferingId
        AND EXISTS (
            SELECT s2 FROM Session s2
            WHERE s2.offering.id IN (
                SELECT b.offering.id FROM Booking b
                WHERE b.parent.id = :parentId
                AND b.status = 'CONFIRMED'
            )
            AND s.startTime < s2.endTime
            AND s.endTime > s2.startTime
        )
    """)
    List<Session> findConflictingSessions(
            @Param("parentId") Long parentId,
            @Param("newOfferingId") Long newOfferingId
    );
}
