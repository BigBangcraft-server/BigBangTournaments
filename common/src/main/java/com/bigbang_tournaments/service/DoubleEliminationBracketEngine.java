package com.bigbang_tournaments.service;

import com.bigbang_tournaments.model.TournamentBracket;
import com.bigbang_tournaments.model.TournamentBracketMatch;
import com.bigbang_tournaments.model.TournamentMatchStatus;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/** Deterministic, persisted double-elimination graph. Mutating methods are synchronized. */
public final class DoubleEliminationBracketEngine {
    private DoubleEliminationBracketEngine() {
    }

    public enum Result { APPLIED, IDEMPOTENT, CONFLICT }

    public static TournamentBracket generate(List<UUID> participants, long seed) {
        if (participants == null || participants.size() < 2 || participants.size() > 32) {
            throw new IllegalArgumentException("Double elimination exige entre 2 e 32 participantes.");
        }
        List<UUID> ordered = new ArrayList<>(participants);
        if (ordered.stream().anyMatch(value -> value == null) || ordered.stream().distinct().count() != ordered.size()) {
            throw new IllegalArgumentException("Participantes devem possuir UUIDs unicos.");
        }
        ordered.sort(Comparator.comparing(UUID::toString));
        Collections.shuffle(ordered, new Random(seed));

        int slots = 1;
        while (slots < ordered.size()) slots <<= 1;
        int winnersRounds = Integer.numberOfTrailingZeros(slots);
        TournamentBracket bracket = new TournamentBracket();
        bracket.setSeed(seed);
        bracket.setSlotCount(slots);
        bracket.setSeededParticipants(ordered);
        bracket.setMatches(new LinkedHashMap<>());

        for (int round = 1; round <= winnersRounds; round++) {
            int count = slots >> round;
            for (int order = 1; order <= count; order++) {
                String id = "WB-R" + round + "-" + order;
                TournamentBracketMatch match = new TournamentBracketMatch(id, "WINNERS", round, order);
                if (round == 1) {
                    int first = (order - 1) * 2;
                    match.setPlayerOneUuid(first < ordered.size() ? ordered.get(first) : null);
                    match.setPlayerTwoUuid(first + 1 < ordered.size() ? ordered.get(first + 1) : null);
                } else {
                    match.setSourceOneMatchId("WB-R" + (round - 1) + "-" + ((order * 2) - 1));
                    match.setSourceTwoMatchId("WB-R" + (round - 1) + "-" + (order * 2));
                }
                if (round < winnersRounds) {
                    match.setWinnerNextMatchId("WB-R" + (round + 1) + "-" + ((order + 1) / 2));
                } else {
                    match.setWinnerNextMatchId("GF-1");
                }
                bracket.getMatches().put(id, match);
            }
        }

        if (winnersRounds == 1) {
            TournamentBracketMatch first = bracket.getMatch("WB-R1-1");
            first.setLoserNextMatchId("GF-1");
        } else {
            for (int round = 1; round < winnersRounds; round++) {
                int count = slots >> (round + 1);
                for (int order = 1; order <= count * 2; order++) {
                    TournamentBracketMatch wb = bracket.getMatch("WB-R" + round + "-" + order);
                    int loserRound = round == 1 ? 1 : (round * 2) - 2;
                    int loserOrder = round == 1 ? ((order + 1) / 2) : order;
                    wb.setLoserNextMatchId("LB-R" + loserRound + "-" + loserOrder);
                }
            }

            for (int stage = 1; stage < winnersRounds; stage++) {
                int pairRound = (stage * 2) - 1;
                int pairCount = slots >> (stage + 1);
                for (int order = 1; order <= pairCount; order++) {
                    String id = "LB-R" + pairRound + "-" + order;
                    TournamentBracketMatch match = new TournamentBracketMatch(id, "LOSERS", pairRound, order);
                    if (stage == 1) {
                        match.setSourceOneMatchId("WB-R1-" + ((order * 2) - 1));
                        match.setSourceTwoMatchId("WB-R1-" + (order * 2));
                    } else {
                        match.setSourceOneMatchId("LB-R" + (pairRound - 1) + "-" + ((order * 2) - 1));
                        match.setSourceTwoMatchId("LB-R" + (pairRound - 1) + "-" + (order * 2));
                    }
                    match.setWinnerNextMatchId("LB-R" + (pairRound + 1) + "-" + order);
                    bracket.getMatches().put(id, match);
                }

                int feedRound = stage * 2;
                for (int order = 1; order <= pairCount; order++) {
                    String id = "LB-R" + feedRound + "-" + order;
                    TournamentBracketMatch match = new TournamentBracketMatch(id, "LOSERS", feedRound, order);
                    match.setSourceOneMatchId("LB-R" + pairRound + "-" + order);
                    match.setSourceTwoMatchId("WB-R" + (stage + 1) + "-" + order);
                    match.setWinnerNextMatchId(stage == winnersRounds - 1
                            ? "GF-1" : "LB-R" + ((stage + 1) * 2 - 1) + "-" + ((order + 1) / 2));
                    bracket.getMatches().put(id, match);
                }
            }
            String lastLosers = "LB-R" + (2 * (winnersRounds - 1)) + "-1";
            bracket.getMatch("WB-R" + winnersRounds + "-1").setLoserNextMatchId(lastLosers);
        }

        TournamentBracketMatch grandFinal = new TournamentBracketMatch("GF-1", "GRAND_FINAL", 1, 1);
        grandFinal.setSourceOneMatchId("WB-R" + winnersRounds + "-1");
        grandFinal.setSourceTwoMatchId(winnersRounds == 1 ? "WB-R1-1" : "LB-R" + (2 * (winnersRounds - 1)) + "-1");
        bracket.getMatches().put(grandFinal.getId(), grandFinal);
        bracket.setGrandFinalMatchId(grandFinal.getId());

        advanceByes(bracket);
        return bracket;
    }

