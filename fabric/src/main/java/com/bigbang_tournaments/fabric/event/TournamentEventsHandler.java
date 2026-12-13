package com.bigbang_tournaments.fabric.event;

import com.bigbang_tournaments.service.TournamentBattleService;
import com.bigbang_tournaments.service.TournamentStateService;
import com.bigbang_tournaments.util.TournamentMessages;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;


public final class TournamentEventsHandler {

    private TournamentEventsHandler() {
    }

    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (world.isClientSide()) {
                return InteractionResult.PASS;
            }
            if (!(player instanceof ServerPlayer serverPlayer)) {
                return InteractionResult.PASS;
            }

            BlockState state = world.getBlockState(hitResult.getBlockPos());
            Block block = state.getBlock();

            if (block instanceof com.cobblemon.mod.common.block.PCBlock) {
                if (serverPlayer.getServer() != null && TournamentStateService.isPartyLockedForTournament(serverPlayer.getServer(), serverPlayer.getUUID())) {
                    TournamentMessages.sendRosterLocked(serverPlayer);
                    return InteractionResult.FAIL;
                }
            }

            if (serverPlayer.getServer() != null && TournamentStateService.isPartyLockedForTournament(serverPlayer.getServer(), serverPlayer.getUUID())) {
                ItemStack stack = serverPlayer.getItemInHand(hand);
                if (!stack.isEmpty()) {
                    ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
                    if ("allthemons:pc_on_a_stick".equals(itemId.toString())) {
                        TournamentMessages.sendRosterLocked(serverPlayer);
                        return InteractionResult.FAIL;
                    }
                }
            }

            return InteractionResult.PASS;
        });

        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (world.isClientSide()) {
                return InteractionResultHolder.pass(player.getItemInHand(hand));
            }
            if (!(player instanceof ServerPlayer serverPlayer)) {
                return InteractionResultHolder.pass(player.getItemInHand(hand));
            }

            if (serverPlayer.getServer() != null && TournamentStateService.isPartyLockedForTournament(serverPlayer.getServer(), serverPlayer.getUUID())) {
                ItemStack stack = serverPlayer.getItemInHand(hand);
                if (!stack.isEmpty()) {
                    ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
                    if ("allthemons:pc_on_a_stick".equals(itemId.toString())) {
                        TournamentMessages.sendRosterLocked(serverPlayer);
                        return InteractionResultHolder.fail(stack);
                    }
                }
            }

            return InteractionResultHolder.pass(player.getItemInHand(hand));
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.getPlayer();
            if (player == null) {
                return;
            }

            TournamentBattleService.handleLogin(player);

            com.bigbang_tournaments.model.TournamentState state = TournamentStateService.getState(server);
            if ("CHECK_IN".equals(state.getTournamentPhase())) {
                java.util.Optional<com.bigbang_tournaments.model.TournamentParticipantRecord> recordOpt =
                        TournamentStateService.getParticipant(server, player.getUUID());
                if (recordOpt.isPresent()) {
                    com.bigbang_tournaments.model.TournamentParticipantRecord record = recordOpt.get();
                    if (record.getCheckInStatus() == com.bigbang_tournaments.model.TournamentCheckInStatus.AWAITING ||
                            record.getCheckInStatus() == com.bigbang_tournaments.model.TournamentCheckInStatus.NOT_STARTED) {

                        long timeLeft = state.getCheckInDeadline() - System.currentTimeMillis();
                        if (timeLeft > 0) {
                            long min = timeLeft / 60000L;
                            long sec = (timeLeft % 60000L) / 1000L;

                            net.minecraft.network.chat.Component timeComponent;
                            if (min > 0) {
                                if (min == 1) {
                                    timeComponent = TournamentMessages.plain("time.minute_and_seconds", min, sec);
                                } else {
                                    timeComponent = TournamentMessages.plain("time.minutes_and_seconds", min, sec);
                                }
                            } else {
                                timeComponent = TournamentMessages.plain("time.seconds", sec);
                            }

                            net.minecraft.network.chat.Component alertComponent =
                                    TournamentMessages.translatable("commands.tournament.checkin.login_alert", timeComponent);

                            player.sendSystemMessage(alertComponent);
                        }
                    }
                }
            }
        });
    }

}
