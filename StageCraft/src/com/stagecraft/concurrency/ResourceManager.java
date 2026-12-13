package com.stagecraft.concurrency;

import com.stagecraft.exception.EquipmentUnavailableException;
import com.stagecraft.exception.SchedulingConflictException;
import com.stagecraft.model.Equipment;
import com.stagecraft.model.Location;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Shared thread-safe resource manager responsible for arbitrating access
 * to cameras, lighting gear, and shooting sets during concurrent scene execution.
 * Prevents race conditions and resource conflicts using synchronization.
 */
public class ResourceManager {
    private final Map<String, Location> locationInventory;
    private final Map<String, Equipment> equipmentInventory;

    // Active allocations mapping resource identifier -> sceneId currently holding it
    private final Map<String, String> activeLocationLocks;
    private final Map<String, String> activeEquipmentLocks;

    public ResourceManager(Map<String, Location> locationInventory, Map<String, Equipment> equipmentInventory) {
        this.locationInventory = locationInventory;
        this.equipmentInventory = equipmentInventory;
        this.activeLocationLocks = new HashMap<>();
        this.activeEquipmentLocks = new HashMap<>();
    }

    /**
     * Synchronously verifies and locks all requested assets for a scene.
     * Either all requested resources are acquired atomically, or none are locked.
     *
     * @param sceneId identifier of the scene requesting resources
     * @param locationId identifier of shooting location
     * @param equipmentIds list of equipment identifiers required
     * @return true if all resources were acquired successfully
     * @throws EquipmentUnavailableException if any piece of gear is currently held
     * @throws SchedulingConflictException if location is currently occupied
     */
    public synchronized boolean acquireResources(String sceneId, String locationId, List<String> equipmentIds)
            throws EquipmentUnavailableException, SchedulingConflictException {

        // 1. Verify Location availability
        if (locationId != null && !locationId.trim().isEmpty()) {
            if (activeLocationLocks.containsKey(locationId)) {
                String holdingScene = activeLocationLocks.get(locationId);
                throw new SchedulingConflictException(
                        "Location [" + locationId + "] is already occupied by Scene [" + holdingScene + "].");
            }
        }

        // 2. Verify all Equipment availability and operational condition
        if (equipmentIds != null) {
            for (String eqId : equipmentIds) {
                Equipment eqCheck = equipmentInventory.get(eqId);
                if (eqCheck != null && (eqCheck.isDamaged() || eqCheck.isUnderMaintenance())) {
                    throw new EquipmentUnavailableException(
                            "Equipment '" + eqCheck.getName() + "' (" + eqId + ") is " + eqCheck.getCondition() + " and cannot be used.");
                }
                if (activeEquipmentLocks.containsKey(eqId)) {
                    String holdingScene = activeEquipmentLocks.get(eqId);
                    Equipment eq = equipmentInventory.get(eqId);
                    String eqName = (eq != null) ? eq.getName() : eqId;
                    throw new EquipmentUnavailableException(
                            "Equipment '" + eqName + "' (" + eqId + ") is already allocated to Scene [" + holdingScene + "].");
                }
            }
        }

        // 3. Atomically acquire all locks
        if (locationId != null && !locationId.trim().isEmpty()) {
            activeLocationLocks.put(locationId, sceneId);
            Location loc = locationInventory.get(locationId);
            if (loc != null) loc.book();
        }

        if (equipmentIds != null) {
            for (String eqId : equipmentIds) {
                activeEquipmentLocks.put(eqId, sceneId);
                Equipment eq = equipmentInventory.get(eqId);
                if (eq != null) eq.book();
            }
        }

        return true;
    }

    /**
     * Releases all locks held by a scene upon wrap or failure.
     *
     * @param sceneId identifier of the scene releasing resources
     * @param locationId identifier of shooting location
     * @param equipmentIds list of equipment identifiers to release
     */
    public synchronized void releaseResources(String sceneId, String locationId, List<String> equipmentIds) {
        if (locationId != null && activeLocationLocks.containsKey(locationId)) {
            if (sceneId.equals(activeLocationLocks.get(locationId))) {
                activeLocationLocks.remove(locationId);
                Location loc = locationInventory.get(locationId);
                if (loc != null) loc.release();
            }
        }

        if (equipmentIds != null) {
            for (String eqId : equipmentIds) {
                if (sceneId.equals(activeEquipmentLocks.get(eqId))) {
                    activeEquipmentLocks.remove(eqId);
                    Equipment eq = equipmentInventory.get(eqId);
                    if (eq != null) eq.release();
                }
            }
        }

        // Wake up any threads waiting for resource release
        notifyAll();
    }

    public synchronized boolean isLocationFree(String locationId) {
        return !activeLocationLocks.containsKey(locationId);
    }

    public synchronized boolean isEquipmentFree(String equipmentId) {
        return !activeEquipmentLocks.containsKey(equipmentId);
    }
}

