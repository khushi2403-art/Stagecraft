package com.stagecraft.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a single filming scene within a movie production.
 * Implements Comparable for chronological ordering and supports priority & deadline tracking.
 */
public class Scene implements Serializable, Comparable<Scene> {
    private static final long serialVersionUID = 2L;

    private String sceneId;
    private String sceneName;
    private String productionId;
    private LocalDate shootingDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String locationId;
    private List<String> requiredEquipmentIds;
    private SceneStatus status;
    private PriorityLevel priority;
    private LocalDate deadline;

    public Scene(String sceneId, String sceneName, String productionId, LocalDate shootingDate,
                 LocalTime startTime, LocalTime endTime, String locationId) {
        this(sceneId, sceneName, productionId, shootingDate, startTime, endTime,
                locationId, PriorityLevel.MEDIUM, shootingDate);
    }

    public Scene(String sceneId, String sceneName, String productionId, LocalDate shootingDate,
                 LocalTime startTime, LocalTime endTime, String locationId,
                 PriorityLevel priority, LocalDate deadline) {
        this.sceneId = sceneId;
        this.sceneName = sceneName;
        this.productionId = productionId;
        this.shootingDate = shootingDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.locationId = locationId;
        this.requiredEquipmentIds = new ArrayList<>();
        this.status = SceneStatus.SCHEDULED;
        this.priority = (priority != null) ? priority : PriorityLevel.MEDIUM;
        this.deadline = (deadline != null) ? deadline : shootingDate;
    }

    public String getSceneId() {
        return sceneId;
    }

    public void setSceneId(String sceneId) {
        this.sceneId = sceneId;
    }

    public String getSceneName() {
        return sceneName;
    }

    public void setSceneName(String sceneName) {
        this.sceneName = sceneName;
    }

    public String getProductionId() {
        return productionId;
    }

    public void setProductionId(String productionId) {
        this.productionId = productionId;
    }

    public LocalDate getShootingDate() {
        return shootingDate;
    }

    public void setShootingDate(LocalDate shootingDate) {
        this.shootingDate = shootingDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public String getLocationId() {
        return locationId;
    }

    public void setLocationId(String locationId) {
        this.locationId = locationId;
    }

    public List<String> getRequiredEquipmentIds() {
        return requiredEquipmentIds;
    }

    public void setRequiredEquipmentIds(List<String> requiredEquipmentIds) {
        this.requiredEquipmentIds = (requiredEquipmentIds != null) ? requiredEquipmentIds : new ArrayList<>();
    }

    public void addEquipment(String equipmentId) {
        if (equipmentId != null && !this.requiredEquipmentIds.contains(equipmentId)) {
            this.requiredEquipmentIds.add(equipmentId);
        }
    }

    public SceneStatus getStatus() {
        return status;
    }

    public void setStatus(SceneStatus status) {
        this.status = status;
    }

    public PriorityLevel getPriority() {
        return (priority != null) ? priority : PriorityLevel.MEDIUM;
    }

    public void setPriority(PriorityLevel priority) {
        this.priority = (priority != null) ? priority : PriorityLevel.MEDIUM;
    }

    public LocalDate getDeadline() {
        return (deadline != null) ? deadline : shootingDate;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = (deadline != null) ? deadline : shootingDate;
    }

    /**
     * A scene is considered delayed if it is not yet completed/cancelled and its shooting date or deadline has passed.
     */
    public boolean isDelayed() {
        if (status == SceneStatus.COMPLETED || status == SceneStatus.CANCELLED) {
            return false;
        }
        LocalDate today = LocalDate.now();
        return (shootingDate != null && shootingDate.isBefore(today))
                || (deadline != null && deadline.isBefore(today));
    }

    @Override
    public int compareTo(Scene other) {
        if (other == null) return 1;
        int dateCmp = this.shootingDate.compareTo(other.shootingDate);
        if (dateCmp != 0) {
            return dateCmp;
        }
        return this.startTime.compareTo(other.startTime);
    }

    @Override
    public String toString() {
        return String.format("ID: %-8s | Scene: %-22s | Movie: %-8s | Date: %s (%s-%s) | Priority: %-6s | Status: %s",
                sceneId, sceneName, productionId, shootingDate, startTime, endTime, getPriority(), status);
    }
}
