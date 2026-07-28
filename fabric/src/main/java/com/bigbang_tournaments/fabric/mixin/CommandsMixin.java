package com.bigbang_tournaments.fabric.mixin;

import com.bigbang_tournaments.service.TournamentStateService;
import com.bigbang_tournaments.util.TournamentMessages;
import com.mojang.brigadier.ParseResults;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Commands.class)
public class CommandsMixin {

    @Inject(method = "performCommand", at = @At("HEAD"), cancellable = true)
    private void onPerformCommand(ParseResults<CommandSourceStack> parseResults, String command, CallbackInfo ci) {
        CommandSourceStack source = parseResults.getContext().getSource();
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        if (player.getServer() != null && TournamentStateService.isPartyLockedForTournament(player.getServer(), player.getUUID())) {
            String cmd = parseResults.getReader().getString().trim();
            if (cmd.startsWith("/")) {
                cmd = cmd.substring(1);
            }
            String cmdLower = cmd.toLowerCase();

            if (cmdLower.startsWith("pc") ||
                    cmdLower.startsWith("pokebox") ||
                    cmdLower.startsWith("storage") ||
                    cmdLower.startsWith("box") ||
                    cmdLower.startsWith("pk")) {

                TournamentMessages.sendRosterLocked(player);
                ci.cancel();
            }
        }
    }
}
