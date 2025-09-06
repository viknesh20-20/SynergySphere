package com.synergysphere.domain.task;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Task time entry value object for time tracking
 */
public class TaskTimeEntry {
    private final UUID id;
    private final UUID taskId;
    private final UUID userId;
    private String description;
    private BigDecimal hoursSpent;
    private LocalDate dateWorked;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private boolean isBillable;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public TaskTimeEntry(UUID taskId, String description, BigDecimal hoursSpent, UUID userId, boolean isBillable) {
        this.id = UUID.randomUUID();
        this.taskId = taskId;
        this.userId = userId;
        this.description = description;
        this.hoursSpent = hoursSpent;
        this.dateWorked = LocalDate.now();
        this.isBillable = isBillable;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // Constructor with time range
    public TaskTimeEntry(UUID taskId, String description, LocalDateTime startTime, LocalDateTime endTime, 
                        UUID userId, boolean isBillable) {
        this.id = UUID.randomUUID();
        this.taskId = taskId;
        this.userId = userId;
        this.description = description;
        this.startTime = startTime;
        this.endTime = endTime;
        this.hoursSpent = calculateHoursFromTimeRange(startTime, endTime);
        this.dateWorked = startTime.toLocalDate();
        this.isBillable = isBillable;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // Constructor for reconstruction from database
    public TaskTimeEntry(UUID id, UUID taskId, UUID userId, String description, BigDecimal hoursSpent,
                        LocalDate dateWorked, LocalDateTime startTime, LocalDateTime endTime, boolean isBillable,
                        LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.taskId = taskId;
        this.userId = userId;
        this.description = description;
        this.hoursSpent = hoursSpent;
        this.dateWorked = dateWorked;
        this.startTime = startTime;
        this.endTime = endTime;
        this.isBillable = isBillable;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Business methods
    public void updateDescription(String description) {
        this.description = description;
        this.updatedAt = LocalDateTime.now();
    }

    public void updateHours(BigDecimal hoursSpent) {
        if (hoursSpent.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Hours spent cannot be negative");
        }
        this.hoursSpent = hoursSpent;
        this.updatedAt = LocalDateTime.now();
    }

    public void updateTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        if (endTime.isBefore(startTime)) {
            throw new IllegalArgumentException("End time cannot be before start time");
        }
        this.startTime = startTime;
        this.endTime = endTime;
        this.hoursSpent = calculateHoursFromTimeRange(startTime, endTime);
        this.dateWorked = startTime.toLocalDate();
        this.updatedAt = LocalDateTime.now();
    }

    public void updateDateWorked(LocalDate dateWorked) {
        this.dateWorked = dateWorked;
        this.updatedAt = LocalDateTime.now();
    }

    public void setBillable(boolean billable) {
        this.isBillable = billable;
        this.updatedAt = LocalDateTime.now();
    }

    private BigDecimal calculateHoursFromTimeRange(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) {
            return BigDecimal.ZERO;
        }
        
        long minutes = java.time.Duration.between(start, end).toMinutes();
        return BigDecimal.valueOf(minutes).divide(BigDecimal.valueOf(60), 2, BigDecimal.ROUND_HALF_UP);
    }

    // Query methods
    public boolean isLoggedBy(UUID userId) {
        return this.userId.equals(userId);
    }

    public boolean isOnDate(LocalDate date) {
        return dateWorked.equals(date);
    }

    public boolean hasTimeRange() {
        return startTime != null && endTime != null;
    }

    public boolean isValidTimeRange() {
        return hasTimeRange() && !endTime.isBefore(startTime);
    }

    public BigDecimal getHoursAsDecimal() {
        return hoursSpent;
    }

    public double getHoursAsDouble() {
        return hoursSpent.doubleValue();
    }

    public int getHoursAsInt() {
        return hoursSpent.intValue();
    }

    // Getters
    public UUID getId() { return id; }
    public UUID getTaskId() { return taskId; }
    public UUID getUserId() { return userId; }
    public String getDescription() { return description; }
    public BigDecimal getHoursSpent() { return hoursSpent; }
    public LocalDate getDateWorked() { return dateWorked; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public boolean isBillable() { return isBillable; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TaskTimeEntry that = (TaskTimeEntry) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "TaskTimeEntry{" +
                "id=" + id +
                ", taskId=" + taskId +
                ", userId=" + userId +
                ", hoursSpent=" + hoursSpent +
                ", dateWorked=" + dateWorked +
                ", isBillable=" + isBillable +
                '}';
    }
}
