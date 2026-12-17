package bg.sofia.uni.fmi.mjt.boardgames.analyzer;

import bg.sofia.uni.fmi.mjt.boardgames.model.BoardGame;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class BoardGameAnalyzerImplTest {

    private BoardGame catan;
    private BoardGame risk;
    private BoardGame dixit;
    private BoardGame azul;
    private BoardGame chess;

    private List<BoardGame> games;
    private BoardGameAnalyzer analyzer;

    @BeforeEach
    void setUp() {
        catan = new BoardGame(
                1, "Catan", 1995, 3, 4, 90, 10,
                1000, 8.0, 30, 2.3, 5000,
                Set.of("Dice", "Trading"),
                Set.of("Strategy", "Family")
        );

        risk = new BoardGame(
                2, "Risk", 1995, 2, 6, 120, 10,
                2000, 8.0, 20, 2.5, 5000,
                Set.of("Dice", "Combat"),
                Set.of("Strategy")
        );

        dixit = new BoardGame(
                3, "Dixit", 2008, 3, 6, 30, 8,
                1500, 7.5, 40, 1.5, 3000,
                Set.of("Cards"),
                Set.of("Family")
        );

        azul = new BoardGame(
                4, "Azul", 2017, 2, 4, 45, 8,
                3000, 9.0, 10, 2.0, 4000,
                Set.of("Trading", "Cards"),
                Set.of("Strategy", "Family")
        );

        chess = new BoardGame(
                5, "Chess", 1995, 2, 2, 60, 6,
                2000, 8.0, 20, 3.0, 5000,
                Set.of(),
                Set.of("Abstract")
        );

        games = new ArrayList<>(
                List.of(catan, risk, dixit, azul, chess)
        );

        analyzer = new BoardGameAnalyzerImpl(games);
    }

    // Constructor

    @Test
    void testConstructorWithNullGames() {
        assertThrows(IllegalArgumentException.class,
                () -> new BoardGameAnalyzerImpl(null));
    }

    @Test
    void testConstructorMakesDefensiveCopy() {
        games.clear();

        assertEquals(5, analyzer.allGames().size());
    }

    // allGames

    @Test
    void testAllGamesPreservesOriginalOrder() {
        assertEquals(games, analyzer.allGames());
    }

    @Test
    void testAllGamesReturnsUnmodifiableList() {
        assertThrows(UnsupportedOperationException.class,
                () -> analyzer.allGames().clear());
    }

    // allMechanics

    @Test
    void testAllMechanicsReturnsUniqueMechanics() {
        assertEquals(
                Set.of("Dice", "Trading", "Combat", "Cards"),
                analyzer.allMechanics()
        );
    }

    @Test
    void testAllMechanicsReturnsUnmodifiableSet() {
        assertThrows(UnsupportedOperationException.class,
                () -> analyzer.allMechanics().add("Auction"));
    }

    // findSuitableGames

    @Test
    void testFindSuitableGames() {
        assertEquals(
                List.of(azul, catan, dixit),
                analyzer.findSuitableGames(4, 90, 10)
        );
    }

    @Test
    void testFindSuitableGamesWithBoundaryValues() {
        assertEquals(
                List.of(azul),
                analyzer.findSuitableGames(2, 45, 8)
        );
    }

    @Test
    void testFindSuitableGamesWithInsufficientAge() {
        assertEquals(
                List.of(chess),
                analyzer.findSuitableGames(2, 120, 6)
        );
    }

    @Test
    void testFindSuitableGamesWithNoMatches() {
        assertTrue(
                analyzer.findSuitableGames(10, 120, 18).isEmpty()
        );
    }

    @Test
    void testFindSuitableGamesWithEqualRanks() {
        assertEquals(
                List.of(azul, risk, chess),
                analyzer.findSuitableGames(2, 120, 10)
        );
    }

    @Test
    void testFindSuitableGamesWithInvalidArguments() {
        assertThrows(IllegalArgumentException.class,
                () -> analyzer.findSuitableGames(0, 90, 10));

        assertThrows(IllegalArgumentException.class,
                () -> analyzer.findSuitableGames(4, 0, 10));

        assertThrows(IllegalArgumentException.class,
                () -> analyzer.findSuitableGames(4, 90, -1));
    }

    // topNMostOwnedGames

    @Test
    void testTopNMostOwnedGames() {
        assertEquals(
                List.of(risk, chess, catan),
                analyzer.topNMostOwnedGames(3)
        );
    }

    @Test
    void testTopNMostOwnedGamesWithExcessiveN() {
        assertEquals(
                List.of(risk, chess, catan, azul, dixit),
                analyzer.topNMostOwnedGames(10)
        );
    }

    @Test
    void testTopNMostOwnedGamesWithZeroN() {
        assertTrue(analyzer.topNMostOwnedGames(0).isEmpty());
    }

    @Test
    void testTopNMostOwnedGamesWithNegativeN() {
        assertThrows(IllegalArgumentException.class,
                () -> analyzer.topNMostOwnedGames(-1));
    }

    // averageRatingByDomain

    @Test
    void testAverageRatingByDomain() {
        Map<String, Double> result = analyzer.averageRatingByDomain();

        assertEquals(3, result.size());

        assertEquals(
                (8.0 + 8.0 + 9.0) / 3,
                result.get("Strategy"),
                0.000001
        );

        assertEquals(
                (8.0 + 7.5 + 9.0) / 3,
                result.get("Family"),
                0.000001
        );

        assertEquals(8.0, result.get("Abstract"), 0.000001);
    }

    // highestRatedGameByYear

    @Test
    void testHighestRatedGameByYear() {
        assertEquals(
                Map.of(
                        1995, risk,
                        2008, dixit,
                        2017, azul
                ),
                analyzer.highestRatedGameByYear()
        );
    }

    @Test
    void testHighestRatedGameByYearPrefersHigherRating() {
        BoardGame other = new BoardGame(
                6, "Other", 1995, 2, 4, 60, 10,
                100, 9.5, 100, 2.0, 1000,
                Set.of("Dice"),
                Set.of("Strategy")
        );

        BoardGameAnalyzer customAnalyzer =
                new BoardGameAnalyzerImpl(List.of(catan, risk, other));

        assertEquals(
                other,
                customAnalyzer.highestRatedGameByYear().get(1995)
        );
    }

    // mechanicFrequencyByDomain

    @Test
    void testMechanicFrequencyByDomain() {
        assertEquals(
                Map.of(
                        "Strategy", Map.of(
                                "Dice", 2L,
                                "Trading", 2L,
                                "Combat", 1L,
                                "Cards", 1L
                        ),
                        "Family", Map.of(
                                "Dice", 1L,
                                "Trading", 2L,
                                "Cards", 2L
                        ),
                        "Abstract", Map.of()
                ),
                analyzer.mechanicFrequencyByDomain()
        );
    }

    // findGames

    @Test
    void testFindGames() {
        assertEquals(
                List.of(azul, risk, chess, catan),
                analyzer.findGames(
                        game -> game.ratingAverage() >= 8.0,
                        Comparator.comparingInt(BoardGame::bggRank)
                )
        );
    }

    @Test
    void testFindGamesPreservesOrderWhenComparatorReturnsZero() {
        assertEquals(
                List.of(catan, risk, chess),
                analyzer.findGames(
                        game -> game.ratingAverage() == 8.0,
                        Comparator.comparingDouble(BoardGame::ratingAverage)
                )
        );
    }

    @Test
    void testFindGamesWithNoMatches() {
        assertTrue(
                analyzer.findGames(
                        game -> game.ratingAverage() > 10.0,
                        Comparator.comparingInt(BoardGame::id)
                ).isEmpty()
        );
    }

    @Test
    void testFindGamesWithNullPredicate() {
        assertThrows(IllegalArgumentException.class,
                () -> analyzer.findGames(
                        null,
                        Comparator.comparingInt(BoardGame::id)
                ));
    }

    @Test
    void testFindGamesWithNullComparator() {
        assertThrows(IllegalArgumentException.class,
                () -> analyzer.findGames(game -> true, null));
    }

    // recommendSimilarGames

    @Test
    void testRecommendSimilarGames() {
        assertEquals(
                List.of(azul, risk),
                analyzer.recommendSimilarGames(1, 10)
        );
    }

    @Test
    void testRecommendSimilarGamesRespectsLimit() {
        assertEquals(
                List.of(azul),
                analyzer.recommendSimilarGames(1, 1)
        );
    }

    @Test
    void testRecommendSimilarGamesWithEmptyMechanics() {
        assertTrue(
                analyzer.recommendSimilarGames(5, 10).isEmpty()
        );
    }

    @Test
    void testRecommendSimilarGamesWithZeroN() {
        assertTrue(
                analyzer.recommendSimilarGames(1, 0).isEmpty()
        );
    }

    @Test
    void testRecommendSimilarGamesWithNegativeN() {
        assertThrows(IllegalArgumentException.class,
                () -> analyzer.recommendSimilarGames(1, -1));
    }

    @Test
    void testRecommendSimilarGamesWithUnknownId() {
        assertThrows(IllegalArgumentException.class,
                () -> analyzer.recommendSimilarGames(100, 5));
    }

    @Test
    void testRecommendSimilarGamesPrefersHigherSimilarity() {
        BoardGame similar = new BoardGame(
                6, "Similar", 2020, 2, 4, 60, 10,
                100, 7.0, 100, 2.0, 1000,
                Set.of("Dice", "Trading"),
                Set.of("Strategy")
        );

        BoardGameAnalyzer customAnalyzer =
                new BoardGameAnalyzerImpl(
                        List.of(catan, risk, azul, similar)
                );

        assertEquals(
                List.of(similar, azul, risk),
                customAnalyzer.recommendSimilarGames(1, 3)
        );
    }

    @Test
    void testRecommendSimilarGamesWithEqualSimilarityAndRank() {
        BoardGame similar = new BoardGame(
                6, "Similar", 2020, 2, 4, 60, 10,
                100, 7.0, 20, 2.0, 1000,
                Set.of("Dice", "Cards"),
                Set.of("Strategy")
        );

        BoardGameAnalyzer customAnalyzer =
                new BoardGameAnalyzerImpl(
                        List.of(catan, similar, risk)
                );

        assertEquals(
                List.of(risk, similar),
                customAnalyzer.recommendSimilarGames(1, 2)
        );
    }

    @Test
    void testRecommendSimilarGamesWithBothMechanicSetsEmpty() {
        BoardGame other = new BoardGame(
                6, "Other", 2020, 2, 4, 60, 10,
                100, 7.0, 100, 2.0, 1000,
                Set.of(),
                Set.of("Abstract")
        );

        BoardGameAnalyzer customAnalyzer =
                new BoardGameAnalyzerImpl(List.of(chess, other));

        assertTrue(
                customAnalyzer.recommendSimilarGames(5, 1).isEmpty()
        );
    }

    // Empty dataset

    @Test
    void testAnalyzerWithEmptyDataset() {
        BoardGameAnalyzer emptyAnalyzer =
                new BoardGameAnalyzerImpl(List.of());

        assertTrue(emptyAnalyzer.allGames().isEmpty());
        assertTrue(emptyAnalyzer.allMechanics().isEmpty());
        assertTrue(emptyAnalyzer.findSuitableGames(2, 60, 10).isEmpty());
        assertTrue(emptyAnalyzer.topNMostOwnedGames(5).isEmpty());
        assertTrue(emptyAnalyzer.averageRatingByDomain().isEmpty());
        assertTrue(emptyAnalyzer.highestRatedGameByYear().isEmpty());
        assertTrue(emptyAnalyzer.mechanicFrequencyByDomain().isEmpty());
    }
}