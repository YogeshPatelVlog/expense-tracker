package com.expense.tracker.service;

import com.expense.tracker.entity.Expense;
import com.expense.tracker.entity.User;
import com.expense.tracker.repository.ExpenseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

@Service
public class ExpenseService {

    @Autowired
    private ExpenseRepository expenseRepository;

    public Expense save(Expense expense) {
        return expenseRepository.save(expense);
    }

    public Optional<Expense> findById(Long id) {
        return expenseRepository.findById(id);
    }

    public void deleteById(Long id) {
        expenseRepository.deleteById(id);
    }

    public List<Expense> getAllByUser(User user) {
        return expenseRepository.findByUserOrderByDateDesc(user);
    }

    public List<Expense> getByUserAndCategory(User user, String category) {
        return expenseRepository.findByUserAndCategory(user, category);
    }

    public List<Expense> searchByTitle(User user, String title) {
        return expenseRepository.findByUserAndTitleContainingIgnoreCase(user, title);
    }

    public Double getTotalExpense(User user) {
        Double total = expenseRepository.getTotalByUser(user);
        return total != null ? total : 0.0;
    }

    public Double getTodayExpense(User user) {
        Double total = expenseRepository.getTodayTotalByUser(user, LocalDate.now());
        return total != null ? total : 0.0;
    }

    public Double getWeeklyExpense(User user) {
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(6);
        Double total = expenseRepository.getTotalByUserAndDateRange(user, start, end);
        return total != null ? total : 0.0;
    }

    public Double getMonthlyExpense(User user) {
        LocalDate end = LocalDate.now();
        LocalDate start = end.withDayOfMonth(1);
        Double total = expenseRepository.getTotalByUserAndDateRange(user, start, end);
        return total != null ? total : 0.0;
    }

    public List<Expense> getRecentExpenses(User user) {
        return expenseRepository.findTop5ByUserOrderByDateDesc(user, PageRequest.of(0, 5));
    }

    public List<Object[]> getCategoryTotals(User user) {
        return expenseRepository.getCategoryTotalsByUser(user);
    }

    public String getHighestCategory(User user) {
        List<Object[]> results = expenseRepository.getCategoryTotalsByUser(user);
        if (results != null && !results.isEmpty()) {
            return (String) results.get(0)[0];
        }
        return "N/A";
    }

    public Map<String, Double> getWeeklyChartData(User user) {
        Map<String, Double> data = new LinkedHashMap<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            Double total = expenseRepository.getTotalByUserAndDateRange(user, date, date);
            data.put(date.getDayOfWeek().name().substring(0, 3), total != null ? total : 0.0);
        }
        return data;
    }

    public Map<String, Double> getMonthlyChartData(User user) {
        Map<String, Double> data = new LinkedHashMap<>();
        for (int i = 5; i >= 0; i--) {
            LocalDate start = LocalDate.now().minusMonths(i).withDayOfMonth(1);
            LocalDate end = start.withDayOfMonth(start.lengthOfMonth());
            Double total = expenseRepository.getTotalByUserAndDateRange(user, start, end);
            data.put(start.getMonth().name().substring(0, 3), total != null ? total : 0.0);
        }
        return data;
    }

    public Map<String, Double> getCategoryChartData(User user) {
        Map<String, Double> data = new LinkedHashMap<>();
        List<Object[]> results = expenseRepository.getCategoryTotalsByUser(user);
        for (Object[] row : results) {
            data.put((String) row[0], (Double) row[1]);
        }
        return data;
    }

    public List<Expense> getByUserAndDateRange(User user, LocalDate start, LocalDate end) {
        return expenseRepository.findByUserAndDateBetweenOrderByDateDesc(user, start, end);
    }
}