package com.bigbang_tournaments.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class TournamentBracket {
    private long seed;
    private int slotCount;
    private List<UUID> seededParticipants = new ArrayList<>();
    private Map<String, TournamentBracketMatch> matches = new LinkedHashMap<>();
    private Map<UUID, Integer> losses = new LinkedHashMap<>();
    private String grandFinalMatchId;
    private String resetFinalMatchId;
    private UUID championUuid;
    private UUID runnerUpUuid;
    private boolean finished;

    public TournamentBracket() {
    }

    public long getSeed() { return seed; }
    public void setSeed(long seed) { this.seed = seed; }
    public int getSlotCount() { return slotCount; }
    public void setSlotCount(int slotCount) { this.slotCount = slotCount; }
    public List<UUID> getSeededParticipants() { return seededParticipants; }
    public void setSeededParticipants(List<UUID> seededParticipants) { this.seededParticipants = seededParticipants; }
    public Map<String, TournamentBracketMatch> getMatches() { return matches; }
    public void setMatches(Map<String, TournamentBracketMatch> matches) { this.matches = matches; }
    public Map<UUID, Integer> getLosses() { return losses; }
    public void setLosses(Map<UUID, Integer> losses) { this.losses = losses; }
    public String getGrandFinalMatchId() { return grandFinalMatchId; }
    public void setGrandFinalMatchId(String grandFinalMatchId) { this.grandFinalMatchId = grandFinalMatchId; }
    public String getResetFinalMatchId() { return resetFinalMatchId; }
    public void setResetFinalMatchId(String resetFinalMatchId) { this.resetFinalMatchId = resetFinalMatchId; }
    public UUID getChampionUuid() { return championUuid; }
    public void setChampionUuid(UUID championUuid) { this.championUuid = championUuid; }
    public UUID getRunnerUpUuid() { return runnerUpUuid; }
    public void setRunnerUpUuid(UUID runnerUpUuid) { this.runnerUpUuid = runnerUpUuid; }
    public boolean isFinished() { return finished; }
    public void setFinished(boolean finished) { this.finished = finished; }

    public TournamentBracketMatch getMatch(String matchId) {
        return matches == null ? null : matches.get(matchId);
    }

    public List<TournamentBracketMatch> availableMatches() {
        List<TournamentBracketMatch> available = new ArrayList<>();
        if (matches == null) return available;
        for (TournamentBracketMatch match : matches.values()) {
            if (match.getStatus() == TournamentMatchStatus.READY) available.add(match);
        }
        return available;
    }
}
