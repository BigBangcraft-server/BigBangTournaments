package com.bigbang_tournaments.fabric.mixin;

import com.bigbang_tournaments.service.TournamentStateService;
import com.bigbang_tournaments.util.TournamentMessages;
import com.cobblemon.mod.common.api.net.NetworkPacket;
import com.cobblemon.mod.common.net.messages.server.BenchMovePacket;
import com.cobblemon.mod.common.net.messages.server.RequestMoveSwapPacket;
import com.cobblemon.mod.common.net.messages.server.storage.SwapPCPartyPokemonPacket;
import com.cobblemon.mod.common.net.messages.server.storage.party.MovePartyPokemonPacket;
import com.cobblemon.mod.common.net.messages.server.storage.party.SwapPartyPokemonPacket;
import com.cobblemon.mod.common.net.messages.server.storage.pc.MovePCPokemonPacket;
import com.cobblemon.mod.common.net.messages.server.storage.pc.MovePCPokemonToPartyPacket;
import com.cobblemon.mod.common.net.messages.server.storage.pc.MovePartyPokemonToPCPacket;
import com.cobblemon.mod.common.net.messages.server.storage.pc.SwapPCPokemonPacket;
import com.cobblemon.mod.fabric.net.FabricPacketInfo;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = FabricPacketInfo.class, remap = false)
abstract class CobblemonPartyPacketMixin {
    // Fabric's typed play receiver runs on the server thread.
    @Inject(method = "registerServerHandler$lambda$0", at = @At("HEAD"), cancellable = true)
    private static void bigbangTournaments$protectParty(FabricPacketInfo<?> receiver, NetworkPacket<?> message,
                                                       ServerPlayNetworking.Context context, CallbackInfo callback) {
        if (!(message instanceof BenchMovePacket || message instanceof RequestMoveSwapPacket
                || message instanceof SwapPCPartyPokemonPacket || message instanceof MovePartyPokemonPacket
                || message instanceof SwapPartyPokemonPacket || message instanceof MovePCPokemonPacket
                || message instanceof MovePCPokemonToPartyPacket || message instanceof MovePartyPokemonToPCPacket
                || message instanceof SwapPCPokemonPacket)) return;
        var player = context.player();
        if (TournamentStateService.isPartyLockedForTournament(context.server(), player.getUUID())) {
            TournamentMessages.sendRosterLocked(player);
            callback.cancel();
        }
    }
}
