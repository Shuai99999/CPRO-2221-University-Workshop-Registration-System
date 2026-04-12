package org.example.cpro2221universityworkshopregistrationsystem.controller;

import org.example.cpro2221universityworkshopregistrationsystem.service.WorkshopService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {

    private static final int DEFAULT_PAGE_SIZE = 5;

    private final WorkshopService workshopService;

    public HomeController(WorkshopService workshopService) {
        this.workshopService = workshopService;
    }

    @GetMapping("/")
    public String home(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "" + DEFAULT_PAGE_SIZE) int size,
            Model model) {
        int pageSize = size > 0 && size <= 50 ? size : DEFAULT_PAGE_SIZE;
        var pageable = PageRequest.of(
                Math.max(page, 0),
                pageSize,
                Sort.by(Sort.Direction.ASC, "start_datetime"));
        model.addAttribute("workshopsPage", workshopService.getUpcomingWorkshops(pageable));
        return "index";
    }
}