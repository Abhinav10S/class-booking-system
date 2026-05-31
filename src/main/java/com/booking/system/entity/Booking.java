package com.booking.system.entity;

import com.booking.system.enums.BookingStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

/**
 * Represents a booking of an offering by a parent.
 *
 * Key design decisions:
 * - Bookings are at the OFFERING level (not per-session).
 * - Uses @Version for optimistic locking to handle concurrent booking attempts.
 * - The UNIQUE constraint on (parent_id, offering_id) prevents duplicate bookings.
 */
@Entity
@Table(name = "bookings",
    uniqueConstraints = {@UniqueConstraint(name = "uq_parent_offering", columnNames = {"parent_id", "offering_id"})
    },
    indexes = {
        @Index(name = "idx_booking_parent", columnList = "parent_id"),
        @Index(name = "idx_booking_offering", columnList = "offering_id"),
        @Index(name = "idx_booking_status", columnList = "status")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Booking extends BaseObject{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id", nullable = false)
    private Parent parent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "offering_id", nullable = false)
    private Offering offering;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private BookingStatus status = BookingStatus.CONFIRMED;

    /**
     * Optimistic lock version field for handling concurrent booking attempts.
     * If two transactions try to update the same row simultaneously,
     * one will receive an OptimisticLockException.
     */
    @Version
    private Long version;


}
