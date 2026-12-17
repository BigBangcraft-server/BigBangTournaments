package com.bigbang_tournaments.menu;

import com.bigbang_tournaments.model.TeamPreviewConfig;
import com.bigbang_tournaments.model.TournamentBattleSession;
import com.bigbang_tournaments.service.PokemonTeamService;
import com.bigbang_tournaments.service.TournamentBattleService;
import com.bigbang_tournaments.storage.TournamentBattleSessionStorage;
import com.bigbang_tournaments.util.TournamentMessages;
import com.cobblemon.mod.common.api.scheduling.ServerTaskTracker;
import com.cobblemon.mod.common.pokemon.Pokemon;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import kotlin.Unit;
import net.minecraft.server.level.ServerPlayer;

/** Optional phone presentation; tournament state and confirmations remain server-owned. */
public final class TeamPreviewPhone {
    private static final Map<UUID, TeamPreviewPhone> ACTIVE = new HashMap<>();
    private final ServerPlayer viewer;
    private final ServerPlayer opponent;
    private final UUID battleSession;
    private final long expiresAt;
    private final TeamPreviewConfig config;
    private final PreviewSelection selected = new PreviewSelection();
    private String phoneSession;
    private boolean playerConfirmed;

    private TeamPreviewPhone(ServerPlayer viewer, ServerPlayer opponent, TournamentBattleSession session,
                             TeamPreviewConfig config) {
        this.viewer = viewer;
        this.opponent = opponent;
        this.battleSession = session.getSessionId();
        this.expiresAt = session.getPreviewExpiresAt();
        this.config = config;
    }

    static boolean open(ServerPlayer viewer, ServerPlayer opponent, TournamentBattleSession session,
                        TeamPreviewConfig config) {
        if (!PhoneBridge.supported(viewer)) return false;
        var preview = new TeamPreviewPhone(viewer, opponent, session, config);
        ACTIVE.put(viewer.getUUID(), preview);
        if (!preview.show(session)) {
            ACTIVE.remove(viewer.getUUID(), preview);
            return false;
        }
        preview.watch();
        return true;
    }

    /** Called when the preview ends; never closes a different page the player has since opened. */
    public static void stopSession(UUID session) {
        for (var preview : List.copyOf(ACTIVE.values())) {
            if (preview.battleSession.equals(session)) preview.stop();
        }
    }

    private boolean valid() {
        var server = viewer.getServer();
        return ACTIVE.get(viewer.getUUID()) == this && server != null
                && server.getPlayerList().getPlayer(viewer.getUUID()) == viewer
                && System.currentTimeMillis() <= expiresAt
                && TournamentBattleService.isActiveSession(viewer.getUUID(), battleSession);
    }

    private TournamentBattleSession latest() {
        if (!valid()) return null;
        var session = TournamentBattleSessionStorage.loadSession(viewer.getServer(), battleSession);
        if (session == null || session.getState() == null || !session.getState().isPreviewActive()
                || System.currentTimeMillis() > session.getPreviewExpiresAt()
                || !participantPair(session)) return null;
        return session;
    }

    private boolean participantPair(TournamentBattleSession session) {
        UUID a = viewer.getUUID(), b = opponent.getUUID();
        return a.equals(session.getPlayerOneUuid()) && b.equals(session.getPlayerTwoUuid())
                || a.equals(session.getPlayerTwoUuid()) && b.equals(session.getPlayerOneUuid());
    }

    private static boolean confirmed(TournamentBattleSession session, UUID player) {
        var slots = player.equals(session.getPlayerOneUuid()) ? session.getPlayerOneSelection()
                : session.getPlayerTwoSelection();
        return slots != null && !slots.isEmpty();
    }

