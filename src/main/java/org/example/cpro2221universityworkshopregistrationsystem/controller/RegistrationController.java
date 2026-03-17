package org.example.cpro2221universityworkshopregistrationsystem.controller;

import org.example.cpro2221universityworkshopregistrationsystem.api.ApiResponse;
import org.example.cpro2221universityworkshopregistrationsystem.dto.request.CreateRegistrationRequest;
import org.example.cpro2221universityworkshopregistrationsystem.dto.response.RegistrationResponse;
import org.example.cpro2221universityworkshopregistrationsystem.service.RegistrationService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class RegistrationController {
    private final RegistrationService registrationService;
    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @GetMapping("/registrations")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<List<RegistrationResponse>> getAllRegistrations() {
        return new ApiResponse<>(true, "Success", registrationService.getAllRegistrations());
    }

//    @GetMapping("/registration/me/registrations")
//    public ApiResponse<List<RegistrationResponse>> getMyRegistrations() {
//        return new ApiResponse<>(true, "Success", registrationService.getMyRegistrations());
//    }

    @PostMapping("/workshops/{workshop_id}/registrations")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<RegistrationResponse> registerUserToWorkshop(@PathVariable Long workshop_id, @RequestBody CreateRegistrationRequest request) {
        request.setWorkshop_id(workshop_id);
        return new ApiResponse<>(true, "Success", registrationService.registerUserToWorkshop(request));
    }

    @PatchMapping("/workshops/{workshop_id}/registrations/{registration_id}")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<RegistrationResponse> cancelRegistration(@PathVariable Long workshop_id, @PathVariable Long registration_id) {
        return new ApiResponse<>(true, "Success", registrationService.cancelRegistration(registration_id));
    }

//    @DeleteMapping("/registrations/{registration_id}")
//    @ResponseStatus(HttpStatus.NO_CONTENT)
//    public ApiResponse<Void> deleteRegistration(@PathVariable Long registration_id) {
//        registrationService.deleteRegistration(registration_id);
//        return new ApiResponse<>(true, "Success", null);
//    }
}
