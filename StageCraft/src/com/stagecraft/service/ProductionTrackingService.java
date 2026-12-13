package com.stagecraft.service;

import com.stagecraft.exception.ProductionNotFoundException;
import com.stagecraft.model.Production;
import com.stagecraft.model.Scene;
import com.stagecraft.model.SceneStatus;
import java.util.*;

/**
 * Service managing filming progress, scene completion statuses,
 * and overall percentage calculations.
 */
public class ProductionTrackingService {
    private final Map<String, Scene> sceneMap;
    private final Map<String, Production> productionMap;

    public ProductionTrackingService(Map<String, Scene> sceneMap, Map<String, Production> productionMap) {
        this.sceneMap = sceneMap;
        this.productionMap = productionMap;
    }

    public boolean markSceneCompleted(String sceneId) {
        Scene s = sceneMap.get(sceneId);
        if (s != null) {
            s.setStatus(SceneStatus.COMPLETED);
            return true;
        }
        return false;
    }

    public List<Scene> getCompletedScenes(String productionId) {
        List<Scene> list = new ArrayList<>();
        for (Scene s : sceneMap.values()) {
            if ((productionId == null || productionId.equalsIgnoreCase(s.getProductionId())) &&
                s.getStatus() == SceneStatus.COMPLETED) {
                list.add(s);
            }
        }
        return list;
    }

    public List<Scene> getPendingScenes(String productionId) {
        List<Scene> list = new ArrayList<>();
        for (Scene s : sceneMap.values()) {
            if ((productionId == null || productionId.equalsIgnoreCase(s.getProductionId())) &&
                s.getStatus() != SceneStatus.COMPLETED) {
                list.add(s);
            }
        }
        return list;
    }

    /**
     * Calculates completion percentage: (completed / total) * 100.
     * Safely handles the boundary condition where total scenes == 0.
     */
    public double calculateCompletionPercentage(String productionId) {
        int total = 0;
        int completed = 0;

        for (Scene s : sceneMap.values()) {
            if (productionId == null || productionId.equalsIgnoreCase(s.getProductionId())) {
                total++;
                if (s.getStatus() == SceneStatus.COMPLETED) {
                    completed++;
                }
            }
        }

        if (total == 0) {
            return 0.0;
        }
        return ((double) completed / total) * 100.0;
    }

    public String generateProgressReport(String productionId) throws ProductionNotFoundException {
        Production p = productionMap.get(productionId);
        if (p == null) {
            throw new ProductionNotFoundException("Production ID '" + productionId + "' not found.");
        }

        List<Scene> completed = getCompletedScenes(productionId);
        List<Scene> pending = getPendingScenes(productionId);
        int total = completed.size() + pending.size();
        double percentage = calculateCompletionPercentage(productionId);

        StringBuilder sb = new StringBuilder();
        sb.append("\n=======================================================\n");
        sb.append(String.format(" PRODUCTION PROGRESS SUMMARY: %s (%s)\n", p.getTitle(), p.getProductionId()));
        sb.append("=======================================================\n");
        sb.append(String.format("Status:              %s\n", p.getStatus()));
        sb.append(String.format("Total Scenes:        %d\n", total));
        sb.append(String.format("Completed Scenes:    %d\n", completed.size()));
        sb.append(String.format("Pending Scenes:      %d\n", pending.size()));
        sb.append(String.format("Completion Rate:     %.1f%%\n", percentage));
        sb.append("=======================================================\n");

        return sb.toString();
    }
}

