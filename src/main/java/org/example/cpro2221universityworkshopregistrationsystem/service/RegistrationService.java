package org.example.cpro2221universityworkshopregistrationsystem.service;

import org.example.cpro2221universityworkshopregistrationsystem.dto.request.CreateRegistrationRequest;
import org.example.cpro2221universityworkshopregistrationsystem.dto.response.RegistrationResponse;

import java.util.List;
import java.util.Optional;

public interface RegistrationService {
//    List<RegistrationResponse> getAllRegistrations();
    List<RegistrationResponse> getRegistrationsByWorkshop(Long workshopId);
//    RegistrationResponse getRegistrationById(Long id);
//    RegistrationResponse registerUserToWorkshop(CreateRegistrationRequest request);
    RegistrationResponse registerUserToWorkshop(Long workshopId, Long userId);
    List<RegistrationResponse> getMyRegistrations(Long userId);
    RegistrationResponse cancelRegistration(Long registrationId, Long currentUserId, boolean isAdmin);

    Optional<Long> findActiveRegistrationId(Long userId, Long workshopId);
//    List<RegistrationResponse> getMyRegistrations();
//    void deleteRegistration(Long id);
}
