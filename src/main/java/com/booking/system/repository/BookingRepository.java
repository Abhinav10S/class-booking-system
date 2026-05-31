package com.booking.system.repository;

import com.booking.system.entity.Booking;
import com.booking.system.enums.BookingStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    /**
     * Find all confirmed bookings for a parent with offering and session details.
     */
    @Query("""
        SELECT DISTINCT b FROM Booking b
        LEFT JOIN FETCH b.offering o
        LEFT JOIN FETCH o.sessions
        LEFT JOIN FETCH o.course
        LEFT JOIN FETCH o.teacher
        WHERE b.parent.id = :parentId
        AND b.status = :status
        ORDER BY b.createdAt DESC
    """)
    List<Booking> findByParentIdAndStatusWithDetails(
            @Param("parentId") Long parentId,
            @Param("status") BookingStatus status
    );

    /**
     * Check if a parent already has a confirmed booking for this offering.
     */
    boolean existsByParentIdAndOfferingIdAndStatus(
            Long parentId, Long offeringId, BookingStatus status
    );

    /**
     * Pessimistic write lock on the parent row — used during the booking transaction
     * to serialize concurrent booking attempts by the SAME parent.
     * This prevents race conditions where two parallel requests from the same parent
     * could both pass conflict-detection before either is committed.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Booking b WHERE b.parent.id = :parentId AND b.status = 'CONFIRMED'")
    List<Booking> findConfirmedBookingsForParentWithLock(@Param("parentId") Long parentId);

    /**
     * Count confirmed bookings for an offering (to check capacity).
     */
    long countByOfferingIdAndStatus(Long offeringId, BookingStatus status);
}
