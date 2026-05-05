package org.example.ss16.controller;

import lombok.RequiredArgsConstructor;
import org.example.ss16.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/dashboard")
@RequiredArgsConstructor
public class AdminDashboardController {
    private final OrderService orderService;

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("totalRevenue", orderService.getTotalRevenue());
        model.addAttribute("topProducts", orderService.getTop5Products());
        return "admin/dashboard";
    }
}
