package com.bigbang_tournaments.model;

import java.util.UUID;

public class TournamentBracketMatch {
    private String id;
    private String bracket;
    private int round;
    private int order;
    private UUID playerOneUuid;
    private UUID playerTwoUuid;
    private UUID winnerUuid;
    private UUID loserUuid;
    private TournamentMatchStatus status = TournamentMatchStatus.PENDING;
    private String sourceOneMatchId;
    private String sourceTwoMatchId;
    private String winnerNextMatchId;
    private String loserNextMatchId;
    private String resultReason;
    private boolean bye;
    private boolean manualResult;
    private long createdAt = System.currentTimeMillis();
    private long startedAt;
    private long completedAt;

    public TournamentBracketMatch() {
    }

    public TournamentBracketMatch(String id, String bracket, int round, int order) {
        this.id = id;
        this.bracket = bracket;
        this.round = round;
        this.order = order;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getBracket() { return bracket; }
    public void setBracket(String bracket) { this.bracket = bracket; }
    public int getRound() { return round; }
    public void setRound(int round) { this.round = round; }
    public int getOrder() { return order; }
    public void setOrder(int order) { this.order = order; }
    public UUID getPlayerOneUuid() { return playerOneUuid; }
    public void setPlayerOneUuid(UUID playerOneUuid) { this.playerOneUuid = playerOneUuid; }
    public UUID getPlayerTwoUuid() { return playerTwoUuid; }
    public void setPlayerTwoUuid(UUID playerTwoUuid) { this.playerTwoUuid = playerTwoUuid; }
    public UUID getWinnerUuid() { return winnerUuid; }
    public void setWinnerUuid(UUID winnerUuid) { this.winnerUuid = winnerUuid; }
    public UUID getLoserUuid() { return loserUuid; }
    public void setLoserUuid(UUID loserUuid) { this.loserUuid = loserUuid; }
    public TournamentMatchStatus getStatus() { return status; }
    public void setStatus(TournamentMatchStatus status) { this.status = status; }
    public String getSourceOneMatchId() { return sourceOneMatchId; }
    public void setSourceOneMatchId(String sourceOneMatchId) { this.sourceOneMatchId = sourceOneMatchId; }
    public String getSourceTwoMatchId() { return sourceTwoMatchId; }
    public void setSourceTwoMatchId(String sourceTwoMatchId) { this.sourceTwoMatchId = sourceTwoMatchId; }
    public String getWinnerNextMatchId() { return winnerNextMatchId; }
    public void setWinnerNextMatchId(String winnerNextMatchId) { this.winnerNextMatchId = winnerNextMatchId; }
    public String getLoserNextMatchId() { return loserNextMatchId; }
    public void setLoserNextMatchId(String loserNextMatchId) { this.loserNextMatchId = loserNextMatchId; }
    public String getResultReason() { return resultReason; }
    public void setResultReason(String resultReason) { this.resultReason = resultReason; }
    public boolean isBye() { return bye; }
    public void setBye(boolean bye) { this.bye = bye; }
    public boolean isManualResult() { return manualResult; }
    public void setManualResult(boolean manualResult) { this.manualResult = manualResult; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
    public long getStartedAt() { return startedAt; }
    public void setStartedAt(long startedAt) { this.startedAt = startedAt; }
    public long getCompletedAt() { return completedAt; }
    public void setCompletedAt(long completedAt) { this.completedAt = completedAt; }

    public boolean hasBothPlayers() {
        return playerOneUuid != null && playerTwoUuid != null;
    }

    public boolean contains(UUID uuid) {
        return uuid != null && (uuid.equals(playerOneUuid) || uuid.equals(playerTwoUuid));
    }
}
