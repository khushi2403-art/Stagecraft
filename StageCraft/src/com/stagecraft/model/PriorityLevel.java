package com.stagecraft.model;

/**
 * Priority classification shared by crew tasks and shooting scenes.
 * Lower weight indicates higher urgency for PriorityQueue and Comparator sorting.
 */
public enum PriorityLevel {
    HIGH(1),
    MEDIUM(2),
    LOW(3);

    private final int weight;

    PriorityLevel(int weight) {
        this.weight = weight;
    }

    public int getWeight() {
        return weight;
    }
}
