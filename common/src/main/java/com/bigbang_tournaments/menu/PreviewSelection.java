package com.bigbang_tournaments.menu;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Keeps the identity displayed for every selected party slot until confirmation. */
final class PreviewSelection {
    enum Result { SELECTED, REMOVED, FULL }

    private final LinkedHashMap<Integer, UUID> selected = new LinkedHashMap<>();

    Result toggle(int slot, UUID pokemon) {
        if (slot < 1 || slot > 6) throw new IllegalArgumentException("invalid party slot");
        Objects.requireNonNull(pokemon);
        if (selected.containsKey(slot)) {
            selected.remove(slot);
            return Result.REMOVED;
        }
        if (selected.size() == 4) return Result.FULL;
        selected.put(slot, pokemon);
        return Result.SELECTED;
    }

    boolean contains(int slot) { return selected.containsKey(slot); }
    int size() { return selected.size(); }
    List<Integer> slots() { return List.copyOf(selected.keySet()); }
    void clear() { selected.clear(); }

    boolean matches(List<UUID> party) {
        for (var entry : selected.entrySet()) {
            int index = entry.getKey() - 1;
            if (index < 0 || index >= party.size() || !entry.getValue().equals(party.get(index))) return false;
        }
        return true;
    }

    boolean canConfirm(List<UUID> party) { return selected.size() == 4 && matches(party); }
}
