package com.expense.tracker.controller;

import com.expense.tracker.entity.Expense;
import com.expense.tracker.entity.User;
import com.expense.tracker.service.ExpenseService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/expenses")
public class ExpenseController {

    @Autowired
    private ExpenseService expenseService;

    private User getUser(HttpSession session) {
        return (User) session.getAttribute("loggedInUser");
    }

    @GetMapping
    public String listExpenses(HttpSession session, Model model,
                               @RequestParam(required = false) String search,
                               @RequestParam(required = false) String category) {
        User user = getUser(session);
        if (user == null) return "redirect:/login";

        List<Expense> expenses;
        if (search != null && !search.isEmpty()) {
            expenses = expenseService.searchByTitle(user, search);
        } else if (category != null && !category.isEmpty()) {
            expenses = expenseService.getByUserAndCategory(user, category);
        } else {
            expenses = expenseService.getAllByUser(user);
        }

        model.addAttribute("expenses", expenses);
        model.addAttribute("user", user);
        model.addAttribute("search", search);
        model.addAttribute("selectedCategory", category);
        model.addAttribute("categories", getCategories());
        return "expenses-list";
    }

    @GetMapping("/add")
    public String addExpensePage(HttpSession session, Model model) {
        User user = getUser(session);
        if (user == null) return "redirect:/login";
        model.addAttribute("expense", new Expense());
        model.addAttribute("user", user);
        model.addAttribute("categories", getCategories());
        return "add-expense";
    }

    @PostMapping("/add")
    public String addExpense(@RequestParam String title,
                             @RequestParam Double amount,
                             @RequestParam String category,
                             @RequestParam String date,
                             @RequestParam(required = false) String notes,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        User user = getUser(session);
        if (user == null) return "redirect:/login";

        Expense expense = new Expense();
        expense.setTitle(title);
        expense.setAmount(amount);
        expense.setCategory(category);
        expense.setDate(LocalDate.parse(date));
        expense.setNotes(notes);
        expense.setUser(user);
        expenseService.save(expense);

        redirectAttributes.addFlashAttribute("success", "Expense added successfully!");
        return "redirect:/expenses";
    }

    @GetMapping("/edit/{id}")
    public String editExpensePage(@PathVariable Long id, HttpSession session, Model model) {
        User user = getUser(session);
        if (user == null) return "redirect:/login";

        Optional<Expense> expense = expenseService.findById(id);
        if (expense.isEmpty() || !expense.get().getUser().getId().equals(user.getId())) {
            return "redirect:/expenses";
        }

        model.addAttribute("expense", expense.get());
        model.addAttribute("user", user);
        model.addAttribute("categories", getCategories());
        return "edit-expense";
    }

    @PostMapping("/edit/{id}")
    public String editExpense(@PathVariable Long id,
                              @RequestParam String title,
                              @RequestParam Double amount,
                              @RequestParam String category,
                              @RequestParam String date,
                              @RequestParam(required = false) String notes,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        User user = getUser(session);
        if (user == null) return "redirect:/login";

        Optional<Expense> optExpense = expenseService.findById(id);
        if (optExpense.isEmpty() || !optExpense.get().getUser().getId().equals(user.getId())) {
            return "redirect:/expenses";
        }

        Expense expense = optExpense.get();
        expense.setTitle(title);
        expense.setAmount(amount);
        expense.setCategory(category);
        expense.setDate(LocalDate.parse(date));
        expense.setNotes(notes);
        expenseService.save(expense);

        redirectAttributes.addFlashAttribute("success", "Expense updated successfully!");
        return "redirect:/expenses";
    }

    @GetMapping("/delete/{id}")
    public String deleteExpense(@PathVariable Long id, HttpSession session,
                                RedirectAttributes redirectAttributes) {
        User user = getUser(session);
        if (user == null) return "redirect:/login";

        Optional<Expense> expense = expenseService.findById(id);
        if (expense.isPresent() && expense.get().getUser().getId().equals(user.getId())) {
            expenseService.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Expense deleted.");
        }
        return "redirect:/expenses";
    }

    private List<String> getCategories() {
        return List.of("Food", "Travel", "Shopping", "Rent", "Bills",
                "Education", "Health", "Entertainment", "Fuel", "Others");
    }
}