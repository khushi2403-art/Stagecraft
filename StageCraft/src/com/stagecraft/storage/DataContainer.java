package com.stagecraft.storage;

import com.stagecraft.model.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Data container aggregating all persistent entities in the StageCraft system.
 * Serialized to disk as a fallback when MySQL is unavailable.
 */
public class DataContainer implements Serializable {
    private static final long serialVersionUID = 3L;

    private Map<String, Production> productions;
    private Map<String, Actor> actors;
    private Map<String, CrewMember> crewMembers;
    private Map<String, Location> locations;
    private Map<String, Equipment> equipment;
    private Map<String, Scene> scenes;
    private List<Expense> expenses;
    private Map<String, CrewTask> crewTasks;
    private List<MaintenanceRecord> maintenanceRecords;
    private Map<String, AuditionCandidate> auditions;
    private Map<String, User> users;

    public DataContainer() {
        this.productions = new HashMap<>();
        this.actors = new HashMap<>();
        this.crewMembers = new HashMap<>();
        this.locations = new HashMap<>();
        this.equipment = new HashMap<>();
        this.scenes = new HashMap<>();
        this.expenses = new ArrayList<>();
        this.crewTasks = new HashMap<>();
        this.maintenanceRecords = new ArrayList<>();
        this.auditions = new HashMap<>();
        this.users = new HashMap<>();
    }

    public Map<String, Production> getProductions() {
        if (productions == null) productions = new HashMap<>();
        return productions;
    }

    public void setProductions(Map<String, Production> productions) {
        this.productions = productions;
    }

    public Map<String, Actor> getActors() {
        if (actors == null) actors = new HashMap<>();
        return actors;
    }

    public void setActors(Map<String, Actor> actors) {
        this.actors = actors;
    }

    public Map<String, CrewMember> getCrewMembers() {
        if (crewMembers == null) crewMembers = new HashMap<>();
        return crewMembers;
    }

    public void setCrewMembers(Map<String, CrewMember> crewMembers) {
        this.crewMembers = crewMembers;
    }

    public Map<String, Location> getLocations() {
        if (locations == null) locations = new HashMap<>();
        return locations;
    }

    public void setLocations(Map<String, Location> locations) {
        this.locations = locations;
    }

    public Map<String, Equipment> getEquipment() {
        if (equipment == null) equipment = new HashMap<>();
        return equipment;
    }

    public void setEquipment(Map<String, Equipment> equipment) {
        this.equipment = equipment;
    }

    public Map<String, Scene> getScenes() {
        if (scenes == null) scenes = new HashMap<>();
        return scenes;
    }

    public void setScenes(Map<String, Scene> scenes) {
        this.scenes = scenes;
    }

    public List<Expense> getExpenses() {
        if (expenses == null) expenses = new ArrayList<>();
        return expenses;
    }

    public void setExpenses(List<Expense> expenses) {
        this.expenses = expenses;
    }

    public Map<String, CrewTask> getCrewTasks() {
        if (crewTasks == null) crewTasks = new HashMap<>();
        return crewTasks;
    }

    public void setCrewTasks(Map<String, CrewTask> crewTasks) {
        this.crewTasks = crewTasks;
    }

    public List<MaintenanceRecord> getMaintenanceRecords() {
        if (maintenanceRecords == null) maintenanceRecords = new ArrayList<>();
        return maintenanceRecords;
    }

    public void setMaintenanceRecords(List<MaintenanceRecord> maintenanceRecords) {
        this.maintenanceRecords = maintenanceRecords;
    }

    public Map<String, AuditionCandidate> getAuditions() {
        if (auditions == null) auditions = new HashMap<>();
        return auditions;
    }

    public void setAuditions(Map<String, AuditionCandidate> auditions) {
        this.auditions = auditions;
    }

    public Map<String, User> getUsers() {
        if (users == null) users = new HashMap<>();
        return users;
    }

    public void setUsers(Map<String, User> users) {
        this.users = users;
    }
}
