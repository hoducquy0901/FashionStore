package com.fashionstore.controller;

import com.fashionstore.service.AdminStatisticsService;
import com.fashionstore.service.AdminStatisticsService.StatisticsOverview;
import java.time.LocalDate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin/statistics")
public class AdminStatisticsController {
    private final AdminStatisticsService statisticsService;

    public AdminStatisticsController(AdminStatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping
    public String overview(@RequestParam(required = false) String fromDate,
                           @RequestParam(required = false) String toDate, Model model) {
        LocalDate to = toDate == null || toDate.isBlank() ? LocalDate.now() : LocalDate.parse(toDate);
        LocalDate from = fromDate == null || fromDate.isBlank() ? to.withDayOfMonth(1) : LocalDate.parse(fromDate);
        if (from.isAfter(to)) {
            LocalDate swap = from;
            from = to;
            to = swap;
        }

        StatisticsOverview overview = statisticsService.getOverview(from, to);
        model.addAttribute("productCount", overview.productCount());
        model.addAttribute("userCount", overview.userCount());
        model.addAttribute("pendingCount", overview.pendingCount());
        model.addAttribute("completedCount", overview.completedCount());
        model.addAttribute("cancelledCount", overview.cancelledCount());
        model.addAttribute("returnedCount", overview.returnedCount());
        model.addAttribute("revenue", overview.revenue());
        model.addAttribute("dayLabels", overview.dayLabels());
        model.addAttribute("revenueValues", overview.revenueValues());
        model.addAttribute("bestProductLabels", overview.bestProductLabels());
        model.addAttribute("bestProductValues", overview.bestProductValues());
        model.addAttribute("fromDate", from.toString());
        model.addAttribute("toDate", to.toString());
        return "admin/statistics";
    }
}
