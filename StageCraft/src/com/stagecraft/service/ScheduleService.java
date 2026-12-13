package com.stagecraft.service;

import com.stagecraft.exception.EquipmentUnavailableException;
import com.stagecraft.exception.SchedulingConflictException;
import com.stagecraft.model.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service managing scene creation, time slots, chronological organization,
 * conflict verification, and intelligent PriorityQueue-based shooting prioritization.
 */
public class ScheduleService {
    private final Map<String, Scene> sceneMap;
    private final Map<String, Location> locationMap;
    private final Map<String, Equipment> equipmentMap;

    public ScheduleService(Map<String, Scene> sceneMap, Map<String, Location> locationMap, Map<String, Equipment> equipmentMap) {
        this.sceneMap = sceneMap;
        this.locationMap = locationMap;
        this.equipmentMap = equipmentMap;
    }

    public void scheduleScene(Scene newScene) throws SchedulingConflictException, EquipmentUnavailableException {
        if (newScene == null) {
            throw new IllegalArgumentException("Scene cannot be null.");
        }
        if (sceneMap.containsKey(newScene.getSceneId())) {
            throw new IllegalArgumentException("Scene ID '" + newScene.getSceneId() + "' already exists.");
        }
        if (newScene.getStartTime().isAfter(newScene.getEndTime()) || newScene.getStartTime().equals(newScene.getEndTime())) {
            throw new SchedulingConflictException("Scene start time must precede end time.");
        }

        if (newScene.getLocationId() != null && !newScene.getLocationId().trim().isEmpty()) {
            if (!locationMap.containsKey(newScene.getLocationId())) {
                throw new SchedulingConflictException("Location ID '" + newScene.getLocationId() + "' does not exist.");
            }
        }

        for (String eqId : newScene.getRequiredEquipmentIds()) {
            Equipment eq = equipmentMap.get(eqId);
            if (eq == null) {
                throw new EquipmentUnavailableException("Equipment ID '" + eqId + "' does not exist in inventory.");
            }
            if (eq.isDamaged() || eq.isUnderMaintenance()) {
                throw new EquipmentUnavailableException("Equipment '" + eq.getName() + "' (" + eqId + ") is "
                        + eq.getCondition() + " and cannot be scheduled.");
            }
        }

        for (Scene existing : sceneMap.values()) {
            if (existing.getStatus() == SceneStatus.CANCELLED) {
                continue;
            }
            if (isTimeOverlap(newScene, existing)) {
                if (newScene.getLocationId() != null &&
                        newScene.getLocationId().equalsIgnoreCase(existing.getLocationId())) {
                    throw new SchedulingConflictException(
                            "Location Conflict: Location [" + newScene.getLocationId() +
                                    "] is already booked by Scene '" + existing.getSceneName() +
                                    "' (" + existing.getSceneId() + ") during " + existing.getStartTime() + "-" + existing.getEndTime());
                }

                for (String eqId : newScene.getRequiredEquipmentIds()) {
                    if (existing.getRequiredEquipmentIds().contains(eqId)) {
                        Equipment eq = equipmentMap.get(eqId);
                        String eqName = (eq != null) ? eq.getName() : eqId;
                        throw new EquipmentUnavailableException(
                                "Equipment Conflict: Gear '" + eqName + "' (" + eqId +
                                        ") is already assigned to Scene '" + existing.getSceneName() +
                                        "' (" + existing.getSceneId() + ") during overlapping time.");
                    }
                }
            }
        }

        sceneMap.put(newScene.getSceneId(), newScene);
    }

    private boolean isTimeOverlap(Scene s1, Scene s2) {
        if (!s1.getShootingDate().equals(s2.getShootingDate())) {
            return false;
        }
        return s1.getStartTime().isBefore(s2.getEndTime()) && s2.getStartTime().isBefore(s1.getEndTime());
    }

    public boolean updateScenePriority(String sceneId, PriorityLevel priority, LocalDate deadline) {
        Scene s = sceneMap.get(sceneId);
        if (s == null) {
            return false;
        }
        s.setPriority(priority);
        if (deadline != null) {
            s.setDeadline(deadline);
        }
        return true;
    }

    public Scene getSceneById(String id) {
        return sceneMap.get(id);
    }

    public List<Scene> getAllScenes() {
        return new ArrayList<>(sceneMap.values());
    }

    public List<Scene> getScenesByProduction(String productionId) {
        if (productionId == null) return new ArrayList<>();
        return sceneMap.values().stream()
                .filter(s -> productionId.equalsIgnoreCase(s.getProductionId()))
                .collect(Collectors.toList());
    }

    /**
     * Builds a PriorityQueue prioritizing scenes with higher priority,
     * approaching deadlines, and earlier shooting dates/times.
     */
    public List<Scene> getPrioritizedScenes(String productionId) {
        Comparator<Scene> priorityComparator = Comparator
                .comparingInt((Scene s) -> s.getPriority().getWeight())
                .thenComparing(Scene::getDeadline, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(Scene::getShootingDate)
                .thenComparing(Scene::getStartTime);

        PriorityQueue<Scene> queue = new PriorityQueue<>(priorityComparator);
        List<Scene> source = (productionId == null || productionId.trim().isEmpty())
                ? getAllScenes()
                : getScenesByProduction(productionId);

        queue.addAll(source);

        List<Scene> ordered = new ArrayList<>();
        while (!queue.isEmpty()) {
            ordered.add(queue.poll());
        }
        return ordered;
    }

    public List<Scene> getDelayedScenes(String productionId) {
        return getPrioritizedScenes(productionId).stream()
                .filter(Scene::isDelayed)
                .collect(Collectors.toList());
    }

    public List<Scene> getNextScenesToFilm(String productionId, int limit) {
        return getPrioritizedScenes(productionId).stream()
                .filter(s -> s.getStatus() == SceneStatus.SCHEDULED || s.getStatus() == SceneStatus.IN_PROGRESS)
                .limit(Math.max(1, limit))
                .collect(Collectors.toList());
    }

    public TreeMap<LocalDate, List<Scene>> getChronologicalSchedule(String productionId) {
        TreeMap<LocalDate, List<Scene>> scheduleMap = new TreeMap<>();
        List<Scene> scenes = (productionId == null || productionId.trim().isEmpty())
                ? getAllScenes()
                : getScenesByProduction(productionId);

        for (Scene s : scenes) {
            scheduleMap.computeIfAbsent(s.getShootingDate(), k -> new ArrayList<>()).add(s);
        }

        Comparator<Scene> timeComparator = Comparator.comparing(Scene::getStartTime);
        for (List<Scene> dailyScenes : scheduleMap.values()) {
            dailyScenes.sort(timeComparator);
        }

        return scheduleMap;
    }

    public boolean deleteScene(String id) {
        return sceneMap.remove(id) != null;
    }
}
