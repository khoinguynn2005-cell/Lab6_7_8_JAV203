package com.poly.lab6.controller;

import com.poly.lab6.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ReportController {

    @Autowired
    ReportService reportService;

    // Bai 5 (bao cao theo workshop) va Bai 6 (top workshop bang native SQL)
    @GetMapping("/report/workshop")
    public String workshopReport(Model model) {
        model.addAttribute("report", reportService.getWorkshopReport());
        model.addAttribute("top", reportService.getTopWorkshops());
        return "report/workshop-report";
    }

    @GetMapping("/report/paid")
    public String paidReport(Model model) {
        model.addAttribute("payments", reportService.getPaymentReport());
        return "report/paid-report";
    }
}
