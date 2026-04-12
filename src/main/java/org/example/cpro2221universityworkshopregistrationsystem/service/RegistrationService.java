package org.example.cpro2221universityworkshopregistrationsystem.service;

import org.example.cpro2221universityworkshopregistrationsystem.dto.response.RegistrationResponse;

import java.util.List;
import java.util.Optional;

public interface RegistrationService {
    List<RegistrationResponse> getRegistrationsByWorkshop(Long workshopId);
    RegistrationResponse registerUserToWorkshop(Long workshopId, Long userId);
    List<RegistrationResponse> getMyRegistrations(Long userId);
    RegistrationResponse cancelRegistration(Long registrationId, Long currentUserId, boolean isAdmin);

    Optional<Long> findActiveRegistrationId(Long userId, Long workshopId);
}
