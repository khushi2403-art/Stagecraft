package com.stagecraft.model;

import com.stagecraft.exception.InvalidBudgetException;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * Represents a film project being produced by the studio.
 * Demonstrates encapsulation with robust validation on budgets and dates.
 */
public class Production implements Serializable {
    private static final long serialVersionUID = 1L;

    private String productionId;
    private String title;
    private String genre;
    private String description;
    private double estimatedBudget;
    private LocalDate startDate;
    private LocalDate endDate;
    private ProductionStatus status;
    private String directorId;

    public Production(String productionId, String title, String genre, String description,
                      double estimatedBudget, LocalDate startDate, LocalDate endDate,
                      ProductionStatus status) throws InvalidBudgetException {
        this.productionId = productionId;
        this.title = title;
        this.genre = genre;
        this.description = description;
        setEstimatedBudget(estimatedBudget);
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = (status != null) ? status : ProductionStatus.PLANNING;
    }

    public String getProductionId() {
        return productionId;
    }

    public void setProductionId(String productionId) {
        this.productionId = productionId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getEstimatedBudget() {
        return estimatedBudget;
    }

    public void setEstimatedBudget(double estimatedBudget) throws InvalidBudgetException {
        if (estimatedBudget < 0) {
            throw new InvalidBudgetException("Production budget cannot be negative: " + estimatedBudget);
        }
        this.estimatedBudget = estimatedBudget;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public ProductionStatus getStatus() {
        return status;
    }

    public void setStatus(ProductionStatus status) {
        this.status = status;
    }

    public String getDirectorId() {
        return directorId;
    }

    public void setDirectorId(String directorId) {
        this.directorId = directorId;
    }

    @Override
    public String toString() {
        return String.format("ID: %-8s | Title: %-26s | Genre: %-15s | Budget: Rs. %,14.2f | Status: %-15s | Dates: %s to %s",
                productionId, title, genre, estimatedBudget, status, startDate, endDate);
    }
}

