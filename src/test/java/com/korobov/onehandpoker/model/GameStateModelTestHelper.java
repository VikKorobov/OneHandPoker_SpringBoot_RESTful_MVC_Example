package com.korobov.onehandpoker.model;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Arrays;
import java.util.stream.Stream;

import org.junit.jupiter.params.provider.Arguments;

import com.korobov.onehandpoker.model.components.CardRecord;
import com.korobov.onehandpoker.model.components.ECardRank;
import com.korobov.onehandpoker.model.components.ECardSuit;
import com.korobov.onehandpoker.model.components.EHandRank;

public class GameStateModelTestHelper {

    private static final Map<String, CardRecord> CARDS = createCards();

    private static Map<String, CardRecord> createCards() {

        var cards = new HashMap<String, CardRecord>();

        for (var suit : ECardSuit.values()) {

            for (var rank : ECardRank.values()) {

                cards.put(
                    rankCode(rank) + suit.name().charAt(0),
                    new CardRecord(suit, rank)
                );
            }
        }

        return Map.copyOf(cards);
    }

    private static String rankCode(ECardRank rank) {

        return switch (rank) {
            case TWO   -> "2";
            case THREE -> "3";
            case FOUR  -> "4";
            case FIVE  -> "5";
            case SIX   -> "6";
            case SEVEN -> "7";
            case EIGHT -> "8";
            case NINE  -> "9";
            case TEN   -> "T";
            case JACK  -> "J";
            case QUEEN -> "Q";
            case KING  -> "K";
            case ACE   -> "A";
        };
    }

    public static CardRecord card(String code) {

        return "null".equals(code)
            ? null
            : Objects.requireNonNull(CARDS.get(code), "Unknown card: " + code);
    }

    public static CardRecord[] hand(String notation) {

        return Arrays.stream(notation.strip().split("\\s+"))
            .map(GameStateModelTestHelper::card)
            .toArray(CardRecord[]::new);
    }

    public static BigDecimal decimal(String value) {

        return value == null ? null : new BigDecimal(value);
    }

    public static Stream<BigDecimal> decimals(String... values) {

        return Arrays.stream(values).map(GameStateModelTestHelper::decimal);
    }

    public static Arguments payouts(String bet, String multiplier, String expected) {

        return Arguments.of(
            decimal(bet),
            decimal(multiplier),
            decimal(expected)
        );
    }

    public static Arguments gameState(
        Long playerId,
        String cards,
        EHandRank handRank,
        String bet,
        String multiplier,
        String payout
    ) {

        return Arguments.of(
            playerId,
            hand(cards),
            handRank,
            decimal(bet),
            decimal(multiplier),
            decimal(payout)
        );
    }
}
