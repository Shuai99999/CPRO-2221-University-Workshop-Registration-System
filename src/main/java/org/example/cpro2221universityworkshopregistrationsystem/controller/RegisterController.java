package org.example.cpro2221universityworkshopregistrationsystem.controller;

import jakarta.validation.Valid;
import org.example.cpro2221universityworkshopregistrationsystem.dto.request.CreateUserRequest;
import org.example.cpro2221universityworkshopregistrationsystem.exception.ConflictException;
import org.example.cpro2221universityworkshopregistrationsystem.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RegisterController {

    private final UserService userService;

    public RegisterController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String showForm(Model model) {
        model.addAttribute("user", new CreateUserRequest());
        return "register";
    }

    @PostMapping("/register")
    public String submit(@Valid @ModelAttribute("user") CreateUserRequest user,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "register";
        }
        try {
            userService.createUser(user);
        } catch (ConflictException e) {
            model.addAttribute("registerError", e.getMessage());
            return "register";
        }
        redirectAttributes.addFlashAttribute("registerSuccess", true);
        return "redirect:/login";
    }
}