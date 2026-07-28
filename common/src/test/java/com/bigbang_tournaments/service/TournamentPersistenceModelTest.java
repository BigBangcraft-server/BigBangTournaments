package com.bigbang_tournaments.service;

import com.bigbang_tournaments.model.TournamentBracket;
import com.bigbang_tournaments.model.TournamentBracketMatch;
import com.bigbang_tournaments.model.TournamentMatchStatus;
import com.google.gson.Gson;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TournamentPersistenceModelTest {
    @Test
    void bracketRoundTripKeepsStatusesLossesAndSeed() {
        TournamentBracket original = DoubleEliminationBracketEngine.generate(
                java.util.List.of(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID()), 99L);
        TournamentBracketMatch match = original.availableMatches().get(0);
        UUID winner = match.getPlayerOneUuid();
        DoubleEliminationBracketEngine.complete(original, match.getId(), winner, "test", true);

        TournamentBracket restored = new Gson().fromJson(new Gson().toJson(original), TournamentBracket.class);
        assertEquals(99L, restored.getSeed());
        assertEquals(original.getMatches().size(), restored.getMatches().size());
        assertEquals(original.getLosses(), restored.getLosses());
        assertEquals(TournamentMatchStatus.COMPLETED, restored.getMatch(match.getId()).getStatus());
        assertEquals(winner, restored.getMatch(match.getId()).getWinnerUuid());
    }
}
