package com.bigbang_tournaments.service;

import com.bigbang_tournaments.model.Tournament;
import com.bigbang_tournaments.model.TournamentStatus;
import com.bigbang_tournaments.storage.TournamentStateStorage;
import net.minecraft.server.MinecraftServer;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public final class TournamentRewardService {
    public interface Transfer {
        CompletableFuture<Receipt> pay(UUID sponsor, UUID champion, BigDecimal amount, String requestKey);
    }

    public record Receipt(UUID operationId, boolean settled, String status) {}

    private static Transfer transfer;

    private TournamentRewardService() {}

    public static void installTransfer(Transfer provider) {
        transfer = provider;
    }

    public static boolean supportsTransfer() {
        return transfer != null;
    }

    public static void apply(MinecraftServer server, Tournament tournament) {
        if (tournament == null || tournament.getStatus() != TournamentStatus.FINISHING
                || tournament.getChampionUuid() == null || tournament.isRewardInFlight()) return;
        TournamentStateStorage.saveChecked(server, TournamentStateService.getState(server));
        if (tournament.isRewardApplied()) {
            complete(server, tournament, tournament.getRewardOperationId(), tournament.getRewardReport());
            return;
        }

        if (transfer == null) {
            applyLegacyCommands(server, tournament);
            return;
        }
        if (tournament.getRewardSponsorUuid() == null) {
            if (TournamentStateService.getConfig(server).getChampionRewardCommands().stream()
                    .anyMatch(command -> command != null && !command.isBlank())) {
                pending(server, tournament, "Desative championRewardCommands e configure a transferencia antes da proxima chave.");
            } else {
                complete(server, tournament, null, "Edicao sem premio em coins.");
            }
            return;
        }

        String operationKey = "tournament:" + tournament.getId() + ":champion";
        tournament.setRewardInFlight(true);
        try {
            transfer.pay(tournament.getRewardSponsorUuid(), tournament.getChampionUuid(),
                    tournament.getRewardAmount(), operationKey).whenComplete((receipt, failure) -> server.execute(() -> {
                tournament.setRewardInFlight(false);
                if (failure != null || receipt == null) {
                    pending(server, tournament, "Falha na API de transferencia do Essentials.");
                    LoggerFactory.getLogger(TournamentRewardService.class).warn("Transferencia pendente {}", operationKey, failure);
                } else if (receipt.settled()) {
                    complete(server, tournament, receipt.operationId(), receipt.status());
                } else {
                    pending(server, tournament, receipt.status());
                }
            }));
        } catch (RuntimeException e) {
            tournament.setRewardInFlight(false);
            pending(server, tournament, "API de transferencia do Essentials indisponivel.");
            LoggerFactory.getLogger(TournamentRewardService.class).warn("Transferencia pendente {}", operationKey, e);
        }
    }

    private static void applyLegacyCommands(MinecraftServer server, Tournament tournament) {
        String player = tournament.getParticipantNames().get(tournament.getChampionUuid());
        if (player == null) {
            pending(server, tournament, "nickname do campeao ausente no snapshot");
            return;
        }
        try {
            for (String configured : TournamentStateService.getConfig(server).getChampionRewardCommands()) {
                if (configured == null || configured.isBlank()) continue;
                String command = configured.replace("{player}", player)
                        .replace("{uuid}", tournament.getChampionUuid().toString())
                        .replace("{season}", Integer.toString(tournament.getSeason()));
                server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command);
            }
        } catch (RuntimeException e) {
            pending(server, tournament, e.getClass().getSimpleName() + ": " + e.getMessage());
            return;
        }
        complete(server, tournament, null, "Season " + tournament.getSeason() + " entregue para " + player);
    }

    private static void complete(MinecraftServer server, Tournament tournament, UUID receiptId, String report) {
        tournament.setRewardApplied(true);
        tournament.setRewardAppliedAt(System.currentTimeMillis());
        tournament.setRewardOperationId(receiptId);
        tournament.setRewardReport(report);
        tournament.setRewardLastError(null);
        TournamentLifecycle.transition(tournament, TournamentStatus.FINISHED);
        TournamentStateService.saveState(server);
        TournamentAuditLog.append(server, tournament.getId(), null, tournament.getChampionUuid(), null, "reward_applied",
                TournamentStatus.FINISHING.name(), TournamentStatus.FINISHED.name(),
                receiptId == null ? report : receiptId.toString());
    }

    private static void pending(MinecraftServer server, Tournament tournament, String reason) {
        tournament.setRewardLastError(reason);
        TournamentStateService.saveState(server);
    }
}
