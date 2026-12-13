package com.bigbang_tournaments.fabric;

import com.bigbang_tournaments.fabric.command.FabricCommandRegistrar;
import com.bigbang_tournaments.fabric.event.TournamentCobblemonEventRegistrar;
import com.bigbang_tournaments.fabric.event.TournamentEventsHandler;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BigBangTournaments implements ModInitializer {
    public static final String MODID = "bigbang_tournaments";
    public static final Logger LOGGER = LoggerFactory.getLogger(MODID);

    @Override
    public void onInitialize() {
        LOGGER.info("BigBang Tournaments starting setup...");
        TournamentCobblemonEventRegistrar.register();
        TournamentEventsHandler.register();
        FabricCommandRegistrar.register();
        com.bigbang_tournaments.fabric.event.SeasonServices.register();
    }
}
