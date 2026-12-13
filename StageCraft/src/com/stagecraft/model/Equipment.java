package com.stagecraft.model;

import com.stagecraft.interfaces.Bookable;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * Represents physical gear utilized during film production (e.g. camera, lights, microphones).
 * Implements Bookable and tracks operational condition and maintenance schedules.
 */
public class Equipment implements Bookable, Serializable {
    private static final long serialVersionUID = 2L;

    private String equipmentId;
    private String name;
    private String category;
    private double dailyRate;
    private boolean booked;
    private EquipmentCondition condition;
    private LocalDate nextMaintenanceDueDate;

    public Equipment(String equipmentId, String name, String category, double dailyRate) {
        this.equipmentId = equipmentId;
        this.name = name;
        this.category = category;
        this.dailyRate = Math.max(0, dailyRate);
        this.booked = false;
        this.condition = EquipmentCondition.OPERATIONAL;
        this.nextMaintenanceDueDate = null;
    }

    public String getEquipmentId() {
        return equipmentId;
    }

    public void setEquipmentId(String equipmentId) {
        this.equipmentId = equipmentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getDailyRate() {
        return dailyRate;
    }

    public void setDailyRate(double dailyRate) {
        this.dailyRate = Math.max(0, dailyRate);
    }

    public EquipmentCondition getCondition() {
        return (condition != null) ? condition : EquipmentCondition.OPERATIONAL;
    }

    public void setCondition(EquipmentCondition condition) {
        this.condition = (condition != null) ? condition : EquipmentCondition.OPERATIONAL;
        if (this.condition != EquipmentCondition.OPERATIONAL) {
            this.booked = false;
        }
    }

    public LocalDate getNextMaintenanceDueDate() {
        return nextMaintenanceDueDate;
    }

    public void setNextMaintenanceDueDate(LocalDate nextMaintenanceDueDate) {
        this.nextMaintenanceDueDate = nextMaintenanceDueDate;
    }

    public boolean isUnderMaintenance() {
        return getCondition() == EquipmentCondition.UNDER_MAINTENANCE;
    }

    public boolean isDamaged() {
        return getCondition() == EquipmentCondition.DAMAGED;
    }

    public boolean isAvailableForAllocation() {
        return !booked && getCondition() == EquipmentCondition.OPERATIONAL;
    }

    @Override
    public boolean isBooked() {
        return booked;
    }

    @Override
    public void book() {
        this.booked = true;
    }

    @Override
    public void release() {
        this.booked = false;
    }

    @Override
    public String getIdentifier() {
        return this.equipmentId;
    }

    @Override
    public String toString() {
        return String.format("ID: %-8s | Name: %-30s | Category: %-12s | Rate: Rs. %,10.2f | Booked: %-5s | Condition: %s",
                equipmentId, name, category, dailyRate, (booked ? "YES" : "NO"), getCondition());
    }
}
