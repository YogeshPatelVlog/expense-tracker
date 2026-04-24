package com.expense.tracker.controller;

import com.expense.tracker.entity.User;
import com.expense.tracker.service.ExpenseService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    @Autowired
    private ExpenseService expenseService;

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) return "redirect:/login";

        model.addAttribute("user", user);
        model.addAttribute("totalExpense", expenseService.getTotalExpense(user));
        model.addAttribute("todayExpense", expenseService.getTodayExpense(user));
        model.addAttribute("weeklyExpense", expenseService.getWeeklyExpense(user));
        model.addAttribute("monthlyExpense", expenseService.getMonthlyExpense(user));
        model.addAttribute("highestCategory", expenseService.getHighestCategory(user));
        model.addAttribute("recentExpenses", expenseService.getRecentExpenses(user));

        return "dashboard";
    }
}