package com.bigbang_tournaments.model;

import com.bigbang_tournaments.service.TournamentPokemonBanHelper;
import com.bigbang_tournaments.service.TournamentStateService;
import com.cobblemon.mod.common.pokemon.Pokemon;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class SeasonOneTournamentMode implements TournamentMode {
    @Override public String id() { return "season1"; }
    @Override public String displayName() { return "Cobbleverse Championship Series — Season I"; }
    @Override public Set<String> aliases() { return Set.of("season_1", "singles", "singles6"); }
    @Override public boolean requiresElementAssignment() { return false; }

    @Override
    public EffectiveTournamentRules resolveRules(TournamentConfig globalConfig, TournamentState tournamentState) {
        TournamentRuleset rules = tournamentState != null && tournamentState.getActiveTournament() != null
                && tournamentState.getActiveTournament().getRulesetSnapshot() != null
                ? tournamentState.getActiveTournament().getRulesetSnapshot() : SeasonOneRuleset.defaults();
        return new EffectiveTournamentRules(false, false, rules.getBannedSpecies(), globalConfig.getBannedItems(),
                rules.isItemClause(), rules.isSpeciesClause(), allows(rules, "MEGA_EVOLUTION"),
                allows(rules, "TERASTALLIZATION"), allows(rules, "DYNAMAX"), allows(rules, "Z_MOVE"),
                rules.isSingleSpecialMechanic());
    }

    @Override
    public TournamentTeamValidationResult analyzeTeam(TournamentValidationContext context) {
        List<TournamentRuleViolation> violations = new ArrayList<>();
        TournamentRuleset rules = SeasonOneRuleset.defaults();
        if (context.getPlayer().getServer() != null) {
            Tournament active = TournamentStateService.getActiveTournament(context.getPlayer().getServer());
            if (active != null && active.getRulesetSnapshot() != null) rules = active.getRulesetSnapshot();
        }
        if (context.getParty().size() != rules.getTeamSize()) {
            violations.add(new TournamentRuleViolation(TournamentRuleViolationType.INVALID_TEAM_COMPOSITION,
                    "A Season I exige exatamente " + rules.getTeamSize() + " Pokemon.", "party_size"));
        }
        for (Pokemon pokemon : context.getParty()) {
            if (pokemon == null || pokemon.getSpecies() == null) continue;
            for (String banned : rules.getBannedSpecies()) {
                if (TournamentPokemonBanHelper.matchesBanEntry(pokemon, banned)) {
                    violations.add(new TournamentRuleViolation(TournamentRuleViolationType.BANNED_SPECIES,
                            "Pokemon/forma banido na Season I: " + pokemon.getSpecies().getName() + ".", banned));
                    break;
                }
            }
        }
        return new TournamentTeamValidationResult(violations, "COBBLEVERSE_SEASON_1", null, null);
    }

    private static boolean allows(TournamentRuleset rules, String mechanic) {
        return rules.getAllowedMechanics() != null && rules.getAllowedMechanics().stream()
                .anyMatch(value -> mechanic.equalsIgnoreCase(value));
    }
}
