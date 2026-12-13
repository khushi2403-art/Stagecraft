package com.stagecraft.service;

import com.stagecraft.exception.ProductionNotFoundException;
import com.stagecraft.model.*;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Generates daily production call sheets aggregating scenes, locations,
 * assigned cast, crew, required equipment, reporting time, and special instructions.
 */
public class CallSheetService {
    private final Map<String, Production> productionMap;
    private final Map<String, Scene> sceneMap;
    private final Map<String, Actor> actorMap;
    private final Map<String, CrewMember> crewMap;
    private final Map<String, Location> locationMap;
    private final Map<String, Equipment> equipmentMap;

    public CallSheetService(Map<String, Production> productionMap,
                            Map<String, Scene> sceneMap,
                            Map<String, Actor> actorMap,
                            Map<String, CrewMember> crewMap,
                            Map<String, Location> locationMap,
                            Map<String, Equipment> equipmentMap) {
        this.productionMap = productionMap;
        this.sceneMap = sceneMap;
        this.actorMap = actorMap;
        this.crewMap = crewMap;
        this.locationMap = locationMap;
        this.equipmentMap = equipmentMap;
    }

    public String generateCallSheet(String productionId, LocalDate shootingDate,
                                    String reportingTime, String specialInstructions)
            throws ProductionNotFoundException {
        Production production = productionMap.get(productionId);
        if (production == null) {
            throw new ProductionNotFoundException("Production ID '" + productionId + "' does not exist.");
        }

        List<Scene> dayScenes = sceneMap.values().stream()
                .filter(s -> productionId.equalsIgnoreCase(s.getProductionId()))
                .filter(s -> shootingDate.equals(s.getShootingDate()))
                .sorted(Comparator.comparing(Scene::getStartTime))
                .collect(Collectors.toList());

        List<Actor> assignedActors = actorMap.values().stream()
                .filter(a -> productionId.equalsIgnoreCase(a.getAssignedProductionId()))
                .sorted(Comparator.comparing(Actor::getName))
                .collect(Collectors.toList());

        List<CrewMember> assignedCrew = crewMap.values().stream()
                .sorted(Comparator.comparing(CrewMember::getDepartment).thenComparing(CrewMember::getName))
                .collect(Collectors.toList());

        Set<String> locationIds = new LinkedHashSet<>();
        Set<String> equipmentIds = new LinkedHashSet<>();
        for (Scene scene : dayScenes) {
            if (scene.getLocationId() != null && !scene.getLocationId().trim().isEmpty()) {
                locationIds.add(scene.getLocationId());
            }
            equipmentIds.addAll(scene.getRequiredEquipmentIds());
        }

        String effectiveReportingTime = (reportingTime != null && !reportingTime.trim().isEmpty())
                ? reportingTime.trim()
                : (dayScenes.isEmpty() ? "07:00" : dayScenes.get(0).getStartTime().minusHours(1).toString());

        String effectiveInstructions = (specialInstructions != null && !specialInstructions.trim().isEmpty())
                ? specialInstructions.trim()
                : "Report 60 minutes prior to first shot. Carry studio ID badges and attend safety briefing.";

        StringBuilder sb = new StringBuilder();
        String border = "========================================================================\n";
        String divider = "------------------------------------------------------------------------\n";

        sb.append(border);
        sb.append("                     STAGECRAFT DAILY CALL SHEET                        \n");
        sb.append(border);
        sb.append(String.format("Production Name   : %s (%s)\n", production.getTitle(), production.getProductionId()));
        sb.append(String.format("Genre / Status    : %s | %s\n", production.getGenre(), production.getStatus()));
        sb.append(String.format("Shooting Date     : %s\n", shootingDate));
        sb.append(String.format("Reporting Time    : %s\n", effectiveReportingTime));
        sb.append(divider);

        sb.append("1. SCENE DETAILS\n");
        if (dayScenes.isEmpty()) {
            sb.append("   No scenes scheduled for this production on ").append(shootingDate).append(".\n");
        } else {
            for (Scene s : dayScenes) {
                sb.append(String.format("   - [%s] %s | Time: %s - %s | Priority: %s | Status: %s\n",
                        s.getSceneId(), s.getSceneName(), s.getStartTime(), s.getEndTime(),
                        s.getPriority(), s.getStatus()));
            }
        }
        sb.append(divider);

        sb.append("2. SHOOTING LOCATION(S)\n");
        if (locationIds.isEmpty()) {
            sb.append("   No locations linked to scheduled scenes on this date.\n");
        } else {
            for (String locId : locationIds) {
                Location loc = locationMap.get(locId);
                if (loc != null) {
                    sb.append(String.format("   - [%s] %s - %s\n",
                            loc.getLocationId(), loc.getName(), loc.getAddress()));
                } else {
                    sb.append(String.format("   - [%s] (Location details unavailable)\n", locId));
                }
            }
        }
        sb.append(divider);

        sb.append("3. ASSIGNED ACTORS (CAST CALL)\n");
        if (assignedActors.isEmpty()) {
            sb.append("   No actors assigned to this production.\n");
        } else {
            for (Actor a : assignedActors) {
                sb.append(String.format("   - [%s] %-22s | Role: %-20s | Contact: %s\n",
                        a.getMemberId(), a.getName(), a.getCharacterName(), a.getContactInfo()));
            }
        }
        sb.append(divider);

        sb.append("4. ASSIGNED CREW\n");
        if (assignedCrew.isEmpty()) {
            sb.append("   No crew members registered.\n");
        } else {
            for (CrewMember c : assignedCrew) {
                sb.append(String.format("   - [%s] %-20s | %-18s | Dept: %-15s | Contact: %s\n",
                        c.getMemberId(), c.getName(), c.getClass().getSimpleName(),
                        c.getDepartment(), c.getContactInfo()));
            }
        }
        sb.append(divider);

        sb.append("5. REQUIRED EQUIPMENT\n");
        if (equipmentIds.isEmpty()) {
            sb.append("   No specific equipment listed for this shooting date.\n");
        } else {
            for (String eqId : equipmentIds) {
                Equipment eq = equipmentMap.get(eqId);
                if (eq != null) {
                    sb.append(String.format("   - [%s] %-32s | Category: %-10s | Condition: %s\n",
                            eq.getEquipmentId(), eq.getName(), eq.getCategory(), eq.getCondition()));
                } else {
                    sb.append(String.format("   - [%s] (Equipment details unavailable)\n", eqId));
                }
            }
        }
        sb.append(divider);

        sb.append("6. SPECIAL INSTRUCTIONS\n");
        sb.append("   ").append(effectiveInstructions).append("\n");
        sb.append(border);

        return sb.toString();
    }

    public void exportCallSheetToFile(String callSheetText, String filePath) throws IOException {
        File file = new File(filePath);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write(callSheetText);
        }
    }
}
