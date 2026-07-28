package com.bigbang_tournaments.fabric.command;

import com.bigbang_tournaments.command.TournamentCommandRegistrar;
import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;

public final class FabricCommandRegistrar {

    private FabricCommandRegistrar() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            TournamentCommandRegistrar.register(dispatcher);
        });
    }
}
