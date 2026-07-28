package com.bigbang_tournaments.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SeasonOneRulesetTest {
    @Test
    void containsSeasonOneContractAndCopiesLists() {
        TournamentRuleset rules = SeasonOneRuleset.defaults();
        assertEquals("cobbleverse-season-1", rules.getId());
        assertEquals("SINGLES_6V6", rules.getFormat());
        assertEquals("DOUBLE_ELIMINATION", rules.getBracketType());
        assertEquals(6, rules.getTeamSize());
        assertEquals(20, rules.getBannedSpecies().size());
        assertEquals(4, rules.getAllowedMechanics().size());

        TournamentRuleset copy = rules.copy();
        copy.getBannedSpecies().clear();
        assertEquals(20, rules.getBannedSpecies().size());
    }
}
