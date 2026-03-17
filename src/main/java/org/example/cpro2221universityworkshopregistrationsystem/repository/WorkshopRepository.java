package org.example.cpro2221universityworkshopregistrationsystem.repository;

import org.example.cpro2221universityworkshopregistrationsystem.model.Workshop;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkshopRepository extends JpaRepository<Workshop, Long> {
}
