package org.example.cpro2221universityworkshopregistrationsystem.repository;

import org.example.cpro2221universityworkshopregistrationsystem.model.Registration;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RegistrationRepository extends JpaRepository<Registration, Long> {
    boolean existsByUser_IdAndWorkshop_Id(Long userId, Long workshopId);

    Optional<Registration> findByUser_IdAndWorkshop_Id(Long userId, Long workshopId);

    List<Registration> findByUser_Id(Long userId);
    List<Registration> findByWorkshop_Id(Long workshopId);
    Optional<Registration> findByIdAndUser_Id(Long registrationId, Long userId);
    boolean existsByUser_IdAndWorkshop_IdAndStatus(Long userId, Long workshopId, Registration.RegistrationStatus status);
}
