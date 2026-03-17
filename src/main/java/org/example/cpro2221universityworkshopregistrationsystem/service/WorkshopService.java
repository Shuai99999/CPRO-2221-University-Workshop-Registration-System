package org.example.cpro2221universityworkshopregistrationsystem.service;

import org.example.cpro2221universityworkshopregistrationsystem.dto.request.CreateWorkshopRequest;
import org.example.cpro2221universityworkshopregistrationsystem.dto.request.UpdateWorkshopRequest;
import org.example.cpro2221universityworkshopregistrationsystem.dto.response.WorkshopResponse;

import java.util.List;

public interface WorkshopService {
    List<WorkshopResponse> getAllWorkshops();
    WorkshopResponse getWorkshopById(Long id);
    WorkshopResponse createWorkshop(CreateWorkshopRequest request);
    WorkshopResponse updateWorkshop(Long id, UpdateWorkshopRequest request);
    WorkshopResponse cancelWorkshop(Long id);
    void deleteWorkshop(Long id);
}