    public static synchronized void start(TournamentBracket bracket, String matchId) {
        TournamentBracketMatch match = require(bracket, matchId);
        if (match.getStatus() != TournamentMatchStatus.READY) {
            throw new IllegalStateException("Partida nao esta liberada: " + matchId);
        }
        match.setStatus(TournamentMatchStatus.STARTING);
        match.setStartedAt(System.currentTimeMillis());
    }

    public static synchronized Result complete(TournamentBracket bracket, String matchId, UUID winner, String reason, boolean manual) {
        TournamentBracketMatch match = require(bracket, matchId);
        if (match.getStatus() == TournamentMatchStatus.COMPLETED || match.getStatus() == TournamentMatchStatus.FORFEIT) {
            if (winner != null && winner.equals(match.getWinnerUuid())) return Result.IDEMPOTENT;
            return Result.CONFLICT;
        }
        if (match.getStatus() == TournamentMatchStatus.DISPUTED || match.getStatus() == TournamentMatchStatus.CANCELLED) {
            throw new IllegalStateException("Partida nao pode receber resultado no estado " + match.getStatus());
        }
        if (!match.hasBothPlayers() || !sourceDone(bracket, match.getSourceOneMatchId())
                || !sourceDone(bracket, match.getSourceTwoMatchId())) {
            throw new IllegalStateException("A partida ainda aguarda seus dois jogadores confirmados.");
        }
        if (!match.contains(winner)) {
            throw new IllegalArgumentException("Vencedor nao pertence a partida " + matchId);
        }
        UUID loser = winner.equals(match.getPlayerOneUuid()) ? match.getPlayerTwoUuid() : match.getPlayerOneUuid();
        match.setWinnerUuid(winner);
        match.setLoserUuid(loser);
        match.setResultReason(reason);
        match.setManualResult(manual);
        match.setCompletedAt(System.currentTimeMillis());
        match.setStatus(manual && reason != null && reason.toLowerCase(java.util.Locale.ROOT).startsWith("forfeit")
                ? TournamentMatchStatus.FORFEIT : TournamentMatchStatus.COMPLETED);
        if (loser != null && !match.isBye()) {
            bracketLosses(bracket).merge(loser, 1, Integer::sum);
        }
        advanceWinner(bracket, match.getWinnerNextMatchId(), winner);
        if (loser != null) advanceLoser(bracket, match.getLoserNextMatchId(), loser);
        if ("GF-1".equals(matchId)) {
            if (bracketLosses(bracket).getOrDefault(winner, 0) > 0) {
                TournamentBracketMatch reset = new TournamentBracketMatch("GF-RESET-1", "BRACKET_RESET", 2, 1);
                reset.setPlayerOneUuid(winner);
                reset.setPlayerTwoUuid(loser);
                reset.setStatus(TournamentMatchStatus.READY);
                bracket.getMatches().put(reset.getId(), reset);
                bracket.setResetFinalMatchId(reset.getId());
            } else {
                finish(bracket, winner, loser);
            }
        } else if ("GF-RESET-1".equals(matchId)) {
            finish(bracket, winner, loser);
        }
        advanceByes(bracket);
        return Result.APPLIED;
    }

    public static synchronized void dispute(TournamentBracket bracket, String matchId, String reason) {
        TournamentBracketMatch match = require(bracket, matchId);
        if (match.getStatus() == TournamentMatchStatus.COMPLETED || match.getStatus() == TournamentMatchStatus.FORFEIT) {
            throw new IllegalStateException("Resultado ja registrado; use recovery administrativo.");
        }
        match.setStatus(TournamentMatchStatus.DISPUTED);
        match.setResultReason(reason);
    }