    private boolean show(TournamentBattleSession session) {
        if (!valid() || !participantPair(session)) return false;
        boolean done = confirmed(session, viewer.getUUID());
        playerConfirmed = done;
        List<Pokemon> mine = PokemonTeamService.listPartyPokemon(viewer);
        List<Pokemon> theirs = PokemonTeamService.listPartyPokemon(opponent);
        var cards = new ArrayList<Map<String, String>>();
        var actions = new LinkedHashMap<String, Runnable>();
        card(cards, "status", done ? "Equipe confirmada" : "Selecione 4 Pokémon",
                done ? "Aguardando o adversário" : selected.size() + "/4 selecionados", "minecraft:book");
        if (!done) {
            card(cards, "confirm", "Confirmar (" + selected.size() + "/4)",
                    "Confirme quatro Pokémon para a batalha", "minecraft:emerald");
            actions.put("confirm", this::confirm);
        }
        for (int i = 0; i < mine.size() && i < 6; i++) {
            int slot = i + 1;
            var pokemon = mine.get(i);
            String id = "own_" + slot;
            String species = pokemon.getSpecies() == null ? "Desconhecido" : pokemon.getSpecies().getName();
            String label = (done ? "Equipe " : selected.contains(slot) ? "[✓] " : "[ ] ") + slot + " " + species;
            card(cards, id, label, "Nível " + pokemon.getLevel(), selected.contains(slot)
                    ? "minecraft:lime_wool" : "minecraft:cyan_wool");
            if (!done) actions.put(id, () -> toggle(slot, pokemon.getUuid()));
        }
        for (int i = 0; i < theirs.size() && i < 6; i++) {
            var pokemon = theirs.get(i);
            String species = pokemon.getSpecies() == null ? "Desconhecido" : pokemon.getSpecies().getName();
            String item = PokemonTeamService.getHeldItemId(pokemon.heldItem());
            String ability = pokemon.getAbility() == null ? "" : pokemon.getAbility().getName();
            String detail = PreviewDisclosure.opponent(config, species, pokemon.getLevel(), item, ability);
            card(cards, "enemy_" + (i + 1), "Adversário · slot " + (i + 1), detail, "minecraft:red_wool");
        }
        if (!PhoneBridge.open(viewer, "Equipe para o torneio", cards, actions, this::valid)) return false;
        phoneSession = PhoneBridge.current(viewer);
        return phoneSession != null;
    }

    private static void card(List<Map<String, String>> cards, String id, String label, String description, String icon) {
        cards.add(Map.of("id", id, "label", limit(label, 96), "description", limit(description, 240), "icon", icon));
    }

    private static String limit(String value, int max) {
        String text = value.replace('\n', ' ').replace('\r', ' ');
        if (text.length() <= max) return text;
        int end = max - 1;
        if (Character.isHighSurrogate(text.charAt(end - 1))) end--;
        return text.substring(0, end) + "…";
    }

    private List<UUID> partyIds() {
        return PokemonTeamService.listPartyPokemon(viewer).stream().map(Pokemon::getUuid).toList();
    }

    private void toggle(int slot, UUID displayed) {
        var session = latest();
        if (session == null || confirmed(session, viewer.getUUID())) { stop(); return; }
        var party = partyIds();
        if (!selected.matches(party) || slot > party.size() || !displayed.equals(party.get(slot - 1))) {
            selected.clear();
            TournamentMessages.send(viewer, "Sua equipe mudou. Escolha os Pokémon novamente.");
        } else if (selected.toggle(slot, displayed) == PreviewSelection.Result.FULL) {
            TournamentMessages.send(viewer, "Você já selecionou quatro Pokémon. Deselecione um primeiro.");
        }
        showOrFallback(session);
    }

    private void confirm() {
        var session = latest();
        if (session == null || confirmed(session, viewer.getUUID())) { stop(); return; }
        var party = partyIds();
        if (!selected.matches(party)) {
            selected.clear();
            TournamentMessages.send(viewer, "Sua equipe mudou. Escolha os Pokémon novamente.");
            showOrFallback(session);
            return;
        }
        if (!selected.canConfirm(party)) {
            TournamentMessages.send(viewer, "Selecione exatamente quatro Pokémon para confirmar.");
            return;
        }
        var slots = selected.slots();
        int result = TournamentBattleService.selectTeam(viewer, slots.get(0), slots.get(1), slots.get(2), slots.get(3));
        if (result != 1 || ACTIVE.get(viewer.getUUID()) != this) return;
        var updated = latest();
        if (updated != null) showOrFallback(updated);
        else stop();
    }

    private void showOrFallback(TournamentBattleSession session) {
        if (show(session)) return;
        stop();
        if (session.getState().isPreviewActive() && System.currentTimeMillis() <= session.getPreviewExpiresAt()) {
            TeamPreviewMenu.openOriginal(viewer, opponent, session, config);
        }
    }

    /** Reopens only an unconfirmed, still-current preview after escape or another screen. */
    private void watch() {
        ServerTaskTracker.INSTANCE.after(0.2F, () -> {
            if (!valid()) { stop(); return Unit.INSTANCE; }
            if (!playerConfirmed && !phoneSession.equals(PhoneBridge.current(viewer))) {
                var session = latest();
                if (session == null) { stop(); return Unit.INSTANCE; }
                if (confirmed(session, viewer.getUUID())) playerConfirmed = true;
                else {
                    TournamentMessages.send(viewer, "Você não pode fechar o menu até confirmar os seus 4 Pokémon!");
                    showOrFallback(session);
                }
            }
            if (valid()) watch();
            return Unit.INSTANCE;
        });
    }

    private void stop() {
        if (ACTIVE.get(viewer.getUUID()) != this) return;
        PhoneBridge.dismiss(viewer, phoneSession);
        ACTIVE.remove(viewer.getUUID(), this);
    }
}
