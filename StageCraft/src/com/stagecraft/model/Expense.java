package com.stagecraft.model;

import com.stagecraft.exception.InvalidBudgetException;
import com.stagecraft.interfaces.Payable;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * Represents a financial expense incurred during film production.
 * Implements Payable to unify financial records.
 */
public class Expense implements Serializable, Payable {
    private static final long serialVersionUID = 1L;

    private String expenseId;
    private String productionId;
    private String category;
    private String description;
    private double amount;
    private LocalDate expenseDate;

    public Expense(String expenseId, String productionId, String category, String description,
                   double amount, LocalDate expenseDate) throws InvalidBudgetException {
        this.expenseId = expenseId;
        this.productionId = productionId;
        this.category = category;
        this.description = description;
        setAmount(amount);
        this.expenseDate = (expenseDate != null) ? expenseDate : LocalDate.now();
    }

    public String getExpenseId() {
        return expenseId;
    }

    public void setExpenseId(String expenseId) {
        this.expenseId = expenseId;
    }

    public String getProductionId() {
        return productionId;
    }

    public void setProductionId(String productionId) {
        this.productionId = productionId;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) throws InvalidBudgetException {
        if (amount <= 0) {
            throw new InvalidBudgetException("Expense amount must be strictly positive: " + amount);
        }
        this.amount = amount;
    }

    public LocalDate getExpenseDate() {
        return expenseDate;
    }

    public void setExpenseDate(LocalDate expenseDate) {
        this.expenseDate = expenseDate;
    }

    @Override
    public double getPaymentAmount() {
        return this.amount;
    }

    @Override
    public String getPayeeDetails() {
        return "Expense [" + category + "] - " + description + " (Movie: " + productionId + ")";
    }

    @Override
    public String toString() {
        return String.format("ID: %-8s | Movie: %-8s | Category: %-22s | Amount: Rs. %,12.2f | Date: %s | Notes: %s",
                expenseId, productionId, category, amount, expenseDate, description);
    }
}

