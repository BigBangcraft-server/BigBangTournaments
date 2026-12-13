package com.bigbang_tournaments.service;

import com.bigbang_tournaments.model.Tournament;
import com.bigbang_tournaments.model.TournamentBracket;
import com.bigbang_tournaments.model.TournamentBracketMatch;
import com.bigbang_tournaments.model.TournamentMatchStatus;
import com.bigbang_tournaments.model.TournamentStatus;
import net.minecraft.server.MinecraftServer;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class TournamentBracketService {
    private TournamentBracketService() {
    }

    public static synchronized TournamentBracket generate(MinecraftServer server, long seed) {
        return TournamentStateService.generateBracket(server, seed);
    }

    public static synchronized void start(MinecraftServer server, String matchId) {
        start(server, matchId, null);
    }

    public static synchronized void start(MinecraftServer server, String matchId, UUID staffUuid) {
        Tournament tournament = TournamentStateService.requireActiveTournament(server);
        DoubleEliminationBracketEngine.start(requireBracket(tournament), matchId);
        TournamentLifecycle.transition(tournament, TournamentStatus.IN_PROGRESS);
        tournament.setUpdatedAt(System.currentTimeMillis());
        TournamentStateService.saveState(server);
        TournamentAuditLog.append(server, tournament.getId(), matchId, null, staffUuid, "match_started",
                TournamentMatchStatus.READY.name(), TournamentMatchStatus.STARTING.name(), null);
    }

    public static synchronized DoubleEliminationBracketEngine.Result result(MinecraftServer server, String matchId,
                                                                              UUID winner, String reason, boolean manual) {
        return result(server, matchId, winner, reason, manual, null);
    }

    public static synchronized DoubleEliminationBracketEngine.Result result(MinecraftServer server, String matchId,
                                                                              UUID winner, String reason, boolean manual,
                                                                              UUID staffUuid) {
        Tournament tournament = TournamentStateService.requireActiveTournament(server);
        TournamentBracketMatch current = requireBracket(tournament).getMatch(matchId);
        String beforeStatus = current == null || current.getStatus() == null ? null : current.getStatus().name();
        if (manual && current != null && current.hasBothPlayers() && current.contains(winner)
                && current.getStatus() != TournamentMatchStatus.DISPUTED) {
            TournamentBattleService.releaseUnresolvedMatch(server, matchId);
        }
        DoubleEliminationBracketEngine.Result applied = DoubleEliminationBracketEngine.complete(
                requireBracket(tournament), matchId, winner, reason, manual);
        if (applied == DoubleEliminationBracketEngine.Result.APPLIED && tournament.getBracket().isFinished()) {
            tournament.setChampionUuid(tournament.getBracket().getChampionUuid());
            tournament.setRunnerUpUuid(tournament.getBracket().getRunnerUpUuid());
            TournamentLifecycle.transition(tournament, TournamentStatus.FINISHING);
            tournament.setFinishedAt(System.currentTimeMillis());
            if (TournamentRewardService.supportsTransfer()) {
                TournamentStateService.getState(server).setTournamentPhase("FINISHED");
                TournamentStateService.listParticipants(server).stream()
                        .filter(participant -> participant.isPrepared() || participant.isRosterLocked())
                        .map(com.bigbang_tournaments.model.TournamentParticipantRecord::getPlayerUuid)
                        .filter(java.util.Objects::nonNull)
                        .forEach(tournament.getPendingRosterRestores()::add);
            }
        }
        tournament.setUpdatedAt(System.currentTimeMillis());
        com.bigbang_tournaments.storage.TournamentStateStorage.saveChecked(server, TournamentStateService.getState(server));
        String action = applied == DoubleEliminationBracketEngine.Result.CONFLICT ? "match_result_conflict" : "match_result";
        TournamentAuditLog.append(server, tournament.getId(), matchId, winner, staffUuid, action,
                beforeStatus, tournament.getBracket().getMatch(matchId).getStatus().name(), reason);
        if (applied == DoubleEliminationBracketEngine.Result.APPLIED && tournament.getStatus() == TournamentStatus.FINISHING) {
            TournamentRewardService.apply(server, tournament);
        }
        return applied;
    }

    public static synchronized void dispute(MinecraftServer server, String matchId, String reason) {
        dispute(server, matchId, reason, null);
    }

    public static synchronized void dispute(MinecraftServer server, String matchId, String reason, UUID staffUuid) {
        Tournament tournament = TournamentStateService.requireActiveTournament(server);
        DoubleEliminationBracketEngine.dispute(requireBracket(tournament), matchId, reason);
        TournamentStateService.saveState(server);
        TournamentBattleService.interruptDisputedMatch(server, matchId);
        TournamentAuditLog.append(server, tournament.getId(), matchId, null, staffUuid, "match_disputed",
                null, TournamentMatchStatus.DISPUTED.name(), reason);
    }

    public static synchronized void retry(MinecraftServer server, String matchId) {
        retry(server, matchId, null);
    }

    public static synchronized void retry(MinecraftServer server, String matchId, UUID staffUuid) {
        Tournament tournament = TournamentStateService.requireActiveTournament(server);
        TournamentBattleService.releaseUnresolvedMatch(server, matchId);
        DoubleEliminationBracketEngine.retry(requireBracket(tournament), matchId);
        TournamentStateService.saveState(server);
        TournamentAuditLog.append(server, tournament.getId(), matchId, null, staffUuid, "match_retry",
                TournamentMatchStatus.DISPUTED.name(), TournamentMatchStatus.READY.name(), null);
    }

    public static List<TournamentBracketMatch> available(MinecraftServer server) {
        Tournament tournament = TournamentStateService.getActiveTournament(server);
        return tournament == null || tournament.getBracket() == null
                ? List.of() : new ArrayList<>(tournament.getBracket().availableMatches());
    }

    public static String describe(MinecraftServer server) {
        Tournament tournament = TournamentStateService.getActiveTournament(server);
        if (tournament == null || tournament.getBracket() == null) return "Chave ainda nao gerada.";
        StringBuilder text = new StringBuilder("Chave ").append(tournament.getSlug()).append(" (seed ")
                .append(tournament.getBracket().getSeed()).append("):");
        for (TournamentBracketMatch match : tournament.getBracket().getMatches().values()) {
            if (match.isBye() && match.getStatus() == TournamentMatchStatus.COMPLETED) continue;
            text.append("\n").append(match.getId()).append(" ")
                    .append(name(tournament, match.getPlayerOneUuid())).append(" x ")
                    .append(name(tournament, match.getPlayerTwoUuid())).append(" [")
                    .append(match.getStatus()).append("]");
        }
        if (tournament.getBracket().isFinished()) {
            text.append("\nCampeao: ").append(name(tournament, tournament.getChampionUuid()))
                    .append(" | Vice: ").append(name(tournament, tournament.getRunnerUpUuid()));
        }
        return text.toString();
    }

    public static String matchDescription(MinecraftServer server, TournamentBracketMatch match) {
        Tournament tournament = TournamentStateService.requireActiveTournament(server);
        return match.getId() + " " + name(tournament, match.getPlayerOneUuid()) + " x "
                + name(tournament, match.getPlayerTwoUuid()) + " [" + match.getStatus() + "]";
    }

    private static TournamentBracket requireBracket(Tournament tournament) {
        if (tournament.getBracket() == null) throw new IllegalStateException("A chave ainda nao foi gerada.");
        return tournament.getBracket();
    }

    private static String name(Tournament tournament, UUID uuid) {
        return uuid == null ? "A definir" : tournament.getParticipantNames().getOrDefault(uuid, uuid.toString());
    }
}
