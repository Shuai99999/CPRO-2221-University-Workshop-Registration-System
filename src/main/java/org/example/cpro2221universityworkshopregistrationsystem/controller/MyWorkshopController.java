package org.example.cpro2221universityworkshopregistrationsystem.controller;

import org.example.cpro2221universityworkshopregistrationsystem.exception.ConflictException;
import org.example.cpro2221universityworkshopregistrationsystem.service.RegistrationService;
import org.example.cpro2221universityworkshopregistrationsystem.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/my")
public class MyWorkshopController {

    private final RegistrationService registrationService;
    private final UserService userService;

    public MyWorkshopController(RegistrationService registrationService, UserService userService) {
        this.registrationService = registrationService;
        this.userService = userService;
    }

    @PostMapping("/workshops/{workshopId}/register")
    public String register(@PathVariable Long workshopId,
                           Authentication authentication,
                           RedirectAttributes redirectAttributes) {
        Long userId = userService.getUserIdByEmail(authentication.getName());
        try {
            registrationService.registerUserToWorkshop(workshopId, userId);
            redirectAttributes.addFlashAttribute("message", "You are registered.");
        } catch (ConflictException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/workshops/" + workshopId;
    }
}
