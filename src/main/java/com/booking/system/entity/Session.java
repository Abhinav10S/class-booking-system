package com.booking.system.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

/**
 * Represents an individual meeting session within an offering.
 * All times are stored in UTC in the database.
 *
 * Example: Offering "Minecraft Coding – Saturday Batch"
 *   Session 1: June 6, 18:00–19:00 UTC
 *   Session 2: June 13, 18:00–19:00 UTC
 */
@Entity
@Table(name = "sessions", indexes = {
        @Index(name = "idx_session_offering", columnList = "offering_id"),
        @Index(name = "idx_session_teacher", columnList = "teacher_id"),
        @Index(name = "idx_session_times", columnList = "start_time, end_time")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Session extends BaseObject{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "offering_id", nullable = false)
    private Offering offering;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "teacher_id", nullable = false)
    private Teacher teacher;

    /**
     * Session start time stored in UTC.
     */
    @Column(name = "start_time", nullable = false)
    private Instant startTime;

    /**
     * Session end time stored in UTC.
     */
    @Column(name = "end_time", nullable = false)
    private Instant endTime;

}
