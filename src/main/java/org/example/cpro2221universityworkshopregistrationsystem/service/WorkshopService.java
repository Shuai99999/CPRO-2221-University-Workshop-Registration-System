package org.example.cpro2221universityworkshopregistrationsystem.service;

import org.example.cpro2221universityworkshopregistrationsystem.dto.request.CreateWorkshopRequest;
import org.example.cpro2221universityworkshopregistrationsystem.dto.request.UpdateWorkshopRequest;
import org.example.cpro2221universityworkshopregistrationsystem.dto.response.WorkshopResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface WorkshopService {
    List<WorkshopResponse> getAllWorkshops();
    List<WorkshopResponse> getUpcomingWorkshops();

    Page<WorkshopResponse> getUpcomingWorkshops(Pageable pageable);
    WorkshopResponse getWorkshopById(Long id);
    WorkshopResponse createWorkshop(CreateWorkshopRequest request);
    WorkshopResponse updateWorkshop(Long id, UpdateWorkshopRequest request);
    WorkshopResponse cancelWorkshop(Long id);
    void deleteWorkshop(Long id);
}
