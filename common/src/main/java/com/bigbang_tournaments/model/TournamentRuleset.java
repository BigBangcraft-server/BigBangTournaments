package com.bigbang_tournaments.model;

import java.util.ArrayList;
import java.util.List;

public class TournamentRuleset {
    private String id;
    private String version;
    private String displayName;
    private String format = "SINGLES_6V6";
    private String bracketType = "DOUBLE_ELIMINATION";
    private int teamSize = 6;
    private int battleLevel = 50;
    private boolean speciesClause = true;
    private boolean itemClause = true;
    private boolean externalItemsProhibited = true;
    private boolean rosterLock = true;
    private boolean singleSpecialMechanic = true;
    private List<String> allowedMechanics = new ArrayList<>();
    private List<String> bannedSpecies = new ArrayList<>();

    public TournamentRuleset() {
    }

    public TournamentRuleset copy() {
        TournamentRuleset copy = new TournamentRuleset();
        copy.id = id;
        copy.version = version;
        copy.displayName = displayName;
        copy.format = format;
        copy.bracketType = bracketType;
        copy.teamSize = teamSize;
        copy.battleLevel = battleLevel;
        copy.speciesClause = speciesClause;
        copy.itemClause = itemClause;
        copy.externalItemsProhibited = externalItemsProhibited;
        copy.rosterLock = rosterLock;
        copy.singleSpecialMechanic = singleSpecialMechanic;
        copy.allowedMechanics = allowedMechanics == null ? new ArrayList<>() : new ArrayList<>(allowedMechanics);
        copy.bannedSpecies = bannedSpecies == null ? new ArrayList<>() : new ArrayList<>(bannedSpecies);
        return copy;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public String getFormat() { return format; }
    public void setFormat(String format) { this.format = format; }
    public String getBracketType() { return bracketType; }
    public void setBracketType(String bracketType) { this.bracketType = bracketType; }
    public int getTeamSize() { return teamSize; }
    public void setTeamSize(int teamSize) { this.teamSize = teamSize; }
    public int getBattleLevel() { return battleLevel; }
    public void setBattleLevel(int battleLevel) { this.battleLevel = battleLevel; }
    public boolean isSpeciesClause() { return speciesClause; }
    public void setSpeciesClause(boolean speciesClause) { this.speciesClause = speciesClause; }
    public boolean isItemClause() { return itemClause; }
    public void setItemClause(boolean itemClause) { this.itemClause = itemClause; }
    public boolean isExternalItemsProhibited() { return externalItemsProhibited; }
    public void setExternalItemsProhibited(boolean externalItemsProhibited) { this.externalItemsProhibited = externalItemsProhibited; }
    public boolean isRosterLock() { return rosterLock; }
    public void setRosterLock(boolean rosterLock) { this.rosterLock = rosterLock; }
    public boolean isSingleSpecialMechanic() { return singleSpecialMechanic; }
    public void setSingleSpecialMechanic(boolean singleSpecialMechanic) { this.singleSpecialMechanic = singleSpecialMechanic; }
    public List<String> getAllowedMechanics() { return allowedMechanics; }
    public void setAllowedMechanics(List<String> allowedMechanics) { this.allowedMechanics = allowedMechanics; }
    public List<String> getBannedSpecies() { return bannedSpecies; }
    public void setBannedSpecies(List<String> bannedSpecies) { this.bannedSpecies = bannedSpecies; }
}
