package org.example.cpro2221universityworkshopregistrationsystem.controller;

import org.example.cpro2221universityworkshopregistrationsystem.api.ApiResponse;
import org.example.cpro2221universityworkshopregistrationsystem.dto.response.WorkshopResponse;
import org.example.cpro2221universityworkshopregistrationsystem.service.WorkshopService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class PublicWorkshopController {
    private final WorkshopService workshopService;
    public PublicWorkshopController(WorkshopService workshopService) {
        this.workshopService = workshopService;
    }

    @GetMapping("/workshops")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<List<WorkshopResponse>> getAllWorkshops() {
//        return new ApiResponse<>(true, "Success", workshopService.getAllWorkshops());
        return new ApiResponse<>(true, "Success", workshopService.getUpcomingWorkshops());
    }

    @GetMapping("/workshops/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<WorkshopResponse> getWorkshop(@PathVariable Long id) {
        return new ApiResponse<>(true, "Success", workshopService.getWorkshopById(id));
    }

}



