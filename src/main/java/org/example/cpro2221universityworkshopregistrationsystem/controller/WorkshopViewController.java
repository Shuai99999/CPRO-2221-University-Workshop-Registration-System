package org.example.cpro2221universityworkshopregistrationsystem.controller;

import org.example.cpro2221universityworkshopregistrationsystem.dto.response.WorkshopResponse;
import org.example.cpro2221universityworkshopregistrationsystem.model.Workshop;
import org.example.cpro2221universityworkshopregistrationsystem.service.RegistrationService;
import org.example.cpro2221universityworkshopregistrationsystem.service.UserService;
import org.example.cpro2221universityworkshopregistrationsystem.service.WorkshopService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.time.LocalDateTime;

@Controller
public class WorkshopViewController {

    private final WorkshopService workshopService;
    private final UserService userService;
    private final RegistrationService registrationService;

    public WorkshopViewController(WorkshopService workshopService,
                                  UserService userService,
                                  RegistrationService registrationService) {
        this.workshopService = workshopService;
        this.userService = userService;
        this.registrationService = registrationService;
    }

    @GetMapping("/workshops/{id}")
    public String detail(@PathVariable Long id, Model model, Authentication authentication) {
        WorkshopResponse workshop = workshopService.getWorkshopById(id);
        model.addAttribute("workshop", workshop);

        LocalDateTime now = LocalDateTime.now();
        boolean workshopBookable = workshop.getStatus() == Workshop.WorkshopStatus.ACTIVE
                && workshop.getSeats_remaining() != null
                && workshop.getSeats_remaining() > 0
                && workshop.getStart_datetime() != null
                && workshop.getStart_datetime().isAfter(now);

        boolean showRegisterButton = false;
        boolean showCancelButton = false;
        Long activeRegistrationId = null;

        if (authentication != null && authentication.isAuthenticated()) {
            Long userId = userService.getUserIdByEmail(authentication.getName());
            activeRegistrationId = registrationService.findActiveRegistrationId(userId, id).orElse(null);
            showRegisterButton = workshopBookable && activeRegistrationId == null;
            showCancelButton = activeRegistrationId != null
                    && workshop.getStart_datetime() != null
                    && workshop.getStart_datetime().isAfter(now);
        }

        model.addAttribute("workshopBookable", workshopBookable);
        model.addAttribute("showRegisterButton", showRegisterButton);
        model.addAttribute("showCancelButton", showCancelButton);
        model.addAttribute("activeRegistrationId", activeRegistrationId);
        return "workshop-detail";
    }
}