package com.bigbang_tournaments.storage;

import com.bigbang_tournaments.model.SeasonOneRuleset;
import com.bigbang_tournaments.model.TournamentRuleset;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class TournamentRulesetStorage {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private TournamentRulesetStorage() {
    }

    public static TournamentRuleset loadOrCreate(MinecraftServer server, String id) {
        Path path = getPath(server, id);
        if (!Files.exists(path)) {
            TournamentRuleset defaults = SeasonOneRuleset.defaults();
            save(server, defaults);
            return defaults;
        }
        return load(server, id);
    }

    public static TournamentRuleset load(MinecraftServer server, String id) {
        if (!id.matches("[a-z0-9_-]{1,64}")) throw new IllegalArgumentException("ID de regras invalido.");
        Path path = getPath(server, id);
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            TournamentRuleset rules = GSON.fromJson(reader, TournamentRuleset.class);
            if (rules == null || !id.equals(rules.getId()) || rules.getAllowedMechanics() == null
                    || rules.getBannedSpecies() == null) throw new IllegalStateException("ruleset incompleto ou ID divergente");
            return rules;
        } catch (Exception e) {
            throw new IllegalStateException("Nao foi possivel carregar ruleset " + id, e);
        }
    }

    public static void save(MinecraftServer server, TournamentRuleset rules) {
        try {
            Path dir = getPath(server, rules.getId()).getParent();
            Files.createDirectories(dir);
            Path target = getPath(server, rules.getId());
            Path temp = target.resolveSibling(target.getFileName() + ".tmp");
            try (Writer writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                GSON.toJson(rules, writer);
            }
            try {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (Exception e) {
            throw new IllegalStateException("Nao foi possivel salvar ruleset " + rules.getId(), e);
        }
    }

    public static Path getPath(MinecraftServer server, String id) {
        return server.getWorldPath(LevelResource.ROOT).resolve("serverconfig/bigbang_tournaments/rulesets")
                .resolve(id + ".json");
    }
}
