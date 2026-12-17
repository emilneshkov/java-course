package bg.sofia.uni.fmi.mjt.boardgames.model;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public record BoardGame(
        int id,
        String name,
        int yearPublished,
        int minPlayers,
        int maxPlayers,
        int playTime,
        int minAge,
        int usersRated,
        double ratingAverage,
        int bggRank,
        double complexityAverage,
        int ownedUsers,
        Set<String> mechanics,
        Set<String> domains
) {
    private static final double MIN_RATING = 0.0;
    private static final double MAX_RATING = 10.0;

    private static final double MIN_COMPLEXITY = 0.0;
    private static final double MAX_COMPLEXITY = 5.0;

    private static final int FIELD_COUNT = 14;

    private static final int ID_INDEX = 0;
    private static final int NAME_INDEX = 1;
    private static final int YEAR_PUBLISHED_INDEX = 2;
    private static final int MIN_PLAYERS_INDEX = 3;
    private static final int MAX_PLAYERS_INDEX = 4;
    private static final int PLAY_TIME_INDEX = 5;
    private static final int MIN_AGE_INDEX = 6;
    private static final int USERS_RATED_INDEX = 7;
    private static final int RATING_AVERAGE_INDEX = 8;
    private static final int BGG_RANK_INDEX = 9;
    private static final int COMPLEXITY_AVERAGE_INDEX = 10;
    private static final int OWNED_USERS_INDEX = 11;
    private static final int MECHANICS_INDEX = 12;
    private static final int DOMAINS_INDEX = 13;

    public BoardGame {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid ID");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Invalid name");
        }

        if (bggRank <= 0) {
            throw new IllegalArgumentException("Invalid BGG rank");
        }

        if (minPlayers < 0 || maxPlayers < 0 || playTime < 0
                || minAge < 0 || usersRated < 0 || ownedUsers < 0) {
            throw new IllegalArgumentException("Negative numeric value");
        }

        if (!Double.isFinite(ratingAverage)
                || ratingAverage < MIN_RATING
                || ratingAverage > MAX_RATING) {
            throw new IllegalArgumentException("Invalid rating");
        }

        if (!Double.isFinite(complexityAverage)
                || complexityAverage < MIN_COMPLEXITY
                || complexityAverage > MAX_COMPLEXITY) {
            throw new IllegalArgumentException("Invalid complexity");
        }

        if (mechanics == null || domains == null) {
            throw new IllegalArgumentException("Null mechanics or domains");
        }

        mechanics = Set.copyOf(mechanics);
        domains = Set.copyOf(domains);
    }

    public static BoardGame of(String line) {
        if (line == null || line.isBlank()) {
            throw new IllegalArgumentException("Invalid line");
        }

        String[] fields = Arrays.stream(line.split(";", -1))
                .map(String::strip)
                .toArray(String[]::new);

        if (fields.length != FIELD_COUNT) {
            throw new IllegalArgumentException("Invalid number of fields");
        }

        return new BoardGame(
                Integer.parseInt(fields[ID_INDEX]),
                fields[NAME_INDEX],
                Integer.parseInt(fields[YEAR_PUBLISHED_INDEX]),
                Integer.parseInt(fields[MIN_PLAYERS_INDEX]),
                Integer.parseInt(fields[MAX_PLAYERS_INDEX]),
                Integer.parseInt(fields[PLAY_TIME_INDEX]),
                Integer.parseInt(fields[MIN_AGE_INDEX]),
                Integer.parseInt(fields[USERS_RATED_INDEX]),
                parseDouble(fields[RATING_AVERAGE_INDEX]),
                Integer.parseInt(fields[BGG_RANK_INDEX]),
                parseDouble(fields[COMPLEXITY_AVERAGE_INDEX]),
                Integer.parseInt(fields[OWNED_USERS_INDEX]),
                parseSet(fields[MECHANICS_INDEX]),
                parseSet(fields[DOMAINS_INDEX])
        );
    }

    private static double parseDouble(String value) {
        return Double.parseDouble(value.replace(',', '.'));
    }

    private static Set<String> parseSet(String value) {
        return Arrays.stream(value.split(","))
                .map(String::strip)
                .filter(element -> !element.isEmpty())
                .collect(Collectors.toSet());
    }
}
