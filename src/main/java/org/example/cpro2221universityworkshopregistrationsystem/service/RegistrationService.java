package org.example.cpro2221universityworkshopregistrationsystem.service;

import org.example.cpro2221universityworkshopregistrationsystem.dto.request.CreateRegistrationRequest;
import org.example.cpro2221universityworkshopregistrationsystem.dto.response.RegistrationResponse;

import java.util.List;

public interface RegistrationService {
    List<RegistrationResponse> getAllRegistrations();
    List<RegistrationResponse> getRegistrationsByWorkshop(Long workshopId);
    RegistrationResponse getRegistrationById(Long id);
    RegistrationResponse registerUserToWorkshop(CreateRegistrationRequest request);
    RegistrationResponse cancelRegistration(Long id);
//    List<RegistrationResponse> getMyRegistrations();
//    void deleteRegistration(Long id);
}
