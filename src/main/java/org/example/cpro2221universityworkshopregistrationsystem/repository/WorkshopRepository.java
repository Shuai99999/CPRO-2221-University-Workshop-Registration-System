package org.example.cpro2221universityworkshopregistrationsystem.repository;

import org.example.cpro2221universityworkshopregistrationsystem.model.Workshop;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface WorkshopRepository extends JpaRepository<Workshop, Long> {
    //    List<Workshop> findByStatusAndStartDatetimeAfter(Workshop.WorkshopStatus status, LocalDateTime now, Sort sort);
    // JPA does not work well with LocalDateTime, so we create a custom query
    @Query("SELECT w FROM Workshop w WHERE w.status = :status AND w.start_datetime > :now")
    List<Workshop> findActiveUpcoming(
            @Param("status") Workshop.WorkshopStatus status,
            @Param("now") LocalDateTime now,
            Sort sort);

    @Query("SELECT w FROM Workshop w WHERE w.status = :status AND w.start_datetime > :now")
    Page<Workshop> findActiveUpcomingPage(
            @Param("status") Workshop.WorkshopStatus status,
            @Param("now") LocalDateTime now,
            Pageable pageable);
}
