package org.example.cpro2221universityworkshopregistrationsystem.mapper;

import org.example.cpro2221universityworkshopregistrationsystem.dto.request.CreateRegistrationRequest;
import org.example.cpro2221universityworkshopregistrationsystem.dto.request.UpdateRegistrationRequest;
import org.example.cpro2221universityworkshopregistrationsystem.dto.response.RegistrationResponse;
import org.example.cpro2221universityworkshopregistrationsystem.model.Registration;
import org.example.cpro2221universityworkshopregistrationsystem.model.Workshop;
import org.springframework.stereotype.Component;

@Component
public class RegistrationMapper {
    public Registration createEntity(CreateRegistrationRequest request) {
        Registration registration = new Registration();
        registration.setCreated_at(request.getCreated_at());
        registration.setCancelled_at(request.getCancelled_at());
        return registration;
    }

    public Registration updateEntity(Registration registration, UpdateRegistrationRequest request) {
        registration.setStatus(request.getStatus());
        registration.setCancelled_at(request.getCancelled_at());
        return registration;
    }

    public RegistrationResponse toResponse(Registration registration) {
        RegistrationResponse r = new RegistrationResponse(
                registration.getId(),
                registration.getUser().getId(),
                registration.getWorkshop().getId(),
                registration.getUser().getEmail(),
                registration.getStatus(),
                registration.getCreated_at(),
                registration.getCancelled_at());
        Workshop w = registration.getWorkshop();
        if (w != null) {
            r.setWorkshop_title(w.getTitle());
            r.setWorkshop_start_datetime(w.getStart_datetime());
        }
        return r;
    }
}
