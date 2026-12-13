package com.stagecraft.service;

import com.stagecraft.model.CrewMember;
import java.util.*;

/**
 * Service managing production crew personnel, departments, and responsibilities.
 * Demonstrates runtime polymorphism when invoking getResponsibilities() on CrewMember references.
 */
public class CrewService {
    private final Map<String, CrewMember> crewMap;

    public CrewService(Map<String, CrewMember> crewMap) {
        this.crewMap = crewMap;
    }

    public void registerCrewMember(CrewMember crewMember) {
        if (crewMember == null) {
            throw new IllegalArgumentException("Crew member cannot be null.");
        }
        if (crewMap.containsKey(crewMember.getMemberId())) {
            throw new IllegalArgumentException("Crew Member ID '" + crewMember.getMemberId() + "' already exists.");
        }
        crewMap.put(crewMember.getMemberId(), crewMember);
    }

    public CrewMember getCrewMemberById(String id) {
        return crewMap.get(id);
    }

    public List<CrewMember> getAllCrewMembers() {
        return new ArrayList<>(crewMap.values());
    }

    public List<CrewMember> getCrewMembersByDepartment(String department) {
        List<CrewMember> list = new ArrayList<>();
        if (department == null) return list;

        for (CrewMember cm : crewMap.values()) {
            if (department.equalsIgnoreCase(cm.getDepartment())) {
                list.add(cm);
            }
        }
        return list;
    }

    public boolean updateCrewMember(String id, String name, String contact, double compensation, String department) {
        CrewMember cm = crewMap.get(id);
        if (cm == null) {
            return false;
        }
        if (name != null && !name.trim().isEmpty()) {
            cm.setName(name.trim());
        }
        if (contact != null && !contact.trim().isEmpty()) {
            cm.setContactInfo(contact.trim());
        }
        if (compensation >= 0) {
            cm.setBaseCompensation(compensation);
        }
        if (department != null && !department.trim().isEmpty()) {
            cm.setDepartment(department.trim());
        }
        return true;
    }

    public boolean deleteCrewMember(String id) {
        return crewMap.remove(id) != null;
    }
}

