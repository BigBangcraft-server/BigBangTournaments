package com.bigbang_tournaments.menu;

import com.bigbang_tournaments.model.TeamPreviewConfig;
import java.util.ArrayList;

/** Constructs only the opponent information permitted by the tournament configuration. */
final class PreviewDisclosure {
    private PreviewDisclosure() {}

    static String opponent(TeamPreviewConfig config, String species, int level, String heldItem, String ability) {
        var parts = new ArrayList<String>();
        parts.add(config.isRevealSpecies() ? clean(species) + " · Nv. " + level : "???");
        if (config.isRevealHeldItems() && heldItem != null && !heldItem.isBlank()) {
            parts.add("Item: " + clean(heldItem));
        }
        if (config.isRevealAbilities() && ability != null && !ability.isBlank()) {
            parts.add("Habilidade: " + clean(ability));
        }
        String text = String.join(" · ", parts);
        if (text.length() <= 230) return text;
        int end = 229;
        if (Character.isHighSurrogate(text.charAt(end - 1))) end--;
        return text.substring(0, end) + "…";
    }

    private static String clean(String text) {
        return text == null ? "?" : text.replace('\n', ' ').replace('\r', ' ');
    }
}
