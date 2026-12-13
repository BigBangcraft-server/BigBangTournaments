package com.bigbang_tournaments.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class Tournament {
    private UUID id;
    private String slug;
    private String displayName;
    private int season;
    private String serverId;
    private String modeId;
    private String format = "SINGLES_6V6";
    private String bracketType = "DOUBLE_ELIMINATION";
    private String battleType = "SINGLES";
    private int teamSize = 6;
    private int battleLevel = 50;
    private TournamentStatus status = TournamentStatus.DRAFT;
    private long registrationOpenAt;
    private long registrationCloseAt;
    private long checkInOpenAt;
    private long checkInDeadline;
    private long startsAt;
    private long finishedAt;
    private UUID createdBy;
    private TournamentRuleset rulesetSnapshot;
    private UUID championUuid;
    private UUID runnerUpUuid;
    private long createdAt;
    private long updatedAt;
    private List<UUID> participantUuids = new ArrayList<>();
    private Map<UUID, String> participantNames = new LinkedHashMap<>();
    private TournamentBracket bracket;
    private String calendarEventId;
    private long calendarPublishedAt;
    private UUID rewardSponsorUuid;
    private java.math.BigDecimal rewardAmount;
    private UUID rewardOperationId;
    private transient boolean rewardInFlight;
    private List<UUID> pendingRosterRestores = new ArrayList<>();
    private boolean rewardApplied;
    private long rewardAppliedAt;
    private String rewardReport;
    private String rewardLastError;

    public Tournament() {
    }

    public Tournament(UUID id, String slug, String displayName, int season, String modeId, TournamentRuleset ruleset) {
        this.id = id;
        this.slug = slug;
        this.displayName = displayName;
        this.season = season;
        this.modeId = modeId;
        this.rulesetSnapshot = ruleset == null ? null : ruleset.copy();
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = createdAt;
        this.registrationOpenAt = createdAt;
        this.status = TournamentStatus.REGISTRATION_OPEN;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public int getSeason() { return season; }
    public void setSeason(int season) { this.season = season; }
    public String getServerId() { return serverId; }
    public void setServerId(String serverId) { this.serverId = serverId; }
    public String getModeId() { return modeId; }
    public void setModeId(String modeId) { this.modeId = modeId; }
    public String getFormat() { return format; }
    public void setFormat(String format) { this.format = format; }
    public String getBracketType() { return bracketType; }
    public void setBracketType(String bracketType) { this.bracketType = bracketType; }
    public String getBattleType() { return battleType; }
    public void setBattleType(String battleType) { this.battleType = battleType; }
    public int getTeamSize() { return teamSize; }
    public void setTeamSize(int teamSize) { this.teamSize = teamSize; }
    public int getBattleLevel() { return battleLevel; }
    public void setBattleLevel(int battleLevel) { this.battleLevel = battleLevel; }
    public TournamentStatus getStatus() { return status; }
    public void setStatus(TournamentStatus status) { this.status = status; }
    public long getRegistrationOpenAt() { return registrationOpenAt; }
    public void setRegistrationOpenAt(long value) { this.registrationOpenAt = value; }
    public long getRegistrationCloseAt() { return registrationCloseAt; }
    public void setRegistrationCloseAt(long value) { this.registrationCloseAt = value; }
    public long getCheckInOpenAt() { return checkInOpenAt; }
    public void setCheckInOpenAt(long value) { this.checkInOpenAt = value; }
    public long getCheckInDeadline() { return checkInDeadline; }
    public void setCheckInDeadline(long value) { this.checkInDeadline = value; }
    public long getStartsAt() { return startsAt; }
    public void setStartsAt(long value) { this.startsAt = value; }
    public long getFinishedAt() { return finishedAt; }
    public void setFinishedAt(long value) { this.finishedAt = value; }
    public UUID getCreatedBy() { return createdBy; }
    public void setCreatedBy(UUID value) { this.createdBy = value; }
    public TournamentRuleset getRulesetSnapshot() { return rulesetSnapshot; }
    public void setRulesetSnapshot(TournamentRuleset value) { this.rulesetSnapshot = value; }
    public UUID getChampionUuid() { return championUuid; }
    public void setChampionUuid(UUID value) { this.championUuid = value; }
    public UUID getRunnerUpUuid() { return runnerUpUuid; }
    public void setRunnerUpUuid(UUID value) { this.runnerUpUuid = value; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long value) { this.createdAt = value; }
    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long value) { this.updatedAt = value; }
    public List<UUID> getParticipantUuids() { return participantUuids; }
    public void setParticipantUuids(List<UUID> value) { this.participantUuids = value; }
    public Map<UUID, String> getParticipantNames() { return participantNames; }
    public void setParticipantNames(Map<UUID, String> value) { this.participantNames = value; }
    public TournamentBracket getBracket() { return bracket; }
    public void setBracket(TournamentBracket value) { this.bracket = value; }
    public String getCalendarEventId() { return calendarEventId; }
    public void setCalendarEventId(String value) { calendarEventId = value; }
    public long getCalendarPublishedAt() { return calendarPublishedAt; }
    public void setCalendarPublishedAt(long value) { calendarPublishedAt = value; }
    public UUID getRewardSponsorUuid() { return rewardSponsorUuid; }
    public java.math.BigDecimal getRewardAmount() { return rewardAmount; }
    public void setRewardPrize(UUID sponsor, java.math.BigDecimal amount) {
        rewardSponsorUuid = sponsor;
        rewardAmount = amount;
    }
    public UUID getRewardOperationId() { return rewardOperationId; }
    public void setRewardOperationId(UUID value) { rewardOperationId = value; }
    public boolean isRewardInFlight() { return rewardInFlight; }
    public void setRewardInFlight(boolean value) { rewardInFlight = value; }
    public List<UUID> getPendingRosterRestores() { return pendingRosterRestores; }
    public boolean isRewardApplied() { return rewardApplied; }
    public void setRewardApplied(boolean value) { this.rewardApplied = value; }
    public long getRewardAppliedAt() { return rewardAppliedAt; }
    public void setRewardAppliedAt(long value) { this.rewardAppliedAt = value; }
    public String getRewardReport() { return rewardReport; }
    public void setRewardReport(String value) { this.rewardReport = value; }
    public String getRewardLastError() { return rewardLastError; }
    public void setRewardLastError(String value) { this.rewardLastError = value; }
}
