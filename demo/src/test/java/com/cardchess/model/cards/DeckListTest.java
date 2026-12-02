package com.cardchess.model.cards;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.cardchess.model.TestFixtures;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class DeckListTest {
    @Test
    void requiresExactlyThirtyNonNullDefinitionsAndExposesAnImmutableList() {
        DeckList deckList = TestFixtures.deckList();
        List<CardDefinition> oversized = new ArrayList<>(deckList.getCards());
        oversized.add(TestFixtures.cardDefinition("extra"));

        assertEquals(30, deckList.getCards().size());
        assertThrows(UnsupportedOperationException.class, () -> deckList.getCards().clear());
        assertThrows(IllegalArgumentException.class, () -> new DeckList(List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> new DeckList(new ArrayList<>(deckList.getCards().subList(0, 29))));
        assertThrows(IllegalArgumentException.class, () -> new DeckList(oversized));
        assertThrows(IllegalArgumentException.class, () -> new DeckList(null));
    }

    @Test
    void allowsDeckWithoutUnitCards() {
        DeckList deckList = TestFixtures.deckListWithoutUnitCard();

        assertEquals(30, deckList.getCards().size());
        assertEquals(0, deckList.getCards().stream()
                .filter(UnitCardDefinition.class::isInstance)
                .count());
    }
}
