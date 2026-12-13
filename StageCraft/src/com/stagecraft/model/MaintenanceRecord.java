package com.stagecraft.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Logs a maintenance or repair event for a piece of production equipment.
 */
public class MaintenanceRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private String recordId;
    private String equipmentId;
    private LocalDate maintenanceDate;
    private double repairCost;
    private String description;

    public MaintenanceRecord(String recordId, String equipmentId, LocalDate maintenanceDate,
                             double repairCost, String description) {
        this.recordId = recordId;
        this.equipmentId = equipmentId;
        this.maintenanceDate = (maintenanceDate != null) ? maintenanceDate : LocalDate.now();
        this.repairCost = Math.max(0.0, repairCost);
        this.description = description;
    }

    public String getRecordId() {
        return recordId;
    }

    public void setRecordId(String recordId) {
        this.recordId = recordId;
    }

    public String getEquipmentId() {
        return equipmentId;
    }

    public void setEquipmentId(String equipmentId) {
        this.equipmentId = equipmentId;
    }

    public LocalDate getMaintenanceDate() {
        return maintenanceDate;
    }

    public void setMaintenanceDate(LocalDate maintenanceDate) {
        this.maintenanceDate = maintenanceDate;
    }

    public double getRepairCost() {
        return repairCost;
    }

    public void setRepairCost(double repairCost) {
        this.repairCost = Math.max(0.0, repairCost);
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return String.format("ID: %-8s | Gear: %-8s | Date: %s | Cost: Rs. %,10.2f | Notes: %s",
                recordId, equipmentId, maintenanceDate, repairCost, description);
    }
}