    public static synchronized void retry(TournamentBracket bracket, String matchId) {
        TournamentBracketMatch match = require(bracket, matchId);
        if (match.getStatus() != TournamentMatchStatus.DISPUTED && match.getStatus() != TournamentMatchStatus.STARTING
                && match.getStatus() != TournamentMatchStatus.IN_BATTLE && match.getStatus() != TournamentMatchStatus.AWAITING_RESULT) {
            throw new IllegalStateException("Partida nao esta em estado de retry: " + match.getStatus());
        }
        match.setStatus(TournamentMatchStatus.READY);
        match.setResultReason(null);
    }

    private static Map<UUID, Integer> bracketLosses(TournamentBracket bracket) {
        if (bracket.getLosses() == null) bracket.setLosses(new LinkedHashMap<>());
        return bracket.getLosses();
    }

    private static void advanceWinner(TournamentBracket bracket, String nextId, UUID player) {
        if (nextId != null) place(bracket, nextId, player);
    }

    private static void advanceLoser(TournamentBracket bracket, String nextId, UUID player) {
        if (nextId != null) place(bracket, nextId, player);
    }

    private static void place(TournamentBracket bracket, String nextId, UUID player) {
        TournamentBracketMatch next = bracket.getMatch(nextId);
        if (next == null || player == null) return;
        if (next.getPlayerOneUuid() == null) next.setPlayerOneUuid(player);
        else if (next.getPlayerTwoUuid() == null && !player.equals(next.getPlayerOneUuid())) next.setPlayerTwoUuid(player);
        else if (!next.contains(player)) throw new IllegalStateException("Conflito ao preencher " + nextId);
        next.setStatus(next.hasBothPlayers() ? TournamentMatchStatus.READY : TournamentMatchStatus.WAITING_PLAYERS);
    }

    private static void advanceByes(TournamentBracket bracket) {
        boolean changed;
        do {
            changed = false;
            for (TournamentBracketMatch match : bracket.getMatches().values()) {
                if (match.getStatus() != TournamentMatchStatus.PENDING && match.getStatus() != TournamentMatchStatus.WAITING_PLAYERS
                        && match.getStatus() != TournamentMatchStatus.READY) continue;
                boolean sourcesDone = sourceDone(bracket, match.getSourceOneMatchId()) && sourceDone(bracket, match.getSourceTwoMatchId());
                if (!sourcesDone) continue;
                if (match.getPlayerOneUuid() != null && match.getPlayerTwoUuid() == null) {
                    match.setBye(true);
                    UUID winner = match.getPlayerOneUuid();
                    match.setWinnerUuid(winner);
                    match.setStatus(TournamentMatchStatus.COMPLETED);
                    match.setCompletedAt(System.currentTimeMillis());
                    advanceWinner(bracket, match.getWinnerNextMatchId(), winner);
                    if (match.getLoserNextMatchId() != null) {
                        // A bye has no loser; leave the loser side unresolved.
                    }
                    changed = true;
                } else if (match.getPlayerOneUuid() == null && match.getPlayerTwoUuid() != null) {
                    match.setBye(true);
                    UUID winner = match.getPlayerTwoUuid();
                    match.setWinnerUuid(winner);
                    match.setStatus(TournamentMatchStatus.COMPLETED);
                    match.setCompletedAt(System.currentTimeMillis());
                    advanceWinner(bracket, match.getWinnerNextMatchId(), winner);
                    changed = true;
                } else if (match.getPlayerOneUuid() == null && match.getPlayerTwoUuid() == null) {
                    // Empty slots are completed so their dependent nodes can resolve as empty/bye.
                    match.setStatus(TournamentMatchStatus.COMPLETED);
                    match.setCompletedAt(System.currentTimeMillis());
                    changed = true;
                } else if (match.hasBothPlayers() && match.getStatus() != TournamentMatchStatus.READY) {
                    match.setStatus(TournamentMatchStatus.READY);
                    changed = true;
                }
            }
        } while (changed);
    }

    private static boolean sourceDone(TournamentBracket bracket, String sourceId) {
        if (sourceId == null) return true;
        TournamentBracketMatch source = bracket.getMatch(sourceId);
        return source != null && (source.getStatus() == TournamentMatchStatus.COMPLETED || source.getStatus() == TournamentMatchStatus.FORFEIT);
    }

    private static void finish(TournamentBracket bracket, UUID champion, UUID runnerUp) {
        bracket.setChampionUuid(champion);
        bracket.setRunnerUpUuid(runnerUp);
        bracket.setFinished(true);
    }

    private static TournamentBracketMatch require(TournamentBracket bracket, String matchId) {
        if (bracket == null || matchId == null || bracket.getMatch(matchId) == null) {
            throw new IllegalArgumentException("Partida nao encontrada: " + matchId);
        }
        return bracket.getMatch(matchId);
    }
}
