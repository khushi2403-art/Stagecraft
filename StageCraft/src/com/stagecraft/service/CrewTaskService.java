package com.stagecraft.service;

import com.stagecraft.model.CrewMember;
import com.stagecraft.model.CrewTask;
import com.stagecraft.model.PriorityLevel;
import com.stagecraft.model.TaskStatus;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service managing crew task creation, assignment, status tracking,
 * priority sorting, and overdue task detection using Java Streams.
 */
public class CrewTaskService {
    private final Map<String, CrewTask> taskMap;
    private final Map<String, CrewMember> crewMap;

    public CrewTaskService(Map<String, CrewTask> taskMap, Map<String, CrewMember> crewMap) {
        this.taskMap = taskMap;
        this.crewMap = crewMap;
    }

    public void createAndAssignTask(String taskId, String title, String description,
                                    String assignedCrewId, String productionId,
                                    PriorityLevel priority, LocalDate deadline) {
        if (taskMap.containsKey(taskId)) {
            throw new IllegalArgumentException("Task ID '" + taskId + "' already exists.");
        }
        if (assignedCrewId == null || !crewMap.containsKey(assignedCrewId)) {
            throw new IllegalArgumentException("Crew Member ID '" + assignedCrewId + "' does not exist.");
        }
        CrewTask task = new CrewTask(taskId, title, description, assignedCrewId, productionId, priority, deadline);
        taskMap.put(taskId, task);
    }

    public boolean updateTaskStatus(String taskId, TaskStatus newStatus) {
        CrewTask task = taskMap.get(taskId);
        if (task == null) {
            return false;
        }
        task.setStatus(newStatus);
        return true;
    }

    public CrewTask getTaskById(String taskId) {
        return taskMap.get(taskId);
    }

    public List<CrewTask> getAllTasksSortedByPriority() {
        return taskMap.values().stream()
                .sorted(Comparator
                        .comparingInt((CrewTask t) -> t.getPriority().getWeight())
                        .thenComparing(CrewTask::getDeadline, Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
    }

    public List<CrewTask> getTasksByCrewMember(String crewId) {
        if (crewId == null) return new ArrayList<>();
        return taskMap.values().stream()
                .filter(t -> crewId.equalsIgnoreCase(t.getAssignedCrewId()))
                .sorted(Comparator
                        .comparingInt((CrewTask t) -> t.getPriority().getWeight())
                        .thenComparing(CrewTask::getDeadline, Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
    }

    public List<CrewTask> getOverdueTasks() {
        return taskMap.values().stream()
                .filter(CrewTask::isOverdue)
                .sorted(Comparator.comparing(CrewTask::getDeadline))
                .collect(Collectors.toList());
    }

    public List<CrewTask> getTasksByStatus(TaskStatus status) {
        if (status == null) return new ArrayList<>();
        return taskMap.values().stream()
                .filter(t -> t.getStatus() == status)
                .sorted(Comparator
                        .comparingInt((CrewTask t) -> t.getPriority().getWeight())
                        .thenComparing(CrewTask::getDeadline, Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
    }

    public boolean deleteTask(String taskId) {
        return taskMap.remove(taskId) != null;
    }
}
