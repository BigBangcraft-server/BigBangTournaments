package com.bigbang_tournaments.fabric.event;

import com.bigbang_tournaments.fabric.BigBangTournaments;
import com.bigbang_tournaments.model.Tournament;
import com.bigbang_tournaments.model.TournamentMatchStatus;
import com.bigbang_tournaments.service.PokemonTeamService;
import com.bigbang_tournaments.service.TournamentRewardService;
import com.bigbang_tournaments.service.TournamentStateService;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;

public final class SeasonServices {
    private static final String ESSENTIALS = "com.pedrodalben.bigbangessentials.";
    private static final Set<UUID> DELIVERED_THIS_RUN = new HashSet<>();
    private static final Set<UUID> ROSTER_RESTORE_FAILED = new HashSet<>();
    private static Method milestone;

    private SeasonServices() {}

    public static void register() {
        TournamentRewardService.installTransfer(SeasonServices::transfer);
        if (FabricLoader.getInstance().isModLoaded("bigminecraftaddons")) {
            try {
                milestone = Class.forName("com.pedrodalben.bigminecraftaddons.mission.Missions")
                        .getMethod("recordMilestone", ServerPlayer.class, String.class);
            } catch (ReflectiveOperationException | LinkageError e) {
                BigBangTournaments.LOGGER.warn("A API de Jornada do Addons nao esta disponivel.", e);
            }
        }
        ServerLifecycleEvents.SERVER_STARTED.register(server ->
                TournamentRewardService.apply(server, TournamentStateService.getActiveTournament(server)));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            DELIVERED_THIS_RUN.clear();
            ROSTER_RESTORE_FAILED.clear();
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                ROSTER_RESTORE_FAILED.remove(handler.getPlayer().getUUID()));
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            restoreFinishedRoster(server, handler.getPlayer());
            deliverMilestone(server, handler.getPlayer());
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % 200 == 0) {
                server.getPlayerList().getPlayers().forEach(player -> {
                    restoreFinishedRoster(server, player);
                    deliverMilestone(server, player);
                });
            }
            if (server.getTickCount() % 1200 == 0 && FabricLoader.getInstance().isModLoaded("bigminecraftaddons")) {
                TournamentStateService.getState(server).getTournaments().forEach(tournament -> publishCalendar(server, tournament));
            }
        });
    }

    private static void restoreFinishedRoster(MinecraftServer server, ServerPlayer player) {
        UUID playerId = player.getUUID();
        if (ROSTER_RESTORE_FAILED.contains(playerId)) return;
        var state = TournamentStateService.getState(server);
        var tournament = state.getTournaments().stream()
                .filter(edition -> edition.getPendingRosterRestores().contains(playerId)).findFirst().orElse(null);
        if (tournament == null) return;
        var restored = PokemonTeamService.restoreTeam(player).getStatus();
        if (restored == PokemonTeamService.RestoreResult.Status.ERROR) {
            ROSTER_RESTORE_FAILED.add(playerId);
            return;
        }
        tournament.getPendingRosterRestores().remove(playerId);
        if (tournament == state.getActiveTournament()) TournamentStateService.markRestored(server, playerId);
        TournamentStateService.saveState(server);
    }

    private static void deliverMilestone(MinecraftServer server, ServerPlayer player) {
        UUID playerId = player.getUUID();
        if (milestone == null || DELIVERED_THIS_RUN.contains(playerId)) return;
        boolean confirmed = TournamentStateService.getState(server).getTournaments().stream()
                .filter(tournament -> tournament.getBracket() != null)
                .filter(tournament -> tournament.getParticipantUuids().contains(playerId))
                .flatMap(tournament -> tournament.getBracket().getMatches().values().stream())
                .anyMatch(match -> match.getStatus() == TournamentMatchStatus.COMPLETED && !match.isBye()
                        && match.hasBothPlayers() && match.contains(playerId) && match.getWinnerUuid() != null
                        && (match.getResultReason() == null || !match.getResultReason().startsWith("forfeit:")));
        if (!confirmed) return;
        try {
            if (Boolean.TRUE.equals(milestone.invoke(null, player, "torneio"))) {
                DELIVERED_THIS_RUN.add(playerId);
            }
        } catch (ReflectiveOperationException | LinkageError e) {
            BigBangTournaments.LOGGER.warn("Falha ao registrar a Jornada apos confronto confirmado.", e);
            milestone = null;
        }
    }

    private static void publishCalendar(MinecraftServer server, Tournament tournament) {
        String event = tournament.getCalendarEventId();
        if (event == null || tournament.getCalendarPublishedAt() > 0 || tournament.getFinishedAt() <= 0
                || tournament.getChampionUuid() == null || !event.matches("[a-z0-9_-]{1,40}")) return;
        String winner = tournament.getParticipantNames().get(tournament.getChampionUuid());
        if (winner == null || !winner.matches("[a-zA-Z0-9_]{1,16}")) return;
        var dispatcher = server.getCommands().getDispatcher();
        if (dispatcher.getRoot().getChild("bmaevents") == null) return;
        try {
            int accepted = dispatcher.execute("bmaevents resultado " + event + " " + winner,
                    server.createCommandSourceStack().withSuppressedOutput());
            if (accepted <= 0) return;
            server.overworld().getDataStorage().save();
            tournament.setCalendarPublishedAt(System.currentTimeMillis());
            TournamentStateService.saveState(server);
        } catch (CommandSyntaxException ignored) {
            // The calendar or player profile may become available on a later attempt.
        }
    }

    private static CompletableFuture<TournamentRewardService.Receipt> transfer(
            UUID sender, UUID receiver, BigDecimal amount, String requestKey) {
        if (!FabricLoader.getInstance().isModLoaded("bigbangessentials")) {
            return CompletableFuture.completedFuture(new TournamentRewardService.Receipt(null, false, "ESSENTIALS_AUSENTE"));
        }
        try {
            Class<?> manager = Class.forName(ESSENTIALS + "economy.managers.EconomyManager");
            Object instance = manager.getMethod("getInstance").invoke(null);
            var method = manager.getMethod("commercialTransferAsync", UUID.class, UUID.class, BigDecimal.class,
                    String.class, String.class);
            var future = (CompletionStage<?>) method.invoke(instance, sender, receiver, amount, requestKey, "bigbang_tournaments");
            return future.thenApply(receipt -> readReceipt(receipt, sender, receiver, amount, requestKey)).toCompletableFuture();
        } catch (ReflectiveOperationException | LinkageError e) {
            return CompletableFuture.failedFuture(e);
        }
    }

    private static TournamentRewardService.Receipt readReceipt(Object receipt, UUID sender, UUID receiver,
                                                               BigDecimal amount, String requestKey) {
        try {
            Class<?> type = receipt.getClass();
            boolean success = Boolean.TRUE.equals(type.getMethod("success").invoke(receipt));
            UUID id = (UUID) type.getMethod("operationId").invoke(receipt);
            String status = type.getMethod("status").invoke(receipt).toString();
            if (success && (id == null || !requestKey.equals(type.getMethod("idempotencyKey").invoke(receipt))
                    || !sender.equals(type.getMethod("sender").invoke(receipt))
                    || !receiver.equals(type.getMethod("receiver").invoke(receipt))
                    || amount.compareTo((BigDecimal) type.getMethod("amount").invoke(receipt)) != 0)) {
                return new TournamentRewardService.Receipt(null, false, "RECIBO_DIVERGENTE");
            }
            return new TournamentRewardService.Receipt(id, success, status);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Recibo do Essentials incompatível", e);
        }
    }
}
