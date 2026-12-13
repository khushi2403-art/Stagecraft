package com.stagecraft.service;

import com.stagecraft.model.Actor;
import java.util.*;

/**
 * Service managing actors, casting assignments, and character roles.
 */
public class CastService {
    private final Map<String, Actor> actorMap;

    public CastService(Map<String, Actor> actorMap) {
        this.actorMap = actorMap;
    }

    public void registerActor(String id, String name, String contact, double compensation,
                              String character, String productionId) {
        if (actorMap.containsKey(id)) {
            throw new IllegalArgumentException("Actor ID '" + id + "' already exists.");
        }
        Actor actor = new Actor(id, name, contact, compensation, character, productionId);
        actorMap.put(id, actor);
    }

    public Actor getActorById(String id) {
        return actorMap.get(id);
    }

    public List<Actor> getAllActors() {
        return new ArrayList<>(actorMap.values());
    }

    public List<Actor> getActorsByProduction(String productionId) {
        List<Actor> cast = new ArrayList<>();
        if (productionId == null) return cast;

        for (Actor a : actorMap.values()) {
            if (productionId.equalsIgnoreCase(a.getAssignedProductionId())) {
                cast.add(a);
            }
        }
        return cast;
    }

    public boolean assignActorToProduction(String actorId, String productionId, String characterName) {
        Actor a = actorMap.get(actorId);
        if (a != null) {
            a.setAssignedProductionId(productionId);
            if (characterName != null && !characterName.trim().isEmpty()) {
                a.setCharacterName(characterName);
            }
            return true;
        }
        return false;
    }

    public boolean removeActorFromProduction(String actorId) {
        Actor a = actorMap.get(actorId);
        if (a != null) {
            a.setAssignedProductionId(null);
            return true;
        }
        return false;
    }

    public boolean deleteActor(String actorId) {
        return actorMap.remove(actorId) != null;
    }
}

