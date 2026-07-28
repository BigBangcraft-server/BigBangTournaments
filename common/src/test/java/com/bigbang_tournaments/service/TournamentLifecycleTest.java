package com.bigbang_tournaments.service;

import com.bigbang_tournaments.model.Tournament;
import com.bigbang_tournaments.model.TournamentRuleset;
import com.bigbang_tournaments.model.TournamentStatus;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TournamentLifecycleTest {
    @Test
    void acceptsIdempotentValidTransitionsAndRejectsInvalidOnes() {
        Tournament tournament = new Tournament(UUID.randomUUID(), "season-1", "Season I", 1, "season1", new TournamentRuleset());
        assertEquals(TournamentStatus.REGISTRATION_OPEN, tournament.getStatus());
        assertTrue(TournamentLifecycle.transition(tournament, TournamentStatus.CHECK_IN));
        assertTrue(TournamentLifecycle.transition(tournament, TournamentStatus.CHECK_IN));
        assertThrows(IllegalStateException.class,
                () -> TournamentLifecycle.transition(tournament, TournamentStatus.FINISHED));
        assertTrue(TournamentLifecycle.transition(tournament, TournamentStatus.READY));
    }
}
