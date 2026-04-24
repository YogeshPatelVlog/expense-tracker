package com.expense.tracker.controller;

import com.expense.tracker.entity.User;
import com.expense.tracker.service.ExpenseService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Map;

@Controller
public class ReportsController {

    @Autowired
    private ExpenseService expenseService;

    @GetMapping("/reports")
    public String reports(HttpSession session, Model model) throws JsonProcessingException {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) return "redirect:/login";

        ObjectMapper mapper = new ObjectMapper();

        Map<String, Double> weeklyData = expenseService.getWeeklyChartData(user);
        Map<String, Double> monthlyData = expenseService.getMonthlyChartData(user);
        Map<String, Double> categoryData = expenseService.getCategoryChartData(user);

        model.addAttribute("user", user);
        model.addAttribute("weeklyLabels", mapper.writeValueAsString(weeklyData.keySet()));
        model.addAttribute("weeklyValues", mapper.writeValueAsString(weeklyData.values()));
        model.addAttribute("monthlyLabels", mapper.writeValueAsString(monthlyData.keySet()));
        model.addAttribute("monthlyValues", mapper.writeValueAsString(monthlyData.values()));
        model.addAttribute("categoryLabels", mapper.writeValueAsString(categoryData.keySet()));
        model.addAttribute("categoryValues", mapper.writeValueAsString(categoryData.values()));

        return "reports";
    }
}