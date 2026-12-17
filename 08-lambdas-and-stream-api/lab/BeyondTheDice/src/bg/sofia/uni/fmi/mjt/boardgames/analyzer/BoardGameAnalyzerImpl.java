package bg.sofia.uni.fmi.mjt.boardgames.analyzer;

import bg.sofia.uni.fmi.mjt.boardgames.model.BoardGame;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class BoardGameAnalyzerImpl implements BoardGameAnalyzer {

    private final List<BoardGame> games;

    public BoardGameAnalyzerImpl(List<BoardGame> games) {
        if (games == null) {
            throw new IllegalArgumentException("Games cannot be null");
        }

        this.games = List.copyOf(games);
    }

    @Override
    public List<BoardGame> allGames() {
        return games;
    }

    @Override
    public Set<String> allMechanics() {
        return games.stream()
                .flatMap(game -> game.mechanics().stream())
                .collect(Collectors.toUnmodifiableSet());
    }

    @Override
    public List<BoardGame> findSuitableGames(int playerCount, int maxPlayTime, int youngestPlayerAge) {
        if (playerCount <= 0 || maxPlayTime <= 0 || youngestPlayerAge < 0) {
            throw new IllegalArgumentException("Invalid game requirements");
        }

        return games.stream()
                .filter(game -> game.minPlayers() <= playerCount)
                .filter(game -> game.maxPlayers() >= playerCount)
                .filter(game -> game.playTime() <= maxPlayTime)
                .filter(game -> game.minAge() <= youngestPlayerAge)
                .sorted(Comparator.comparingInt(BoardGame::bggRank)
                        .thenComparingInt(BoardGame::id))
                .toList();
    }

    @Override
    public List<BoardGame> topNMostOwnedGames(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("Invalid number of games");
        }

        return games.stream()
                .sorted(Comparator.comparingInt(BoardGame::ownedUsers)
                        .reversed()
                        .thenComparingInt(BoardGame::bggRank)
                        .thenComparingInt(BoardGame::id))
                .limit(n)
                .toList();
    }

    @Override
    public Map<String, Double> averageRatingByDomain() {
        return games.stream()
                .flatMap(game -> game.domains().stream()
                        .map(domain -> Map.entry(domain, game.ratingAverage())))
                .collect(Collectors.groupingBy(
                        Map.Entry::getKey,
                        Collectors.averagingDouble(Map.Entry::getValue)
                ));
    }

    @Override
    public Map<Integer, BoardGame> highestRatedGameByYear() {
        Comparator<BoardGame> comparator = Comparator
                .comparingDouble(BoardGame::ratingAverage)
                .thenComparingInt(BoardGame::usersRated)
                .thenComparing(Comparator.comparingInt(BoardGame::id).reversed());

        return games.stream()
                .collect(Collectors.toMap(
                        BoardGame::yearPublished,
                        game -> game,
                        (a, b) -> comparator.compare(a, b) >= 0 ? a : b
                ));
    }

    @Override
    public Map<String, Map<String, Long>> mechanicFrequencyByDomain() {
        return games.stream()
                .flatMap(game -> game.domains().stream())
                .distinct()
                .collect(Collectors.toMap(
                        domain -> domain,
                        domain -> countMechanics(domain)
                ));
    }

    private Map<String, Long> countMechanics(String domain) {
        return games.stream()
                .filter(game -> game.domains().contains(domain))
                .flatMap(game -> game.mechanics().stream())
                .collect(Collectors.groupingBy(
                        mechanic -> mechanic,
                        Collectors.counting()
                ));
    }

    @Override
    public List<BoardGame> findGames(Predicate<BoardGame> filter, Comparator<BoardGame> comparator) {
        if (filter == null || comparator == null) {
            throw new IllegalArgumentException("Arguments cannot be null");
        }

        return games.stream()
                .filter(filter)
                .sorted(comparator)
                .toList();
    }

    @Override
    public List<BoardGame> recommendSimilarGames(int gameId, int n) {
        if (n < 0) {
            throw new IllegalArgumentException("Invalid number of games");
        }

        BoardGame reference = games.stream()
                .filter(game -> game.id() == gameId)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Game not found"));

        Comparator<Map.Entry<BoardGame, Double>> comparator =
                Map.Entry.comparingByValue();

        comparator = comparator.reversed()
                .thenComparingInt(entry -> entry.getKey().bggRank())
                .thenComparingInt(entry -> entry.getKey().id());

        return games.stream()
                .filter(game -> game.id() != gameId)
                .map(game -> Map.entry(game, calculateSimilarity(reference, game)))
                .filter(entry -> entry.getValue() > 0)
                .sorted(comparator)
                .limit(n)
                .map(Map.Entry::getKey)
                .toList();
    }

    private double calculateSimilarity(BoardGame first, BoardGame second) {
        Set<String> intersection = new HashSet<>(first.mechanics());
        intersection.retainAll(second.mechanics());

        Set<String> union = new HashSet<>(first.mechanics());
        union.addAll(second.mechanics());

        if (union.isEmpty()) {
            return 0.0;
        }

        return (double) intersection.size() / union.size();
    }
}
