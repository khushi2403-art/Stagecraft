package com.stagecraft.service;

import com.stagecraft.exception.InvalidBudgetException;
import com.stagecraft.exception.ProductionNotFoundException;
import com.stagecraft.model.Production;
import com.stagecraft.model.ProductionStatus;
import java.time.LocalDate;
import java.util.*;

/**
 * Service managing film production lifecycle, cataloging, and retrieval.
 * Uses HashMap for O(1) lookups and Comparator for sorting by budget.
 */
public class ProductionService {
    private final Map<String, Production> productionMap;

    public ProductionService(Map<String, Production> productionMap) {
        this.productionMap = productionMap;
    }

    public void createProduction(String id, String title, String genre, String description,
                                 double budget, LocalDate start, LocalDate end, ProductionStatus status)
            throws InvalidBudgetException {
        if (productionMap.containsKey(id)) {
            throw new IllegalArgumentException("Production with ID '" + id + "' already exists.");
        }
        Production prod = new Production(id, title, genre, description, budget, start, end, status);
        productionMap.put(id, prod);
    }

    public Production getProductionById(String id) throws ProductionNotFoundException {
        Production p = productionMap.get(id);
        if (p == null) {
            throw new ProductionNotFoundException("No production found with ID: " + id);
        }
        return p;
    }

    public List<Production> getAllProductions() {
        return new ArrayList<>(productionMap.values());
    }

    public List<Production> searchProductions(String query) {
        List<Production> results = new ArrayList<>();
        if (query == null || query.trim().isEmpty()) {
            return results;
        }
        String lowerQuery = query.toLowerCase().trim();
        for (Production p : productionMap.values()) {
            if (p.getProductionId().toLowerCase().contains(lowerQuery) ||
                p.getTitle().toLowerCase().contains(lowerQuery) ||
                p.getGenre().toLowerCase().contains(lowerQuery)) {
                results.add(p);
            }
        }
        return results;
    }

    public boolean updateProduction(String id, String title, String genre, String description,
                                   double budget, ProductionStatus status) throws ProductionNotFoundException, InvalidBudgetException {
        Production p = getProductionById(id);
        if (title != null && !title.trim().isEmpty()) p.setTitle(title);
        if (genre != null && !genre.trim().isEmpty()) p.setGenre(genre);
        if (description != null) p.setDescription(description);
        if (budget >= 0) p.setEstimatedBudget(budget);
        if (status != null) p.setStatus(status);
        return true;
    }

    public boolean deleteProduction(String id) throws ProductionNotFoundException {
        if (!productionMap.containsKey(id)) {
            throw new ProductionNotFoundException("Cannot delete: Production ID '" + id + "' does not exist.");
        }
        productionMap.remove(id);
        return true;
    }

    /**
     * Demonstrates Comparator usage to sort productions by estimated budget.
     */
    public List<Production> getProductionsSortedByBudget(boolean ascending) {
        List<Production> list = new ArrayList<>(productionMap.values());
        Comparator<Production> budgetComparator = new Comparator<Production>() {
            @Override
            public int compare(Production p1, Production p2) {
                int cmp = Double.compare(p1.getEstimatedBudget(), p2.getEstimatedBudget());
                return ascending ? cmp : -cmp;
            }
        };
        Collections.sort(list, budgetComparator);
        return list;
    }
}

