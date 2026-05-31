package com.booking.system.repository;

import com.booking.system.entity.Offering;
import com.booking.system.enums.OfferingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OfferingRepository extends JpaRepository<Offering, Long> {

    /**
     * Find all offerings by a specific teacher, eagerly loading sessions.
     */
    @Query("SELECT DISTINCT o FROM Offering o " +
           "LEFT JOIN FETCH o.sessions s " +
           "LEFT JOIN FETCH o.course " +
           "WHERE o.teacher.id = :teacherId " +
           "ORDER BY o.createdAt DESC")
    List<Offering> findByTeacherIdWithSessions(@Param("teacherId") Long teacherId);

    /**
     * Find all active offerings with their sessions for browsing by parents.
     */
    @Query("SELECT DISTINCT o FROM Offering o " +
           "LEFT JOIN FETCH o.sessions " +
           "LEFT JOIN FETCH o.course " +
           "LEFT JOIN FETCH o.teacher " +
           "WHERE o.status = :status " +
           "ORDER BY o.createdAt DESC")
    List<Offering> findByStatusWithDetails(@Param("status") OfferingStatus status);

    /**
     * Find offering with all sessions loaded for booking validation.
     */
    @Query("SELECT o FROM Offering o " +
           "LEFT JOIN FETCH o.sessions " +
           "WHERE o.id = :offeringId")
    java.util.Optional<Offering> findByIdWithSessions(@Param("offeringId") Long offeringId);
}
