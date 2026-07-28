package com.bigbang_tournaments.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.UUID;

/** Append-only JSONL audit trail; an audit failure never rolls back tournament state. */
public final class TournamentAuditLog {
    private static final Logger LOGGER = LoggerFactory.getLogger(TournamentAuditLog.class);
    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();

    private TournamentAuditLog() {
    }

    public static synchronized void append(MinecraftServer server, UUID tournamentId, String matchId, UUID playerUuid,
                                            UUID staffUuid, String action, Object before, Object after, String reason) {
        if (server == null || tournamentId == null || action == null) return;
        AuditEvent event = new AuditEvent(System.currentTimeMillis(), tournamentId, matchId, playerUuid, staffUuid,
                action, before, after, reason, UUID.randomUUID().toString());
        Path path = server.getWorldPath(LevelResource.ROOT).resolve("serverconfig/bigbang_tournaments/tournaments")
                .resolve(tournamentId.toString()).resolve("audit.jsonl");
        try {
            Files.createDirectories(path.getParent());
            byte[] line = (GSON.toJson(event) + System.lineSeparator()).getBytes(StandardCharsets.UTF_8);
            try (FileChannel channel = FileChannel.open(path, StandardOpenOption.CREATE, StandardOpenOption.WRITE, StandardOpenOption.APPEND)) {
                channel.write(java.nio.ByteBuffer.wrap(line));
                channel.force(true);
            }
        } catch (IOException e) {
            LOGGER.error("Falha ao gravar auditoria do torneio {}", tournamentId, e);
        }
    }

    private record AuditEvent(long timestamp, UUID tournamentId, String matchId, UUID playerUuid, UUID staffUuid,
                              String action, Object before, Object after, String reason, String correlationId) {
    }
}
