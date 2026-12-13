package com.stagecraft.service;

import com.stagecraft.exception.EquipmentUnavailableException;
import com.stagecraft.model.Equipment;
import com.stagecraft.model.EquipmentCondition;
import com.stagecraft.model.MaintenanceRecord;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service managing production equipment inventory, checkouts, returns,
 * and maintenance/repair lifecycle tracking.
 */
public class EquipmentService {
    private final Map<String, Equipment> equipmentMap;
    private final List<MaintenanceRecord> maintenanceRecords;

    public EquipmentService(Map<String, Equipment> equipmentMap) {
        this(equipmentMap, new ArrayList<>());
    }

    public EquipmentService(Map<String, Equipment> equipmentMap, List<MaintenanceRecord> maintenanceRecords) {
        this.equipmentMap = equipmentMap;
        this.maintenanceRecords = (maintenanceRecords != null) ? maintenanceRecords : new ArrayList<>();
    }

    public void registerEquipment(String id, String name, String category, double rate) {
        if (equipmentMap.containsKey(id)) {
            throw new IllegalArgumentException("Equipment ID '" + id + "' already exists.");
        }
        Equipment eq = new Equipment(id, name, category, rate);
        equipmentMap.put(id, eq);
    }

    public Equipment getEquipmentById(String id) {
        return equipmentMap.get(id);
    }

    public List<Equipment> getAllEquipment() {
        return new ArrayList<>(equipmentMap.values());
    }

    public List<Equipment> getAvailableEquipment() {
        return equipmentMap.values().stream()
                .filter(Equipment::isAvailableForAllocation)
                .collect(Collectors.toList());
    }

    public List<Equipment> getEquipmentByCategory(String category) {
        if (category == null) return new ArrayList<>();
        return equipmentMap.values().stream()
                .filter(eq -> category.equalsIgnoreCase(eq.getCategory()))
                .collect(Collectors.toList());
    }

    public void allocateEquipment(String id) throws EquipmentUnavailableException {
        Equipment eq = equipmentMap.get(id);
        if (eq == null) {
            throw new EquipmentUnavailableException("Equipment ID '" + id + "' does not exist.");
        }
        if (eq.isDamaged()) {
            throw new EquipmentUnavailableException("Equipment '" + eq.getName() + "' (" + id + ") is DAMAGED and cannot be allocated.");
        }
        if (eq.isUnderMaintenance()) {
            throw new EquipmentUnavailableException("Equipment '" + eq.getName() + "' (" + id + ") is currently UNDER MAINTENANCE and cannot be allocated.");
        }
        if (eq.isBooked()) {
            throw new EquipmentUnavailableException("Equipment '" + eq.getName() + "' (" + id + ") is already booked.");
        }
        eq.book();
    }

    public void releaseEquipment(String id) {
        Equipment eq = equipmentMap.get(id);
        if (eq != null) {
            eq.release();
        }
    }

    public void markUnderMaintenance(String recordId, String equipmentId, LocalDate maintenanceDate,
                                     double repairCost, String description, LocalDate nextDueDate)
            throws EquipmentUnavailableException {
        Equipment eq = equipmentMap.get(equipmentId);
        if (eq == null) {
            throw new EquipmentUnavailableException("Equipment ID '" + equipmentId + "' does not exist.");
        }
        for (MaintenanceRecord mr : maintenanceRecords) {
            if (mr.getRecordId().equalsIgnoreCase(recordId)) {
                throw new IllegalArgumentException("Maintenance Record ID '" + recordId + "' already exists.");
            }
        }
        eq.setCondition(EquipmentCondition.UNDER_MAINTENANCE);
        if (nextDueDate != null) {
            eq.setNextMaintenanceDueDate(nextDueDate);
        }
        maintenanceRecords.add(new MaintenanceRecord(recordId, equipmentId, maintenanceDate, repairCost, description));
    }

    public void markDamaged(String equipmentId) throws EquipmentUnavailableException {
        Equipment eq = equipmentMap.get(equipmentId);
        if (eq == null) {
            throw new EquipmentUnavailableException("Equipment ID '" + equipmentId + "' does not exist.");
        }
        eq.setCondition(EquipmentCondition.DAMAGED);
    }

    public void completeMaintenance(String equipmentId, LocalDate nextDueDate) throws EquipmentUnavailableException {
        Equipment eq = equipmentMap.get(equipmentId);
        if (eq == null) {
            throw new EquipmentUnavailableException("Equipment ID '" + equipmentId + "' does not exist.");
        }
        eq.setCondition(EquipmentCondition.OPERATIONAL);
        if (nextDueDate != null) {
            eq.setNextMaintenanceDueDate(nextDueDate);
        }
    }

    public List<MaintenanceRecord> getMaintenanceHistory(String equipmentId) {
        return maintenanceRecords.stream()
                .filter(r -> equipmentId == null || equipmentId.trim().isEmpty()
                        || equipmentId.equalsIgnoreCase(r.getEquipmentId()))
                .sorted(Comparator.comparing(MaintenanceRecord::getMaintenanceDate).reversed())
                .collect(Collectors.toList());
    }

    public double getTotalRepairCost(String equipmentId) {
        return maintenanceRecords.stream()
                .filter(r -> equipmentId == null || equipmentId.trim().isEmpty()
                        || equipmentId.equalsIgnoreCase(r.getEquipmentId()))
                .mapToDouble(MaintenanceRecord::getRepairCost)
                .sum();
    }

    public List<Equipment> getEquipmentDueForMaintenance(int withinDays) {
        LocalDate cutoff = LocalDate.now().plusDays(Math.max(0, withinDays));
        return equipmentMap.values().stream()
                .filter(eq -> eq.getCondition() != EquipmentCondition.OPERATIONAL
                        || (eq.getNextMaintenanceDueDate() != null && !eq.getNextMaintenanceDueDate().isAfter(cutoff)))
                .sorted(Comparator.comparing(
                        Equipment::getNextMaintenanceDueDate,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
    }

    public boolean updateEquipment(String id, String name, String category, double rate) {
        Equipment eq = equipmentMap.get(id);
        if (eq == null) {
            return false;
        }
        if (name != null && !name.trim().isEmpty()) {
            eq.setName(name.trim());
        }
        if (category != null && !category.trim().isEmpty()) {
            eq.setCategory(category.trim());
        }
        if (rate >= 0) {
            eq.setDailyRate(rate);
        }
        return true;
    }

    public boolean deleteEquipment(String id) {
        return equipmentMap.remove(id) != null;
    }
}
