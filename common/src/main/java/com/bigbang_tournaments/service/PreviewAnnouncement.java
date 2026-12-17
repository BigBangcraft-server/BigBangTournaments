package com.bigbang_tournaments.service;

import java.util.List;

/** Never disclose selection identities when species visibility is disabled. */
final class PreviewAnnouncement {
    private PreviewAnnouncement() {}

    static String player(String name, List<String> identities, boolean revealSpecies) {
        if (!revealSpecies) return "§a" + name + " §fconfirmou a equipe.";
        List<String> species = identities == null ? List.of() : identities.stream()
                .map(identity -> identity.contains("|") ? identity.substring(identity.indexOf('|') + 1) : identity)
                .toList();
        return "§a" + name + " §fescolheu: §b" + String.join(", ", species);
    }
}
