package com.bigbang_tournaments.model;

import java.util.List;

public final class SeasonOneRuleset {
    private SeasonOneRuleset() {
    }

    public static TournamentRuleset defaults() {
        TournamentRuleset rules = new TournamentRuleset();
        rules.setId("cobbleverse-season-1");
        rules.setVersion("1.0.0");
        rules.setDisplayName("Cobbleverse Championship Series — Season I");
        rules.setAllowedMechanics(List.of("MEGA_EVOLUTION", "TERASTALLIZATION", "DYNAMAX", "Z_MOVE"));
        rules.setBannedSpecies(List.of(
                "calyrex-ice-rider", "calyrex-shadow-rider", "deoxys-attack", "groudon-primal",
                "koraidon", "kyogre-primal", "kyurem-black", "kyurem-white", "marshadow", "mewtwo",
                "miraidon", "necrozma-dawn-wings", "necrozma-dusk-mane", "rayquaza-mega", "terapagos",
                "xerneas", "yveltal", "zacian", "zamazenta", "zygarde-mega"
        ));
        return rules;
    }
}
