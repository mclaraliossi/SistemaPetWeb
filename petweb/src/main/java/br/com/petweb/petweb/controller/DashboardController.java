package br.com.petweb.petweb.controller;

import java.time.YearMonth;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import br.com.petweb.petweb.service.DashboardService;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public String exibir(@RequestParam(defaultValue = "6") int meses, Model model) {
        model.addAttribute("dashboard", dashboardService.carregar(YearMonth.now(), meses));
        return "dashboard/dashboard";
    }
}
