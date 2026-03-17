package org.example.cpro2221universityworkshopregistrationsystem.mapper;

import org.example.cpro2221universityworkshopregistrationsystem.dto.request.CreateWorkshopRequest;
import org.example.cpro2221universityworkshopregistrationsystem.dto.request.UpdateWorkshopRequest;
import org.example.cpro2221universityworkshopregistrationsystem.dto.response.WorkshopResponse;
import org.example.cpro2221universityworkshopregistrationsystem.model.Workshop;
import org.springframework.stereotype.Component;

@Component
public class WorkshopMapper {
    public Workshop createEntity(CreateWorkshopRequest request) {
        Workshop workshop = new Workshop();
        workshop.setTitle(request.getTitle());
        workshop.setDescription(request.getDescription());
        workshop.setLocation(request.getLocation());
        workshop.setStart_datetime(request.getStart_datetime());
        workshop.setTotal_seats(request.getTotal_seats());
        workshop.setSeats_remaining(request.getTotal_seats());
//        workshop.setStatus(request.getStatus());
        return workshop;
    }

    public Workshop updateEntity(Workshop workshop, UpdateWorkshopRequest request) {
        if (request.getTitle() != null) workshop.setTitle(request.getTitle());
        if (request.getDescription() != null) workshop.setDescription(request.getDescription());
        if (request.getLocation() != null) workshop.setLocation(request.getLocation());
        if (request.getStart_datetime() != null) workshop.setStart_datetime(request.getStart_datetime());
        if (request.getTotal_seats() != null) workshop.setTotal_seats(request.getTotal_seats());
        if (request.getStatus() != null) workshop.setStatus(request.getStatus());
        return workshop;
    }

    public WorkshopResponse toResponse(Workshop workshop) {
        return new WorkshopResponse(workshop.getId(), workshop.getTitle(), workshop.getDescription(), workshop.getLocation(), workshop.getStart_datetime(), workshop.getTotal_seats(), workshop.getSeats_remaining(), workshop.getStatus());
    }
}
