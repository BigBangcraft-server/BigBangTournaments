package com.bigbang_tournaments.service;

import com.bigbang_tournaments.model.Tournament;
import com.bigbang_tournaments.model.TournamentStatus;

import java.util.EnumSet;
import java.util.Map;

/** Single transition table for the persisted tournament lifecycle. */
public final class TournamentLifecycle {
    private static final Map<TournamentStatus, EnumSet<TournamentStatus>> ALLOWED = Map.ofEntries(
            Map.entry(TournamentStatus.DRAFT, EnumSet.of(TournamentStatus.REGISTRATION_OPEN, TournamentStatus.CANCELLED)),
            Map.entry(TournamentStatus.REGISTRATION_OPEN, EnumSet.of(TournamentStatus.REGISTRATION_CLOSED, TournamentStatus.CHECK_IN, TournamentStatus.CANCELLED)),
            Map.entry(TournamentStatus.REGISTRATION_CLOSED, EnumSet.of(TournamentStatus.CHECK_IN, TournamentStatus.TEAM_VALIDATION, TournamentStatus.READY, TournamentStatus.CANCELLED)),
            Map.entry(TournamentStatus.CHECK_IN, EnumSet.of(TournamentStatus.TEAM_VALIDATION, TournamentStatus.READY, TournamentStatus.CANCELLED)),
            Map.entry(TournamentStatus.TEAM_VALIDATION, EnumSet.of(TournamentStatus.READY, TournamentStatus.CHECK_IN, TournamentStatus.CANCELLED)),
            Map.entry(TournamentStatus.READY, EnumSet.of(TournamentStatus.IN_PROGRESS, TournamentStatus.TEAM_VALIDATION, TournamentStatus.CANCELLED)),
            Map.entry(TournamentStatus.IN_PROGRESS, EnumSet.of(TournamentStatus.PAUSED, TournamentStatus.FINISHING, TournamentStatus.CANCELLED)),
            Map.entry(TournamentStatus.PAUSED, EnumSet.of(TournamentStatus.IN_PROGRESS, TournamentStatus.FINISHING, TournamentStatus.CANCELLED)),
            Map.entry(TournamentStatus.FINISHING, EnumSet.of(TournamentStatus.FINISHED, TournamentStatus.PAUSED)),
            Map.entry(TournamentStatus.FINISHED, EnumSet.noneOf(TournamentStatus.class)),
            Map.entry(TournamentStatus.CANCELLED, EnumSet.noneOf(TournamentStatus.class))
    );

    private TournamentLifecycle() {
    }

    public static boolean canTransition(TournamentStatus from, TournamentStatus to) {
        return from == to || (from != null && ALLOWED.getOrDefault(from, EnumSet.noneOf(TournamentStatus.class)).contains(to));
    }

    public static boolean transition(Tournament tournament, TournamentStatus next) {
        if (tournament == null || next == null || !canTransition(tournament.getStatus(), next)) {
            throw new IllegalStateException("Transicao de campeonato invalida: "
                    + (tournament == null ? "null" : tournament.getStatus()) + " -> " + next);
        }
        if (tournament.getStatus() != next) {
            tournament.setStatus(next);
            tournament.setUpdatedAt(System.currentTimeMillis());
        }
        return true;
    }
}
