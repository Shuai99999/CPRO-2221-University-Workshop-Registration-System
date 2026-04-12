package org.example.cpro2221universityworkshopregistrationsystem.controller;

import org.example.cpro2221universityworkshopregistrationsystem.api.ApiResponse;
import org.example.cpro2221universityworkshopregistrationsystem.dto.request.CreateRegistrationRequest;
import org.example.cpro2221universityworkshopregistrationsystem.dto.response.RegistrationResponse;
import org.example.cpro2221universityworkshopregistrationsystem.service.RegistrationService;
import org.example.cpro2221universityworkshopregistrationsystem.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class RegistrationController {
    private final RegistrationService registrationService;
    private final UserService userService;

    public RegistrationController(RegistrationService registrationService, UserService userService) {
        this.registrationService = registrationService;
        this.userService = userService;
    }

    @GetMapping("/me/registrations")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<List<RegistrationResponse>> getMyRegistrations(Authentication authentication) {
        Long userId = userService.getUserIdByEmail(authentication.getName());
        return new ApiResponse<>(true, "Success", registrationService.getMyRegistrations(userId));
    }

//    @GetMapping("/registrations")
//    @ResponseStatus(HttpStatus.OK)
//    public ApiResponse<List<RegistrationResponse>> getAllRegistrations() {
//        return new ApiResponse<>(true, "Success", registrationService.getAllRegistrations());
//    }

//    @GetMapping("/registration/me/registrations")
//    public ApiResponse<List<RegistrationResponse>> getMyRegistrations() {
//        return new ApiResponse<>(true, "Success", registrationService.getMyRegistrations());
//    }

    @PostMapping("/workshops/{workshop_id}/registrations")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<RegistrationResponse> registerUserToWorkshop(@PathVariable Long workshop_id, Authentication authentication) {
        Long userId = userService.getUserIdByEmail(authentication.getName());
        return new ApiResponse<>(true, "Success", registrationService.registerUserToWorkshop(workshop_id, userId));
    }

    @PatchMapping("/workshops/{workshop_id}/registrations/{registration_id}")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<RegistrationResponse> cancelRegistration(@PathVariable Long workshop_id, @PathVariable Long registration_id, Authentication authentication) {
        Long userId = userService.getUserIdByEmail(authentication.getName());
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        return new ApiResponse<>(true, "Success", registrationService.cancelRegistration(registration_id, userId, isAdmin));
    }

    @DeleteMapping("/registrations/{registration_id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelRegistration(@PathVariable Long registration_id, Authentication authentication) {
        Long userId = userService.getUserIdByEmail(authentication.getName());
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        registrationService.cancelRegistration(registration_id, userId, isAdmin);
    }
}
