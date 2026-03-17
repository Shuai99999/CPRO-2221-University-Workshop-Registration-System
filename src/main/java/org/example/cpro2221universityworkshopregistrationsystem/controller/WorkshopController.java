package org.example.cpro2221universityworkshopregistrationsystem.controller;

import org.example.cpro2221universityworkshopregistrationsystem.api.ApiResponse;
import org.example.cpro2221universityworkshopregistrationsystem.dto.request.CreateWorkshopRequest;
import org.example.cpro2221universityworkshopregistrationsystem.dto.request.UpdateWorkshopRequest;
import org.example.cpro2221universityworkshopregistrationsystem.dto.response.RegistrationResponse;
import org.example.cpro2221universityworkshopregistrationsystem.dto.response.WorkshopResponse;
import org.example.cpro2221universityworkshopregistrationsystem.service.RegistrationService;
import org.example.cpro2221universityworkshopregistrationsystem.service.WorkshopService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/workshops")
public class WorkshopController {
    private final WorkshopService workshopService;
    private final RegistrationService registrationService;
    public WorkshopController(WorkshopService workshopService, RegistrationService registrationService) {
        this.workshopService = workshopService;
        this.registrationService = registrationService;
    }

    @GetMapping("/{id}/registrations")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<List<RegistrationResponse>> getRegistrationsForWorkshop(@PathVariable Long id) {
        return new ApiResponse<>(true, "Success", registrationService.getRegistrationsByWorkshop(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<WorkshopResponse> createWorkshop(@RequestBody CreateWorkshopRequest request) {
        return new ApiResponse<>(true, "Success", workshopService.createWorkshop(request));
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<WorkshopResponse> updateWorkshop(@PathVariable Long id, @RequestBody UpdateWorkshopRequest request) {
        return new ApiResponse<>(true, "Success", workshopService.updateWorkshop(id, request));
    }

    @PatchMapping("/{id}/cancel")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<WorkshopResponse> cancelWorkshop(@PathVariable Long id) {
        return new ApiResponse<>(true, "Success", workshopService.cancelWorkshop(id));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ApiResponse<Void> deleteWorkshop(@PathVariable Long id) {
        workshopService.deleteWorkshop(id);
        return new ApiResponse<>(true, "Success", null);
    }
}



