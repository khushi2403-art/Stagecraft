package com.stagecraft.service;

import com.stagecraft.model.AuditionCandidate;
import com.stagecraft.model.AuditionStatus;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service managing actor audition registrations, scoring, feedback,
 * shortlisting, accept/reject decisions, and promotion to the main cast.
 */
public class AuditionService {
    private final Map<String, AuditionCandidate> auditionMap;

    public AuditionService(Map<String, AuditionCandidate> auditionMap) {
        this.auditionMap = auditionMap;
    }

    public void registerCandidate(String auditionId, String name, String contact,
                                  String productionId, String characterRole) {
        if (auditionMap.containsKey(auditionId)) {
            throw new IllegalArgumentException("Audition ID '" + auditionId + "' already exists.");
        }
        AuditionCandidate candidate = new AuditionCandidate(auditionId, name, contact, productionId, characterRole);
        auditionMap.put(auditionId, candidate);
    }

    public void recordScoreAndFeedback(String auditionId, double score, String feedback) {
        AuditionCandidate c = auditionMap.get(auditionId);
        if (c == null) {
            throw new IllegalArgumentException("Audition ID '" + auditionId + "' not found.");
        }
        c.setAuditionScore(score);
        c.setFeedback(feedback);
    }

    public boolean updateStatus(String auditionId, AuditionStatus status) {
        AuditionCandidate c = auditionMap.get(auditionId);
        if (c == null) {
            return false;
        }
        c.setStatus(status);
        return true;
    }

    public AuditionCandidate getCandidateById(String auditionId) {
        return auditionMap.get(auditionId);
    }

    public List<AuditionCandidate> getAllCandidates() {
        return auditionMap.values().stream()
                .sorted(Comparator.comparingDouble(AuditionCandidate::getAuditionScore).reversed())
                .collect(Collectors.toList());
    }

    public List<AuditionCandidate> getShortlistedRanked(String productionId) {
        return auditionMap.values().stream()
                .filter(c -> c.getStatus() == AuditionStatus.SHORTLISTED || c.getStatus() == AuditionStatus.ACCEPTED)
                .filter(c -> productionId == null || productionId.trim().isEmpty()
                        || productionId.equalsIgnoreCase(c.getProductionId()))
                .sorted(Comparator.comparingDouble(AuditionCandidate::getAuditionScore).reversed())
                .collect(Collectors.toList());
    }

    public void promoteAcceptedCandidateToActor(String auditionId, String actorId,
                                                double compensation, CastService castService) {
        AuditionCandidate c = auditionMap.get(auditionId);
        if (c == null) {
            throw new IllegalArgumentException("Audition ID '" + auditionId + "' not found.");
        }
        if (c.getStatus() != AuditionStatus.ACCEPTED) {
            throw new IllegalStateException("Only ACCEPTED candidates can be promoted to Cast.");
        }
        castService.registerActor(actorId, c.getCandidateName(), c.getContactInfo(),
                compensation, c.getCharacterRole(), c.getProductionId());
    }

    public boolean deleteCandidate(String auditionId) {
        return auditionMap.remove(auditionId) != null;
    }
}
