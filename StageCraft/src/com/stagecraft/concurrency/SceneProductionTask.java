package com.stagecraft.concurrency;

import com.stagecraft.exception.EquipmentUnavailableException;
import com.stagecraft.exception.SchedulingConflictException;
import com.stagecraft.model.Scene;
import com.stagecraft.model.SceneStatus;

/**
 * Task executing scene production in a dedicated thread.
 * Simulates resource verification, active shooting with controlled sleep,
 * and deterministic status progression.
 */
public class SceneProductionTask implements Runnable {
    private final Scene scene;
    private final ResourceManager resourceManager;
    private final long filmingDurationMs;
    private boolean successful;
    private String failureReason;

    public SceneProductionTask(Scene scene, ResourceManager resourceManager, long filmingDurationMs) {
        this.scene = scene;
        this.resourceManager = resourceManager;
        this.filmingDurationMs = filmingDurationMs;
        this.successful = false;
        this.failureReason = "";
    }

    @Override
    public void run() {
        String threadName = Thread.currentThread().getName();
        System.out.printf("[%s] >>> Setting up Scene %s ('%s')...\n",
                threadName, scene.getSceneId(), scene.getSceneName());

        boolean acquired = false;
        try {
            // Attempt synchronized resource acquisition
            acquired = resourceManager.acquireResources(
                    scene.getSceneId(),
                    scene.getLocationId(),
                    scene.getRequiredEquipmentIds()
            );

            if (acquired) {
                scene.setStatus(SceneStatus.IN_PROGRESS);
                System.out.printf("[%s] [SUCCESS] All resources locked for Scene %s. Rolling cameras now!\n",
                        threadName, scene.getSceneId());

                // Simulate filming activity
                Thread.sleep(filmingDurationMs);

                scene.setStatus(SceneStatus.COMPLETED);
                this.successful = true;
                System.out.printf("[%s] [WRAPPED] Scene %s finished shooting successfully! Marking as COMPLETED.\n",
                        threadName, scene.getSceneId());
            }
        } catch (EquipmentUnavailableException | SchedulingConflictException ex) {
            this.successful = false;
            this.failureReason = ex.getMessage();
            System.err.printf("[%s] [BLOCKED] Scene %s production halted: %s\n",
                    threadName, scene.getSceneId(), ex.getMessage());
        } catch (InterruptedException ex) {
            this.successful = false;
            this.failureReason = "Filming was interrupted: " + ex.getMessage();
            System.err.printf("[%s] [INTERRUPTED] Scene %s interrupted!\n",
                    threadName, scene.getSceneId());
            Thread.currentThread().interrupt();
        } finally {
            if (acquired) {
                resourceManager.releaseResources(
                        scene.getSceneId(),
                        scene.getLocationId(),
                        scene.getRequiredEquipmentIds()
                );
                System.out.printf("[%s] [RELEASED] Resources for Scene %s returned to inventory pool.\n",
                        threadName, scene.getSceneId());
            }
        }
    }

    public Scene getScene() {
        return scene;
    }

    public boolean isSuccessful() {
        return successful;
    }

    public String getFailureReason() {
        return failureReason;
    }
}

