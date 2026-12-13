package com.bigbang_tournaments.service;

import com.bigbang_tournaments.model.TournamentBracket;
import com.bigbang_tournaments.model.TournamentBracketMatch;
import com.bigbang_tournaments.model.TournamentMatchStatus;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class DoubleEliminationBracketEngineTest {
    @Test
    void reproducesSeedAndHandlesParticipantSizesTwoToThirtyTwo() {
        for (int size : List.of(2, 3, 4, 5, 6, 7, 8, 9, 12, 16, 32)) {
            List<UUID> players = players(size);
            TournamentBracket first = DoubleEliminationBracketEngine.generate(players, 1234L);
            TournamentBracket second = DoubleEliminationBracketEngine.generate(players, 1234L);
            assertEquals(first.getSeededParticipants(), second.getSeededParticipants());
            assertFalse(first.availableMatches().isEmpty(), "no available match for " + size);
            assertEquals(size, first.getSeededParticipants().size());
        }
    }

    @Test
    void completesWinnersLosersAndBracketReset() {
        TournamentBracket bracket = DoubleEliminationBracketEngine.generate(players(8), 7L);
        boolean madeGrandFinalLose = false;
        int guard = 0;
        while (!bracket.isFinished() && guard++ < 100) {
            List<TournamentBracketMatch> available = new ArrayList<>(bracket.availableMatches());
            assertFalse(available.isEmpty(), "bracket stalled");
            TournamentBracketMatch match = available.get(0);
            UUID winner;
            if ("GF-1".equals(match.getId())) {
                winner = match.getPlayerTwoUuid();
                madeGrandFinalLose = true;
            } else {
                winner = match.getPlayerOneUuid();
            }
            assertNotNull(winner);
            assertEquals(DoubleEliminationBracketEngine.Result.APPLIED,
                    DoubleEliminationBracketEngine.complete(bracket, match.getId(), winner, "test", true));
        }
        assertTrue(madeGrandFinalLose);
        assertTrue(bracket.isFinished());
        assertNotNull(bracket.getResetFinalMatchId());
        assertNotNull(bracket.getChampionUuid());
        assertNotNull(bracket.getRunnerUpUuid());
    }

    @Test
    void duplicateAndConflictingResultsAreSafe() {
        TournamentBracket bracket = DoubleEliminationBracketEngine.generate(players(2), 1L);
        TournamentBracketMatch match = bracket.availableMatches().get(0);
        UUID winner = match.getPlayerOneUuid();
        assertEquals(DoubleEliminationBracketEngine.Result.APPLIED,
                DoubleEliminationBracketEngine.complete(bracket, match.getId(), winner, "test", true));
        assertEquals(DoubleEliminationBracketEngine.Result.IDEMPOTENT,
                DoubleEliminationBracketEngine.complete(bracket, match.getId(), winner, "duplicate", true));
        assertEquals(DoubleEliminationBracketEngine.Result.CONFLICT,
                DoubleEliminationBracketEngine.complete(bracket, match.getId(), match.getPlayerTwoUuid(), "conflict", true));
        assertEquals(TournamentMatchStatus.COMPLETED, match.getStatus());
        assertEquals(winner, match.getWinnerUuid());
        assertEquals(TournamentMatchStatus.READY, bracket.getMatch("GF-1").getStatus());
    }

    @Test
    void resolvingAnotherMatchDoesNotResetAnActiveMatch() {
        TournamentBracket bracket = DoubleEliminationBracketEngine.generate(players(4), 1L);
        TournamentBracketMatch first = bracket.getMatch("WB-R1-1");
        TournamentBracketMatch second = bracket.getMatch("WB-R1-2");
        DoubleEliminationBracketEngine.start(bracket, second.getId());
        DoubleEliminationBracketEngine.complete(bracket, first.getId(), first.getPlayerOneUuid(), "battle_victory", false);
        assertEquals(TournamentMatchStatus.STARTING, second.getStatus());
    }

    @Test
    void forfeitIsACompletedMatchWithExplicitStatus() {
        TournamentBracket bracket = DoubleEliminationBracketEngine.generate(players(2), 4L);
        TournamentBracketMatch match = bracket.availableMatches().get(0);
        DoubleEliminationBracketEngine.complete(bracket, match.getId(), match.getPlayerOneUuid(), "forfeit: desconexao", true);
        assertEquals(TournamentMatchStatus.FORFEIT, match.getStatus());
    }

    @Test
    void byeIsNotPlayedAndAdvancesPlayer() {
        TournamentBracket bracket = DoubleEliminationBracketEngine.generate(players(3), 2L);
        assertTrue(bracket.getMatches().values().stream().anyMatch(TournamentBracketMatch::isBye));
        assertTrue(bracket.getMatches().values().stream().anyMatch(match -> match.getStatus() == TournamentMatchStatus.READY));
    }

    @Test
    void completesEveryRequiredParticipantSize() {
        for (int size : List.of(2, 3, 4, 5, 6, 7, 8, 9, 12, 16, 32)) {
            TournamentBracket bracket = DoubleEliminationBracketEngine.generate(players(size), size);
            int guard = 0;
            while (!bracket.isFinished() && guard++ < 512) {
                assertFalse(bracket.availableMatches().isEmpty(), "no available match for " + size + " after " + guard + " matches: "
                        + bracket.getMatches().values().stream().map(match -> match.getId() + "=" + match.getStatus() + "(" + match.getPlayerOneUuid() + "," + match.getPlayerTwoUuid() + ")")
                        .toList());
                TournamentBracketMatch match = bracket.availableMatches().get(0);
                assertEquals(DoubleEliminationBracketEngine.Result.APPLIED,
                        DoubleEliminationBracketEngine.complete(bracket, match.getId(), match.getPlayerOneUuid(), "test", true));
            }
            assertTrue(bracket.isFinished(), "bracket stalled for " + size);
        }
    }

    private static List<UUID> players(int count) {
        List<UUID> result = new ArrayList<>();
        for (int i = 0; i < count; i++) result.add(UUID.nameUUIDFromBytes(("player-" + i).getBytes()));
        return result;
    }
}
