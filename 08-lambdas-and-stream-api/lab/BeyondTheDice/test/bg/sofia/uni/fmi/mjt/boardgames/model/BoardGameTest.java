package bg.sofia.uni.fmi.mjt.boardgames.model;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class BoardGameTest {

    private static final String VALID_LINE =
            "1;Catan;1995;3;4;90;10;1000;7,5;100;2,3;5000;Dice,Trading;Strategy,Family";

    @Test
    void testOfParsesAllFields() {
        BoardGame game = BoardGame.of(VALID_LINE);

        assertEquals(1, game.id());
        assertEquals("Catan", game.name());
        assertEquals(1995, game.yearPublished());
        assertEquals(3, game.minPlayers());
        assertEquals(4, game.maxPlayers());
        assertEquals(90, game.playTime());
        assertEquals(10, game.minAge());
        assertEquals(1000, game.usersRated());
        assertEquals(7.5, game.ratingAverage());
        assertEquals(100, game.bggRank());
        assertEquals(2.3, game.complexityAverage());
        assertEquals(5000, game.ownedUsers());
        assertEquals(Set.of("Dice", "Trading"), game.mechanics());
        assertEquals(Set.of("Strategy", "Family"), game.domains());
    }

    @Test
    void testOfTrimsWhitespace() {
        BoardGame game = BoardGame.of(
                " 1 ; Catan ; 1995 ; 3 ; 4 ; 90 ; 10 ; 1000 ; 7,5 ;"
                        + " 100 ; 2,3 ; 5000 ; Dice , Trading ; Strategy "
        );

        assertEquals("Catan", game.name());
        assertEquals(Set.of("Dice", "Trading"), game.mechanics());
        assertEquals(Set.of("Strategy"), game.domains());
    }

    @Test
    void testOfRemovesDuplicateAndEmptyElements() {
        BoardGame game = BoardGame.of(
                "1;Catan;1995;3;4;90;10;1000;7,5;100;2,3;5000;"
                        + "Dice,Dice,,Trading;Strategy,,Strategy"
        );

        assertEquals(Set.of("Dice", "Trading"), game.mechanics());
        assertEquals(Set.of("Strategy"), game.domains());
    }

    @Test
    void testOfWithEmptyMechanicsAndDomains() {
        BoardGame game = BoardGame.of(
                "1;Catan;1995;3;4;90;10;1000;7,5;100;2,3;5000;;"
        );

        assertTrue(game.mechanics().isEmpty());
        assertTrue(game.domains().isEmpty());
    }

    @Test
    void testOfWithNegativeYear() {
        BoardGame game = BoardGame.of(
                VALID_LINE.replace(";1995;", ";-500;")
        );

        assertEquals(-500, game.yearPublished());
    }

    @Test
    void testOfWithNullLine() {
        assertThrows(IllegalArgumentException.class,
                () -> BoardGame.of(null));
    }

    @Test
    void testOfWithBlankLine() {
        assertThrows(IllegalArgumentException.class,
                () -> BoardGame.of("   "));
    }

    @Test
    void testOfWithInvalidFieldCount() {
        assertThrows(IllegalArgumentException.class,
                () -> BoardGame.of("1;Catan;1995"));

        assertThrows(IllegalArgumentException.class,
                () -> BoardGame.of(VALID_LINE + ";Extra"));
    }

    @Test
    void testOfWithInvalidNumber() {
        assertThrows(IllegalArgumentException.class,
                () -> BoardGame.of(VALID_LINE.replace(";1995;", ";abc;")));
    }

    @Test
    void testOfWithEmptyName() {
        assertThrows(IllegalArgumentException.class,
                () -> BoardGame.of(VALID_LINE.replace(";Catan;", ";;")));
    }

    @Test
    void testOfWithInvalidId() {
        assertThrows(IllegalArgumentException.class,
                () -> BoardGame.of("0" + VALID_LINE.substring(1)));
    }

    @Test
    void testOfWithInvalidRank() {
        assertThrows(IllegalArgumentException.class,
                () -> BoardGame.of(VALID_LINE.replace(";100;", ";0;")));
    }

    @Test
    void testOfWithNegativeNumericValue() {
        assertThrows(IllegalArgumentException.class,
                () -> BoardGame.of(VALID_LINE.replace(";90;", ";-90;")));
    }

    @Test
    void testOfWithInvalidRating() {
        assertThrows(IllegalArgumentException.class,
                () -> BoardGame.of(VALID_LINE.replace(";7,5;", ";10,1;")));

        assertThrows(IllegalArgumentException.class,
                () -> BoardGame.of(VALID_LINE.replace(";7,5;", ";-0,1;")));
    }

    @Test
    void testOfWithInvalidComplexity() {
        assertThrows(IllegalArgumentException.class,
                () -> BoardGame.of(VALID_LINE.replace(";2,3;", ";5,1;")));

        assertThrows(IllegalArgumentException.class,
                () -> BoardGame.of(VALID_LINE.replace(";2,3;", ";-0,1;")));
    }

    @Test
    void testOfWithNonFiniteNumbers() {
        assertThrows(IllegalArgumentException.class,
                () -> BoardGame.of(VALID_LINE.replace(";7,5;", ";NaN;")));

        assertThrows(IllegalArgumentException.class,
                () -> BoardGame.of(VALID_LINE.replace(";2,3;", ";Infinity;")));
    }

    @Test
    void testOfWithBoundaryValues() {
        BoardGame game = BoardGame.of(
                "1;Catan;0;0;0;0;0;0;10;1;5;0;;"
        );

        assertEquals(10.0, game.ratingAverage());
        assertEquals(5.0, game.complexityAverage());
    }

    @Test
    void testMechanicsAndDomainsAreUnmodifiable() {
        BoardGame game = BoardGame.of(VALID_LINE);

        assertThrows(UnsupportedOperationException.class,
                () -> game.mechanics().add("Cards"));

        assertThrows(UnsupportedOperationException.class,
                () -> game.domains().add("Abstract"));
    }
}