package com.stagecraft.service;

import com.stagecraft.exception.InvalidBudgetException;
import com.stagecraft.exception.ProductionNotFoundException;
import com.stagecraft.model.Expense;
import com.stagecraft.model.Production;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service managing production expenses, balance calculations,
 * and Stream-based financial analytics with 80% budget utilization warnings.
 */
public class BudgetService {
    public static final double WARNING_THRESHOLD_PERCENT = 80.0;

    private final List<Expense> expenseList;
    private final Map<String, Production> productionMap;

    public BudgetService(List<Expense> expenseList, Map<String, Production> productionMap) {
        this.expenseList = expenseList;
        this.productionMap = productionMap;
    }

    public void recordExpense(String expenseId, String productionId, String category,
                              String description, double amount, LocalDate date)
            throws InvalidBudgetException, ProductionNotFoundException {
        if (!productionMap.containsKey(productionId)) {
            throw new ProductionNotFoundException("Cannot record expense: Production ID '" + productionId + "' not found.");
        }
        for (Expense e : expenseList) {
            if (e.getExpenseId().equalsIgnoreCase(expenseId)) {
                throw new IllegalArgumentException("Expense ID '" + expenseId + "' already exists.");
            }
        }
        Expense expense = new Expense(expenseId, productionId, category, description, amount, date);
        expenseList.add(expense);
    }

    public List<Expense> getAllExpenses() {
        return new ArrayList<>(expenseList);
    }

    public List<Expense> getExpensesByProduction(String productionId) {
        if (productionId == null) return new ArrayList<>();
        return expenseList.stream()
                .filter(e -> productionId.equalsIgnoreCase(e.getProductionId()))
                .collect(Collectors.toList());
    }

    public double calculateTotalEstimatedBudgetAllProductions() {
        return productionMap.values().stream()
                .mapToDouble(Production::getEstimatedBudget)
                .sum();
    }

    public double calculateTotalExpenditure(String productionId) {
        return expenseList.stream()
                .filter(e -> productionId == null || productionId.equalsIgnoreCase(e.getProductionId()))
                .mapToDouble(Expense::getAmount)
                .sum();
    }

    public double calculateRemainingBudget(String productionId) throws ProductionNotFoundException {
        Production p = productionMap.get(productionId);
        if (p == null) {
            throw new ProductionNotFoundException("Production ID '" + productionId + "' does not exist.");
        }
        return p.getEstimatedBudget() - calculateTotalExpenditure(productionId);
    }

    public double calculateBudgetUtilizationPercent(String productionId) throws ProductionNotFoundException {
        Production p = productionMap.get(productionId);
        if (p == null) {
            throw new ProductionNotFoundException("Production ID '" + productionId + "' does not exist.");
        }
        if (p.getEstimatedBudget() <= 0) {
            return 0.0;
        }
        return (calculateTotalExpenditure(productionId) / p.getEstimatedBudget()) * 100.0;
    }

    public boolean isOverWarningThreshold(String productionId) throws ProductionNotFoundException {
        return calculateBudgetUtilizationPercent(productionId) >= WARNING_THRESHOLD_PERCENT;
    }

    /**
     * Aggregates expenses by category using Java Streams groupingBy & summingDouble.
     */
    public Map<String, Double> getExpensesByCategory(String productionId) {
        return expenseList.stream()
                .filter(e -> productionId == null || productionId.equalsIgnoreCase(e.getProductionId()))
                .collect(Collectors.groupingBy(
                        Expense::getCategory,
                        LinkedHashMap::new,
                        Collectors.summingDouble(Expense::getAmount)
                ));
    }

    /**
     * Finds the highest spending expense category for a production (or globally if productionId is null).
     */
    public Map.Entry<String, Double> getHighestExpenseCategory(String productionId) {
        return getExpensesByCategory(productionId).entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .orElse(null);
    }

    /**
     * Compares budgets across all productions sorted by utilization percentage descending.
     */
    public List<ProductionFinancialSummary> getAllProductionFinancialSummaries() {
        List<ProductionFinancialSummary> summaries = new ArrayList<>();
        for (Production p : productionMap.values()) {
            double estimated = p.getEstimatedBudget();
            double spent = calculateTotalExpenditure(p.getProductionId());
            double remaining = estimated - spent;
            double utilization = (estimated > 0) ? (spent / estimated) * 100.0 : 0.0;
            Map.Entry<String, Double> topCat = getHighestExpenseCategory(p.getProductionId());
            String topCategoryName = (topCat != null) ? topCat.getKey() : "None";
            double topCategoryAmount = (topCat != null) ? topCat.getValue() : 0.0;
            summaries.add(new ProductionFinancialSummary(
                    p.getProductionId(), p.getTitle(), estimated, spent, remaining,
                    utilization, topCategoryName, topCategoryAmount));
        }
        summaries.sort(Comparator.comparingDouble(ProductionFinancialSummary::getUtilizationPercent).reversed());
        return summaries;
    }

    public List<Expense> getExpensesSortedByAmount(String productionId, boolean ascending) {
        List<Expense> list = getExpensesByProduction(productionId);
        Comparator<Expense> amountComparator = Comparator.comparingDouble(Expense::getAmount);
        if (!ascending) {
            amountComparator = amountComparator.reversed();
        }
        list.sort(amountComparator);
        return list;
    }

    public static class ProductionFinancialSummary {
        private final String productionId;
        private final String title;
        private final double estimatedBudget;
        private final double totalExpenses;
        private final double remainingBudget;
        private final double utilizationPercent;
        private final String highestCategory;
        private final double highestCategoryAmount;

        public ProductionFinancialSummary(String productionId, String title, double estimatedBudget,
                                          double totalExpenses, double remainingBudget, double utilizationPercent,
                                          String highestCategory, double highestCategoryAmount) {
            this.productionId = productionId;
            this.title = title;
            this.estimatedBudget = estimatedBudget;
            this.totalExpenses = totalExpenses;
            this.remainingBudget = remainingBudget;
            this.utilizationPercent = utilizationPercent;
            this.highestCategory = highestCategory;
            this.highestCategoryAmount = highestCategoryAmount;
        }

        public String getProductionId() { return productionId; }
        public String getTitle() { return title; }
        public double getEstimatedBudget() { return estimatedBudget; }
        public double getTotalExpenses() { return totalExpenses; }
        public double getRemainingBudget() { return remainingBudget; }
        public double getUtilizationPercent() { return utilizationPercent; }
        public String getHighestCategory() { return highestCategory; }
        public double getHighestCategoryAmount() { return highestCategoryAmount; }
        public boolean isWarningTriggered() { return utilizationPercent >= WARNING_THRESHOLD_PERCENT; }
    }
}
