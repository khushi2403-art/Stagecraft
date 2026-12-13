package com.stagecraft.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Represents a specific task assigned to a crew member with priority, deadline, and status.
 */
public class CrewTask implements Serializable {
    private static final long serialVersionUID = 1L;

    private String taskId;
    private String title;
    private String description;
    private String assignedCrewId;
    private String productionId;
    private PriorityLevel priority;
    private LocalDate deadline;
    private TaskStatus status;

    public CrewTask(String taskId, String title, String description, String assignedCrewId,
                    String productionId, PriorityLevel priority, LocalDate deadline) {
        this.taskId = taskId;
        this.title = title;
        this.description = description;
        this.assignedCrewId = assignedCrewId;
        this.productionId = productionId;
        this.priority = (priority != null) ? priority : PriorityLevel.MEDIUM;
        this.deadline = deadline;
        this.status = TaskStatus.PENDING;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getAssignedCrewId() {
        return assignedCrewId;
    }

    public void setAssignedCrewId(String assignedCrewId) {
        this.assignedCrewId = assignedCrewId;
    }

    public String getProductionId() {
        return productionId;
    }

    public void setProductionId(String productionId) {
        this.productionId = productionId;
    }

    public PriorityLevel getPriority() {
        return (priority != null) ? priority : PriorityLevel.MEDIUM;
    }

    public void setPriority(PriorityLevel priority) {
        this.priority = (priority != null) ? priority : PriorityLevel.MEDIUM;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }

    public TaskStatus getStatus() {
        return (status != null) ? status : TaskStatus.PENDING;
    }

    public void setStatus(TaskStatus status) {
        this.status = (status != null) ? status : TaskStatus.PENDING;
    }

    public boolean isOverdue() {
        return getStatus() != TaskStatus.COMPLETED
                && deadline != null
                && deadline.isBefore(LocalDate.now());
    }

    @Override
    public String toString() {
        return String.format("ID: %-8s | Title: %-24s | Crew: %-8s | Priority: %-6s | Due: %s | Status: %s%s",
                taskId, title, assignedCrewId, getPriority(), deadline, getStatus(),
                isOverdue() ? " [OVERDUE]" : "");
    }
}
