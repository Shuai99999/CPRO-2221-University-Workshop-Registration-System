package org.example.cpro2221universityworkshopregistrationsystem.controller;

import jakarta.validation.Valid;
import org.example.cpro2221universityworkshopregistrationsystem.dto.request.CreateWorkshopRequest;
import org.example.cpro2221universityworkshopregistrationsystem.dto.request.UpdateWorkshopRequest;
import org.example.cpro2221universityworkshopregistrationsystem.dto.response.WorkshopResponse;
import org.example.cpro2221universityworkshopregistrationsystem.exception.ConflictException;
import org.example.cpro2221universityworkshopregistrationsystem.model.Workshop;
import org.example.cpro2221universityworkshopregistrationsystem.service.RegistrationService;
import org.example.cpro2221universityworkshopregistrationsystem.service.WorkshopService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/workshops")
public class AdminWorkshopWebController {

    private final WorkshopService workshopService;
    private final RegistrationService registrationService;

    public AdminWorkshopWebController(WorkshopService workshopService, RegistrationService registrationService) {
        this.workshopService = workshopService;
        this.registrationService = registrationService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("workshops", workshopService.getAllWorkshops());
        return "admin/workshops";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("workshop", new CreateWorkshopRequest());
        return "admin/workshop-form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("workshop") CreateWorkshopRequest request,
                         BindingResult bindingResult,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "admin/workshop-form";
        }
        workshopService.createWorkshop(request);
        redirectAttributes.addFlashAttribute("message", "Workshop created.");
        return "redirect:/admin/workshops";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        WorkshopResponse w = workshopService.getWorkshopById(id);
        UpdateWorkshopRequest form = new UpdateWorkshopRequest();
        form.setTitle(w.getTitle());
        form.setDescription(w.getDescription());
        form.setLocation(w.getLocation());
        form.setStart_datetime(w.getStart_datetime());
        form.setTotal_seats(w.getTotal_seats());
        form.setSeats_remaining(w.getSeats_remaining());
        form.setStatus(w.getStatus());
        model.addAttribute("workshop", form);
        model.addAttribute("workshopId", id);
        model.addAttribute("workshopStatuses", Workshop.WorkshopStatus.values());
        return "admin/workshop-edit";
    }

    @PostMapping("/{id}/update")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("workshop") UpdateWorkshopRequest request,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("workshopId", id);
            model.addAttribute("workshopStatuses", Workshop.WorkshopStatus.values());
            return "admin/workshop-edit";
        }
        workshopService.updateWorkshop(id, request);
        redirectAttributes.addFlashAttribute("message", "Workshop updated.");
        return "redirect:/admin/workshops";
    }

    @GetMapping("/{id}/registrations")
    public String registrations(@PathVariable Long id, Model model) {
        model.addAttribute("workshop", workshopService.getWorkshopById(id));
        model.addAttribute("registrations", registrationService.getRegistrationsByWorkshop(id));
        return "admin/workshop-registrations";
    }

    @PostMapping("/{id}/cancel")
    public String cancelWorkshop(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            workshopService.cancelWorkshop(id);
            redirectAttributes.addFlashAttribute("message", "Workshop cancelled.");
        } catch (ConflictException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/workshops";
    }
}
