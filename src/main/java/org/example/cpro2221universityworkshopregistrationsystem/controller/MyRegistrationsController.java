package org.example.cpro2221universityworkshopregistrationsystem.controller;

import org.example.cpro2221universityworkshopregistrationsystem.exception.ConflictException;
import org.example.cpro2221universityworkshopregistrationsystem.service.RegistrationService;
import org.example.cpro2221universityworkshopregistrationsystem.service.UserService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class MyRegistrationsController {

    private final RegistrationService registrationService;
    private final UserService userService;

    public MyRegistrationsController(RegistrationService registrationService, UserService userService) {
        this.registrationService = registrationService;
        this.userService = userService;
    }

    @GetMapping("/my/registrations")
    public String list(Authentication authentication, Model model) {
        Long userId = userService.getUserIdByEmail(authentication.getName());
        model.addAttribute("registrations", registrationService.getMyRegistrations(userId));
        return "my-registrations";
    }

    @PostMapping("/my/registrations/{registrationId}/cancel")
    public String cancel(@PathVariable Long registrationId,
                         Authentication authentication,
                         RedirectAttributes redirectAttributes) {
        Long userId = userService.getUserIdByEmail(authentication.getName());
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        try {
            registrationService.cancelRegistration(registrationId, userId, isAdmin);
            redirectAttributes.addFlashAttribute("message", "Registration cancelled.");
        } catch (ConflictException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (AccessDeniedException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/my/registrations";
    }
}
