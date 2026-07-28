package com.bigbang_tournaments.service;

import com.bigbang_tournaments.model.Tournament;
import net.minecraft.server.MinecraftServer;

import java.util.List;

/** Season I reward boundary: configured commands are optional and retried only until marked applied. */
public final class TournamentRewardService {
    private TournamentRewardService() {
    }

    public static synchronized void apply(MinecraftServer server, Tournament tournament) {
        if (tournament == null || tournament.isRewardApplied() || tournament.getChampionUuid() == null) return;
        String player = tournament.getParticipantNames().get(tournament.getChampionUuid());
        if (player == null) {
            tournament.setRewardLastError("nickname do campeao ausente no snapshot");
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
            tournament.setRewardApplied(true);
            tournament.setRewardAppliedAt(System.currentTimeMillis());
            tournament.setRewardReport("Season " + tournament.getSeason() + " entregue para " + player);
            tournament.setRewardLastError(null);
        } catch (Exception e) {
            tournament.setRewardLastError(e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }
}
