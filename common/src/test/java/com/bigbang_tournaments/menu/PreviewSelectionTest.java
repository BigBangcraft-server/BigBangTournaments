package com.bigbang_tournaments.menu;

import static org.junit.jupiter.api.Assertions.*;

import com.bigbang_tournaments.model.TeamPreviewConfig;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class PreviewSelectionTest {
    @Test void requiresFourDifferentUnchangedPokemonAndAllowsCorrections() {
        var party = List.of(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());
        var selection = new PreviewSelection();
        for (int slot = 1; slot <= 4; slot++) {
            assertEquals(PreviewSelection.Result.SELECTED, selection.toggle(slot, party.get(slot - 1)));
        }
        assertTrue(selection.canConfirm(party));
        assertEquals(PreviewSelection.Result.FULL, selection.toggle(5, party.get(4)));
        assertFalse(selection.canConfirm(List.of(party.get(1), party.get(0), party.get(2), party.get(3), party.get(4))));
        assertEquals(PreviewSelection.Result.REMOVED, selection.toggle(2, party.get(1)));
        assertFalse(selection.canConfirm(party));
        assertEquals(PreviewSelection.Result.SELECTED, selection.toggle(5, party.get(4)));
        assertEquals(List.of(1, 3, 4, 5), selection.slots());
        assertTrue(selection.canConfirm(party));
    }

    @Test void opponentDetailsHonorEachDisclosureFlag() {
        var config = new TeamPreviewConfig();
        config.setRevealSpecies(false);
        config.setRevealHeldItems(false);
        config.setRevealAbilities(false);
        assertEquals("???", PreviewDisclosure.opponent(config, "Pikachu", 50, "light_ball", "Static"));
        config.setRevealHeldItems(true);
        String itemOnly = PreviewDisclosure.opponent(config, "Pikachu", 50, "light_ball", "Static");
        assertTrue(itemOnly.contains("light_ball"));
        assertFalse(itemOnly.contains("Pikachu"));
        assertFalse(itemOnly.contains("50"));
        assertFalse(itemOnly.contains("Static"));
        config.setRevealSpecies(true);
        config.setRevealAbilities(true);
        String all = PreviewDisclosure.opponent(config, "Pikachu", 50, "light_ball", "Static");
        assertTrue(all.contains("Pikachu") && all.contains("50") && all.contains("Static"));
    }
}
