package com.stagecraft.concurrency;

import com.stagecraft.model.Equipment;
import com.stagecraft.model.Location;
import com.stagecraft.model.Scene;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Manages multithreaded simulation of simultaneous film shoots.
 * Demonstrates thread creation, start(), join(), synchronization,
 * and deterministic evaluation of race condition prevention.
 */
public class ProductionSimulator {
    private final Map<String, Location> locationInventory;
    private final Map<String, Equipment> equipmentInventory;

    public ProductionSimulator(Map<String, Location> locationInventory, Map<String, Equipment> equipmentInventory) {
        this.locationInventory = locationInventory;
        this.equipmentInventory = equipmentInventory;
    }

    /**
     * Executes a concurrent simulation of the specified scenes.
     * Each scene runs in its own dedicated thread.
     *
     * @param scenes list of scenes to produce concurrently
     * @param durationMs filming delay per scene in milliseconds
     */
    public void runSimulation(List<Scene> scenes, long durationMs) {
        if (scenes == null || scenes.isEmpty()) {
            System.out.println(">> [Simulator] No scenes provided for simulation.");
            return;
        }

        System.out.println("\n=======================================================");
        System.out.println("   STARTING MULTITHREADED PRODUCTION SIMULATION");
        System.out.println("   Concurrent Scenes: " + scenes.size() + " | Delay/Scene: " + durationMs + "ms");
        System.out.println("=======================================================");

        ResourceManager resourceManager = new ResourceManager(locationInventory, equipmentInventory);
        List<Thread> activeThreads = new ArrayList<>();
        List<SceneProductionTask> tasks = new ArrayList<>();

        // Create and start worker threads
        int index = 1;
        for (Scene scene : scenes) {
            SceneProductionTask task = new SceneProductionTask(scene, resourceManager, durationMs);
            tasks.add(task);

            Thread thread = new Thread(task, "StageCraft-ShootThread-" + index);
            activeThreads.add(thread);
            System.out.println(">> Spawning thread: " + thread.getName() + " for Scene [" + scene.getSceneId() + "]");
            thread.start();
            index++;
        }

        // Wait for all threads to finish using join()
        System.out.println("\n>> Waiting for all production units to wrap (calling thread.join())...");
        for (Thread thread : activeThreads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                System.err.println("Main coordinator interrupted while waiting for thread: " + thread.getName());
                Thread.currentThread().interrupt();
            }
        }

        // Display consolidated simulation outcome
        System.out.println("\n=======================================================");
        System.out.println("             SIMULATION RESULTS SUMMARY");
        System.out.println("=======================================================");
        int successful = 0;
        int failed = 0;
        for (SceneProductionTask task : tasks) {
            Scene s = task.getScene();
            if (task.isSuccessful()) {
                successful++;
                System.out.printf("[SUCCESS] Scene %-8s '%-20s' -> Status: %s\n",
                        s.getSceneId(), s.getSceneName(), s.getStatus());
            } else {
                failed++;
                System.out.printf("[BLOCKED] Scene %-8s '%-20s' -> Error: %s\n",
                        s.getSceneId(), s.getSceneName(), task.getFailureReason());
            }
        }
        System.out.println("-------------------------------------------------------");
        System.out.printf("Total Units: %d | Successful Shoots: %d | Conflicted/Halted: %d\n",
                tasks.size(), successful, failed);
        System.out.println("=======================================================\n");
    }

    /**
     * Specifically demonstrates an intentional race condition where two scenes
     * compete for the exact same critical piece of camera equipment.
     */
    public void runConflictDemonstration(String conflictingEquipmentId) {
        System.out.println("\n=======================================================");
        System.out.println("   RACE CONDITION & SYNCHRONIZATION DEMO");
        System.out.println("   Target Shared Resource: Equipment ID [" + conflictingEquipmentId + "]");
        System.out.println("=======================================================");

        // Construct two competing scenes targeting the same equipment concurrently
        Scene sceneA = new Scene("DEMO-01", "Sea Link High-Speed Chase", "PRD-101",
                LocalDate.now(), LocalTime.of(10, 0), LocalTime.of(12, 0), "LOC-01");
        sceneA.addEquipment(conflictingEquipmentId);

        Scene sceneB = new Scene("DEMO-02", "Central Metro Stunt Climax", "PRD-101",
                LocalDate.now(), LocalTime.of(10, 0), LocalTime.of(12, 0), "LOC-02");
        sceneB.addEquipment(conflictingEquipmentId);

        List<Scene> competingScenes = new ArrayList<>();
        competingScenes.add(sceneA);
        competingScenes.add(sceneB);

        System.out.println(">> Scene DEMO-01 and DEMO-02 are both requesting [" + conflictingEquipmentId + "] at the same instant.");
        System.out.println(">> Synchronization in ResourceManager guarantees mutual exclusion.");

        runSimulation(competingScenes, 2000);
    }
}

